package player

import (
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"testing"
	"time"

	"vinyl/internal/spotify"
)

// Chrome exiting before a track or its callback existed used to leave playback waiting forever.
func TestBrowserExitReachesLateTracks(t *testing.T) {
	for _, phase := range []string{"before-open", "before-callback", "playing"} {
		t.Run(phase, func(t *testing.T) {
			web, err := listen()
			if err != nil {
				t.Fatal(err)
			}
			defer web.Close()
			if phase == "before-open" {
				web.browserFailed()
			}
			out := web.Open(&spotify.Media{Duration: time.Minute})
			if phase == "before-callback" {
				web.browserFailed()
			}
			ends := 0
			out.OnEnd(func() { ends++ })
			out.Play()
			if phase == "playing" {
				web.browserFailed()
			}
			msg, _, _ := out.(*webOut).Fault()
			if ends != 1 || out.Playing() || msg == "" {
				t.Fatalf("ends=%d playing=%v fault=%q", ends, out.Playing(), msg)
			}
		})
	}
}

// A phone's browser may hold a track until the listener taps its page once:
// in browser mode a play that has not started yet is not timed out as a
// track that cannot play.
func TestBrowserModeWaitsForTap(t *testing.T) {
	checks := 0
	after := startAfter
	startAfter = func(time.Duration, func()) { checks++ }
	defer func() { startAfter = after }()
	web, err := listen()
	if err != nil {
		t.Fatal(err)
	}
	defer web.Close()
	web.mu.Lock()
	web.browserMode, web.browserURL, web.browserOpened = true, "http://"+web.addr+"/", time.Now()
	web.mu.Unlock()
	out := web.Open(&spotify.Media{Duration: time.Minute})
	out.Play()
	if checks != 0 {
		t.Fatalf("browser mode scheduled %d start timeouts, want none", checks)
	}
}

// fakeNative stands for the phone's own player and records what it is asked.
type fakeNative struct {
	loads  []int
	locals []string
	plays  []int
	pauses []int
	seeks  []float64
	rates  []float64
	vols   []float64
	closed bool
}

func (f *fakeNative) Load(gen int, file bool, lead, dur float64, local string) {
	f.loads = append(f.loads, gen)
	if local != "" {
		f.locals = append(f.locals, local)
	}
}
func (f *fakeNative) Play(gen, asked int)                        { f.plays = append(f.plays, gen) }
func (f *fakeNative) Pause(gen, asked int)                       { f.pauses = append(f.pauses, gen) }
func (f *fakeNative) Seek(gen int, t float64)                    { f.seeks = append(f.seeks, t) }
func (f *fakeNative) Volume(v float64)                           { f.vols = append(f.vols, v) }
func (f *fakeNative) Rate(gen int, r float64)                    { f.rates = append(f.rates, r) }
func (f *fakeNative) Unload(gen int)                             {}
func (f *fakeNative) Meta(title, artist, album string, artwork []byte) {}
func (f *fakeNative) Modes(shuffle bool, repeat int)                   {}
func (f *fakeNative) Close()                                     { f.closed = true }

// Where the phone has its own player, the commands go to it in the app's
// process, not through a page's JavaScript, and its events play the track as
// the page's /event posts do.
func TestNativePlayerTakesTheCommands(t *testing.T) {
	web, err := listen()
	if err != nil {
		t.Fatal(err)
	}
	defer web.Close()
	f := &fakeNative{}
	web.mu.Lock()
	web.native = f
	web.mu.Unlock()
	out := web.Open(&spotify.Media{File: "content://media/external/audio/1", Duration: time.Minute}).(*webOut)
	ended := 0
	out.OnEnd(func() { ended++ })
	out.Play()
	out.Seek(10 * time.Second)
	out.SetRate(1.5)
	out.SetVolume(0.4)
	out.Pause()
	web.deliverEvent(pageEvent{Gen: out.gen, Type: "time", T: 12})
	pos := out.Position()
	web.deliverEvent(pageEvent{Gen: out.gen, Type: "ended", T: 60, Seq: 1})
	if len(f.loads) != 1 || len(f.plays) != 1 || len(f.pauses) != 1 || len(f.seeks) != 1 || len(f.rates) != 1 || len(f.vols) != 1 {
		t.Fatalf("native got loads=%v plays=%v pauses=%v seeks=%v rates=%v vols=%v", f.loads, f.plays, f.pauses, f.seeks, f.rates, f.vols)
	}
	if pos < 12*time.Second || pos > 13*time.Second {
		t.Errorf("position %v after the player's time event at 12s", pos)
	}
	if ended != 1 {
		t.Errorf("ended called %d times, want 1", ended)
	}
	// A phone's own file loads where it is, not through the app's server.
	if len(f.locals) != 1 || f.locals[0] != "content://media/external/audio/1" {
		t.Errorf("native got local URIs %v, want the file's content URI", f.locals)
	}
}

// A track of the phone's own music is found where the app says its file is,
// without asking Spotify.
func TestLocalMediaResolvesWithoutSpotify(t *testing.T) {
	old := LocalMedia
	defer func() { LocalMedia = old }()
	LocalMedia = func(uri string) (*spotify.Media, bool) {
		if uri == "spotify:track:local-1" {
			return &spotify.Media{File: "content://x", Duration: time.Minute}, true
		}
		return nil, false
	}
	m, err := resolver("spotify:track:local-1")
	if err != nil || m == nil || m.File != "content://x" {
		t.Fatalf("resolver = %+v, %v; want content://x", m, err)
	}
}

// Chrome control must reject other pages without consuming queued commands.
func TestBrowserControlAuthorization(t *testing.T) {
	web := &Web{addr: "127.0.0.1:12345", browserKey: "secret", cmds: make(chan string, 2), vol: make(chan float64, 1), done: make(chan struct{})}
	web.cmds <- "vinyl.play(1)"
	for _, key := range []string{"", "wrong"} {
		request := httptest.NewRequest(http.MethodGet, "http://"+web.addr+"/commands", nil)
		request.Header.Set("X-Vinyl-Key", key)
		response := httptest.NewRecorder()
		web.ServeHTTP(response, request)
		if response.Code != http.StatusForbidden || len(web.cmds) != 1 {
			t.Fatalf("unauthorized control consumed command: status=%d queued=%d", response.Code, len(web.cmds))
		}
	}
	request := httptest.NewRequest(http.MethodGet, "http://"+web.addr+"/commands", nil)
	request.Header.Set("X-Vinyl-Key", "secret")
	response := httptest.NewRecorder()
	web.ServeHTTP(response, request)
	var command string
	if err := json.Unmarshal(response.Body.Bytes(), &command); err != nil || command != "vinyl.play(1)" {
		t.Fatalf("command=%q error=%v", command, err)
	}
	web.vol <- .5
	response = httptest.NewRecorder()
	web.ServeHTTP(response, request)
	if err := json.Unmarshal(response.Body.Bytes(), &command); err != nil || command != "vinyl.volume(0.5000)" {
		t.Fatalf("volume command=%q error=%v", command, err)
	}
	close(web.done)
	response = httptest.NewRecorder()
	web.ServeHTTP(response, request)
	if response.Code != http.StatusGone {
		t.Fatalf("closed control status=%d", response.Code)
	}
}
