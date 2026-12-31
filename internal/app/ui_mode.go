package app

import (
	"time"

	"github.com/egoist/mygo/ui"

	"vinyl/internal/l10n"
	"vinyl/internal/player"
)

// modeLabel is the name of playback mode m as the interface shows it.
func modeLabel(m player.Mode) string {
	switch m {
	case player.ModeShuffle:
		return l10n.T("随机播放")
	case player.ModeRepeatAll:
		return l10n.T("列表循环")
	case player.ModeRepeatOne:
		return l10n.T("单曲循环")
	}
	return l10n.T("线性播放")
}

// modeIcon is the icon of playback mode m.
func modeIcon(m player.Mode) *ui.SVG {
	switch m {
	case player.ModeShuffle:
		return iconShuffle
	case player.ModeRepeatAll:
		return iconRepeat
	case player.ModeRepeatOne:
		return iconRepeat1
	}
	return iconLinear
}

// modeChip is the playback mode in Now Playing: a pill with the mode's icon
// and name. A tap moves to the next mode (in order, shuffled, repeating the
// queue, repeating the one song), and the toast names it: one control, one
// tap, no menu.
func (a *app) modeChip(c *ui.Context, color, on, bg ui.Color) {
	pl := a.pl
	m := pl.Mode()
	label := l10n.T("播放模式") + ": " + modeLabel(m)
	b := ui.ButtonBase(c.Key("mode-chip")).Height(30).PaddingX(11).Gap(6).Radius(999).AlignItems(ui.Center).FocusRing(false).Label(label)
	fill := bg
	if b.Hovered() {
		fill = bg.Mix(ui.RGB(255, 255, 255), 0.14)
	}
	b.Background(b.AnimateColor("bg", fill, ui.Animation{Duration: 120 * time.Millisecond}))
	ic := color
	if m != player.ModeLinear {
		ic = on
	}
	b.Children(func() {
		ui.Icon(c, modeIcon(m)).Size(14, 14).TextColor(ic)
		ui.Text(c, modeLabel(m)).FontSize(12.5).FontWeight(600).TextColor(ic).SingleLine()
	})
	if b.Clicked() {
		pl.CycleMode()
	}
}
