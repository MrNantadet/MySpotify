package player

import (
	"slices"
	"testing"

	"vinyl/internal/spotify"
)

// The playback modes: in order plays the queue as it was given; shuffled
// mixes the rest with the song playing first; repeating the queue or the
// one song keep the queue's order; and back in order, the queue is as it
// was, the song playing back at its place.
func TestPlaybackModes(t *testing.T) {
	tracks := []spotify.Track{{ID: "1"}, {ID: "2"}, {ID: "3"}, {ID: "4"}, {ID: "5"}, {ID: "6"}}
	p := New(func(func()) {})
	p.Cue(tracks)
	p.at, p.track = 2, &p.queue[2]
	if p.Mode() != ModeLinear || !slices.Equal(played(p), []string{"1", "2", "3", "4", "5", "6"}) {
		t.Fatalf("in order at first: mode %v, order %v", p.Mode(), played(p))
	}

	p.SetMode(ModeShuffle)
	if p.Mode() != ModeShuffle || !p.Shuffle() || p.Repeat() != RepeatOff {
		t.Fatalf("shuffled: mode %v shuffle %v repeat %v", p.Mode(), p.Shuffle(), p.Repeat())
	}
	order, at := p.PlayOrder()
	if at != 0 || order[0] != 2 {
		t.Fatalf("shuffled: at %d, first is %d; want the song playing first", at, order[0])
	}
	if got := played(p); len(got) != 6 || !slices.Contains(got, "3") || got[0] != "3" {
		t.Fatalf("shuffled order %v, want all six tracks with the one playing first", got)
	}

	p.SetMode(ModeRepeatAll)
	if p.Mode() != ModeRepeatAll || p.Shuffle() || p.Repeat() != RepeatAll {
		t.Fatalf("repeat all: mode %v shuffle %v repeat %v", p.Mode(), p.Shuffle(), p.Repeat())
	}
	if got := played(p); !slices.Equal(got, []string{"1", "2", "3", "4", "5", "6"}) || p.at != 2 {
		t.Fatalf("repeat all: order %v at %d, want the queue's own order with the song playing third", got, p.at)
	}

	p.SetMode(ModeRepeatOne)
	if p.Mode() != ModeRepeatOne || p.Repeat() != RepeatOne {
		t.Fatalf("repeat one: mode %v repeat %v", p.Mode(), p.Repeat())
	}

	p.SetMode(ModeLinear)
	if p.Mode() != ModeLinear || p.Shuffle() || p.Repeat() != RepeatOff {
		t.Fatalf("in order again: mode %v shuffle %v repeat %v", p.Mode(), p.Shuffle(), p.Repeat())
	}
}

// One button steps through the modes in order: in order, shuffled, repeating
// the queue, repeating the one song, and back.
func TestModeCycle(t *testing.T) {
	p := New(func(func()) {})
	p.Cue([]spotify.Track{{ID: "1"}, {ID: "2"}, {ID: "3"}})
	p.at, p.track = 0, &p.queue[0]
	for i, want := range []Mode{ModeShuffle, ModeRepeatAll, ModeRepeatOne, ModeLinear} {
		p.CycleMode()
		if p.Mode() != want {
			t.Fatalf("press %d: mode %v, want %v", i+1, p.Mode(), want)
		}
	}
	// The repeat button goes to repeating the queue, the one song, and in order.
	for i, want := range []Mode{ModeRepeatAll, ModeRepeatOne, ModeLinear, ModeRepeatAll} {
		p.CycleRepeatMode()
		if p.Mode() != want {
			t.Fatalf("repeat press %d: mode %v, want %v", i+1, p.Mode(), want)
		}
	}
}
