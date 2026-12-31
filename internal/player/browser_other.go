//go:build !linux && !android

package player

func startExternalBrowser(w *Web) (bool, error) { return false, nil }
