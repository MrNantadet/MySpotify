package app

import (
	"testing"
	"time"

	"vinyl/internal/l10n"
	"vinyl/internal/player/androidaudio"
)

// A local file's name is read as its title, and its artist when it is named
// "Artist - Title"; the folder becomes tracks the player can play, each with
// the URI of its file on the phone.
func TestLocalFolderTracks(t *testing.T) {
	a := newTestApp()
	f := androidaudio.LocalFolder{Name: "Música", Tracks: []androidaudio.LocalTrack{
		{URI: "content://tree/a", Name: "Daft Punk - One More Time.mp3", Folder: "Discovery", DurationMS: 320000},
		{URI: "content://tree/b", Name: "intro.flac", Folder: "", DurationMS: 45000},
	}}
	a.setLocalFolder(f)
	if len(a.localTracks) != 2 || a.localFolder != "Música" {
		t.Fatalf("tracks=%d folder=%q, want 2 and Música", len(a.localTracks), a.localFolder)
	}
	one := a.localTracks[0]
	if one.Name != "One More Time" || one.ArtistNames() != "Daft Punk" || one.Album.Name != "Discovery" || one.Duration != 320000 {
		t.Errorf("first track = %+v, artists %q", one, one.ArtistNames())
	}
	if title, artist := splitLocalName("Disturbed - Decadence [Official Audio] (128 kbps).mp3"); title != "Decadence [Official Audio]" || artist != "Disturbed" {
		t.Errorf("splitLocalName = %q, %q; want the bitrate left out of the title", title, artist)
	}
	if intro := a.localTracks[1]; intro.Name != "intro" || intro.Album.Name != l10n.T("本地音乐") {
		t.Errorf("second track = %+v, album %q", intro, intro.Album.Name)
	}
	if !isLocalTrack(&one) {
		t.Error("a local track does not read as one")
	}
	m, ok := a.localMedia(one.URI())
	if !ok || m.File != "content://tree/a" || m.Duration != 320000*time.Millisecond {
		t.Fatalf("localMedia = %+v, %v; want the file at content://tree/a for 5m20s", m, ok)
	}
	if _, ok := a.localMedia("spotify:track:4uLU6hMCjMI75M1A2tKUQC"); ok {
		t.Error("a Spotify track reads as local")
	}
}
