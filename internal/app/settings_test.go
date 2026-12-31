package app

import (
	"os"
	"path/filepath"
	"testing"
)

// Settings saved before schema 2 no longer hide the app in the tray on close,
// while an explicit choice saved with schema 2 is kept.
func TestSettingsCloseSchemaMigration(t *testing.T) {
	dir := t.TempDir()
	t.Setenv("HOME", dir)
	t.Setenv("XDG_CONFIG_HOME", dir)
	t.Setenv("APPDATA", dir)
	path, err := settingsPath()
	if err != nil {
		t.Fatal(err)
	}
	if err := os.MkdirAll(filepath.Dir(path), 0o700); err != nil {
		t.Fatal(err)
	}
	write := func(body string) {
		t.Helper()
		if err := os.WriteFile(path, []byte(body), 0o600); err != nil {
			t.Fatal(err)
		}
	}

	// An old file where closing only hid the window must now quit on close.
	write(`{"language":"es","quitOnClose":false}`)
	if s := loadSettings(); !s.QuitOnClose || s.SchemaVersion != settingsSchemaVersion {
		t.Fatalf("old settings loaded as quitOnClose=%v schema=%d, want migrated to quit on close", s.QuitOnClose, s.SchemaVersion)
	}

	// Once the new schema is saved, turning it off keeps hiding in the tray.
	write(`{"schemaVersion":2,"language":"es","quitOnClose":false}`)
	if s := loadSettings(); s.QuitOnClose {
		t.Fatal("explicit tray choice was overwritten")
	}
}
