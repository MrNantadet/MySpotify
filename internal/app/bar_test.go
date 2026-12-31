package app

import (
	"testing"

	"github.com/egoist/mygo/ui"

	"vinyl/internal/l10n"
	"vinyl/internal/spotify"
)

// In the narrowest window the player bar keeps the speaker in it, leaving
// out the bitrate's badge and the music video's button, which pushed it out;
// wider, they show (#43).
func TestPlayerBarKeepsTheSpeaker(t *testing.T) {
	a := newTestApp()
	a.settings = defaultSettings()
	a.pl.Cue([]spotify.Track{{ID: "7", Name: "那些你很冒险的梦 (Live)", Artists: []spotify.Artist{{Name: "林俊杰"}}, Duration: 199000}})
	a.pl.SetMedia(&spotify.Media{Bitrate: 256000, Video: "v"})
	for _, w := range []int{880, 1180} {
		tt := ui.NewTester(a.view, w, 600)
		tt.Frame()
		r, ok := tt.Find(l10n.T("音量"))
		if !ok || r.X+r.W > float32(w) {
			t.Fatalf("%d wide: the speaker at %+v (found %v), out of the window", w, r, ok)
		}
		_, badge := tt.Find("256k")
		if badge != (w > 880) {
			t.Errorf("%d wide: badge shown %v", w, badge)
		}
	}
}

// On a phone the bar is one compact row: the song, the heart and the
// transport fit the narrow screen, the volume moves into Now Playing, and a
// tap on the song opens it.
func TestPhonePlayerBarFits(t *testing.T) {
	a := newTestApp()
	a.settings = defaultSettings()
	a.pl.Cue([]spotify.Track{{ID: "7", Name: "Last Cross", Artists: []spotify.Artist{{Name: "Masami Mitsuoka"}}, Duration: 240000}})
	tt := ui.NewTester(a.view, 360, 800)
	tt.Frame()
	for _, label := range []string{l10n.T("打开正在播放"), l10n.T("喜欢"), l10n.T("播放/暂停"), l10n.T("下一首")} {
		r, ok := tt.Find(label)
		if !ok || r.X < 0 || r.X+r.W > 360.5 {
			t.Fatalf("%s at %+v (found %v), out of the screen", label, r, ok)
		}
	}
	if _, ok := tt.Find(l10n.T("音量")); ok {
		t.Error("the speaker shows in the phone's bar; it belongs in Now Playing")
	}
	if err := tt.Click(l10n.T("打开正在播放")); err != nil {
		t.Fatal(err)
	}
	tt.Frame()
	if !a.nowPlaying {
		t.Error("a tap on the song doesn't open Now Playing")
	}
}

// The wheel over the speaker shows the volume in percent over it, which
// its three icons hardly told (#87), and the percent goes a moment after.
func TestWheelOverTheSpeakerShowsTheVolume(t *testing.T) {
	a := newTestApp()
	a.setVolume(0.5)
	tt := ui.NewTester(a.view, 1180, 600)
	tt.Frame()
	r, ok := tt.Find(l10n.T("音量"))
	if !ok {
		t.Fatal("no speaker")
	}
	if tt.HasText("50%") || tt.HasText("60%") {
		t.Fatal("the percent shows before the wheel turns")
	}
	tt.Scroll(r.X+r.W/2, r.Y+r.H/2, 0, -40)
	tt.Frame()
	if !tt.HasText("60%") {
		t.Fatalf("turned up to %v, the percent doesn't show", a.volume)
	}
	tt.Advance(2 * volumeHint)
	if tt.HasText("60%") {
		t.Error("the percent stays")
	}
}
