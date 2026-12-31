package player

import (
	"log"

	"vinyl/internal/player/androidaudio"
)

// nativePage is the phone's own player, the androidaudio plugin: what the
// page's JS `vinyl` object is on the desktops, in the app's process.
type nativePage interface {
	Load(gen int, file bool, lead, dur float64, local string)
	Play(gen, asked int)
	Pause(gen, asked int)
	Seek(gen int, t float64)
	Volume(v float64)
	Rate(gen int, r float64)
	Unload(gen int)
	Meta(title, artist, album string, artwork []byte)
	Modes(shuffle bool, repeat int)
	Close()
}

// startNativePlayer starts the phone's own audio player where the app has
// one (Android): the androidaudio plugin plays the local manifests and
// licences in the app itself, with Media3 and Widevine, so nothing opens
// over it and no web engine runs beside it. It reports whether it did.
func startNativePlayer(w *Web) (bool, error) {
	if !androidaudio.Available() {
		return false, nil
	}
	p, err := androidaudio.Start(w.ctx, "http://"+w.addr, func(e androidaudio.Event) {
		w.deliverEvent(pageEvent(e))
	})
	if err != nil {
		log.Printf("player: native player: %v; falling back to the browser", err)
		return false, nil
	}
	w.mu.Lock()
	w.native = p
	w.mu.Unlock()
	return true, nil
}

// namesPage reports whether the song's name goes to the page playing it: a
// phone's browser tab or its own player, which name the song for the media
// notification.
func (w *Web) namesPage() bool {
	w.mu.Lock()
	defer w.mu.Unlock()
	return w.browserMode || w.native != nil
}

// nativePlayer returns the phone's own player, nil where the page plays.
func (w *Web) nativePlayer() nativePage {
	w.mu.Lock()
	defer w.mu.Unlock()
	if w.native == nil {
		return nil
	}
	return w.native
}
