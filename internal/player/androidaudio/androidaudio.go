// Package androidaudio plays the app's tracks in the phone itself, on
// Android: an in-process audio backend built on Media3's ExoPlayer, which
// reads the app's local HLS manifests and files and decrypts them with
// Widevine through the system's MediaDrm. It takes the place of the hidden
// web view the desktops play in, which Android's web view has no key system
// for: nothing opens over the app, and no web engine runs beside it.
//
// Go drives it with calls (Load, Play, Pause, Seek, Volume, Rate, Unload) and
// hears what happens through events shaped as the page's /event posts.
package androidaudio

import (
	"context"
	"encoding/base64"
	"encoding/json"
	"errors"
	"log"
	"runtime"
	"sync"

	"github.com/egoist/mygo"
)

const pluginID = "androidaudio"

// Available reports whether the phone's own player is here (Android only).
func Available() bool { return runtime.GOOS == "android" }

// Event is an event of the player, shaped as the ones the page posts to
// /event: what happened, at T seconds into the track, with the sequence and
// the message of ended and error events.
type Event struct {
	Gen  int     `json:"gen"`
	Type string  `json:"type"`
	T    float64 `json:"t"`
	Msg  string  `json:"msg"`
	Seq  int     `json:"seq"`
}

// Player is the phone's player while the app plays.
type Player struct {
	mu      sync.Mutex
	off     func()
	onEvent func(Event)
}

// Start makes the player, which reads the manifests and licences under base
// (http://127.0.0.1:port) and reports its events to onEvent.
func Start(ctx context.Context, base string, onEvent func(Event)) (*Player, error) {
	if !Available() {
		return nil, errors.New("androidaudio: Android only")
	}
	p := &Player{onEvent: onEvent}
	p.off = mygo.Native(pluginID).On("event", func(data []byte) {
		var e Event
		if json.Unmarshal(data, &e) != nil {
			return
		}
		p.mu.Lock()
		fn := p.onEvent
		p.mu.Unlock()
		if fn != nil {
			fn(e)
		}
	})
	if err := mygo.Native(pluginID).Call(ctx, "start", map[string]any{"base": base}, nil); err != nil {
		if p.off != nil {
			p.off()
		}
		return nil, err
	}
	return p, nil
}

// call runs a method of the player with args.
func (p *Player) call(method string, args map[string]any) {
	if err := mygo.Native(pluginID).Call(context.Background(), method, args, nil); err != nil {
		log.Printf("androidaudio: %s: %v", method, err)
	}
}

// Load opens gen: the local HLS manifest under base, or a file (a podcast's
// episode) when file is set. lead is the seconds it fades in over, dur how
// long the track is, in seconds. local, when not empty, is a URI of the
// phone's own (a local track, content://): it plays where it is, not through
// the app's server.
func (p *Player) Load(gen int, file bool, lead, dur float64, local string) {
	args := map[string]any{"gen": gen, "file": file, "lead": lead, "dur": dur}
	if local != "" {
		args["uri"] = local
		args["file"] = true
	}
	p.call("load", args)
}

// Play plays gen; asked counts the app's play and pause requests as the page
// counts them.
func (p *Player) Play(gen, asked int) { p.call("play", map[string]any{"gen": gen, "asked": asked}) }

// Pause pauses gen.
func (p *Player) Pause(gen, asked int) { p.call("pause", map[string]any{"gen": gen, "asked": asked}) }

// Seek jumps to t seconds into gen.
func (p *Player) Seek(gen int, t float64) { p.call("seek", map[string]any{"gen": gen, "t": t}) }

// Volume sets how loud it plays, 0 to 1.
func (p *Player) Volume(v float64) { p.call("volume", map[string]any{"v": v}) }

// Rate plays gen at r times its speed.
func (p *Player) Rate(gen int, r float64) { p.call("rate", map[string]any{"gen": gen, "r": r}) }

// Unload lets go of gen.
func (p *Player) Unload(gen int) { p.call("unload", map[string]any{"gen": gen}) }

// Meta names what plays, with its cover, for the media notification and the
// lock screen.
func (p *Player) Meta(title, artist, album string, artwork []byte) {
	args := map[string]any{"title": title, "artist": artist, "album": album}
	if len(artwork) > 0 {
		args["artwork"] = base64.StdEncoding.EncodeToString(artwork)
	}
	p.call("meta", args)
}

// LocalTrack is one audio file of the folder of the phone picked for local
// playback: what it is called, where it is (a content URI), the folder it
// sits in, and how long it runs.
type LocalTrack struct {
	URI        string `json:"uri"`
	Name       string `json:"name"`
	Folder     string `json:"folder"`
	DurationMS int64  `json:"durationMs"`
}

// LocalFolder is what a listing of the picked folder gives: its name and its
// tracks, sorted by folder and name. Cancelled is set when the picker was
// dismissed without choosing a folder.
type LocalFolder struct {
	Name      string       `json:"name"`
	URI       string       `json:"uri"`
	Tracks    []LocalTrack `json:"tracks"`
	Cancelled bool         `json:"cancelled"`
	Choosing  bool         `json:"choosing"`
	Folders   []string     `json:"folders"`
}

// PickLocalFolder has the listener choose the folder of the phone's music to
// play, and returns its tracks. Call it off the main goroutine: it waits
// while the picker is up.
func PickLocalFolder(ctx context.Context) (LocalFolder, error) {
	var f LocalFolder
	if !Available() {
		return f, errors.New("androidaudio: Android only")
	}
	err := mygo.Native(pluginID).Call(ctx, "pickFolder", map[string]any{}, &f)
	return f, err
}

// ChooseLocalFolder lists the music of folder ("" for all of it) and
// remembers the choice for the next launches.
func ChooseLocalFolder(ctx context.Context, folder string) (LocalFolder, error) {
	var f LocalFolder
	if !Available() {
		return f, errors.New("androidaudio: Android only")
	}
	err := mygo.Native(pluginID).Call(ctx, "chooseFolder", map[string]any{"folder": folder}, &f)
	return f, err
}

// LocalFolderTracks lists the tracks of the folder picked before; Name is
// "" when none was.
func LocalFolderTracks(ctx context.Context) (LocalFolder, error) {
	var f LocalFolder
	if !Available() {
		return f, errors.New("androidaudio: Android only")
	}
	err := mygo.Native(pluginID).Call(ctx, "localFolder", map[string]any{}, &f)
	return f, err
}

// ForgetLocalFolder drops the folder picked before.
func ForgetLocalFolder(ctx context.Context) error {
	if !Available() {
		return errors.New("androidaudio: Android only")
	}
	return mygo.Native(pluginID).Call(ctx, "forgetFolder", map[string]any{}, nil)
}

// Modes tells the player's notification how the queue plays: shuffled, or
// repeating as repeat says (0 none, 1 the queue, 2 the one song).
func (p *Player) Modes(shuffle bool, repeat int) {
	p.call("modes", map[string]any{"shuffle": shuffle, "repeat": repeat})
}

// Close stops the player and lets its audio and its events go.
func (p *Player) Close() {
	p.mu.Lock()
	off := p.off
	p.off, p.onEvent = nil, nil
	p.mu.Unlock()
	if off != nil {
		off()
	}
	p.call("stop", map[string]any{})
}
