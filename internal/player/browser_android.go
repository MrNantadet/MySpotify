//go:build android

package player

import (
	"crypto/rand"
	"encoding/hex"
	"time"

	"github.com/egoist/mygo"
)

// startExternalBrowser plays the tracks in the phone's own browser, out of
// the app: Android's web view has no key system for Spotify's encrypted
// audio, while Chrome on the phone has Widevine. The page is the one the
// hidden window loads on the desktops, driven through /commands as Linux's
// Chrome backend is. The browser comes to the front for the first tap, which
// lets the page start sound; after that it plays on in its tab while the
// listener goes back to the app, whose controls reach it through /commands.
func startExternalBrowser(w *Web) (bool, error) {
	key := make([]byte, 32)
	if _, err := rand.Read(key); err != nil {
		return false, err
	}
	controlKey := hex.EncodeToString(key)
	url := "http://" + w.addr + "/?ks=" + keySystem + "#control=" + controlKey
	w.mu.Lock()
	w.browserKey = controlKey
	w.browserMode = true
	w.browserURL = url
	w.browserOpened = time.Now()
	w.mu.Unlock()
	if err := mygo.Shell.OpenExternal(url); err != nil {
		return false, err
	}
	return true, nil
}
