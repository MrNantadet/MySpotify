package app

import (
	"context"
	"crypto/sha1"
	"encoding/hex"
	"log"
	"regexp"
	"strconv"
	"strings"
	"time"

	"github.com/egoist/mygo/ui"

	"vinyl/internal/l10n"
	"vinyl/internal/player/androidaudio"
	"vinyl/internal/spotify"
)

// localPrefix starts the ID of a track of the phone's own music, as the
// player queues it: its file is at a content URI of the phone, which
// LocalMedia tells the player for it.
const localPrefix = "local-"

// isLocalTrack reports whether tr is one of the phone's own files.
func isLocalTrack(tr *spotify.Track) bool { return strings.HasPrefix(tr.ID, localPrefix) }

// localID is the ID of the local track at uri: a hash of the URI, so the
// same file is the same track across launches.
func localID(uri string) string {
	sum := sha1.Sum([]byte(uri))
	return localPrefix + hex.EncodeToString(sum[:8])
}

// localMedia tells the player where a local track is (player.LocalMedia):
// m is the file itself, a URI of the phone, and how long it runs.
func (a *app) localMedia(uri string) (*spotify.Media, bool) {
	const head = "spotify:track:" + localPrefix
	if !strings.HasPrefix(uri, head) {
		return nil, false
	}
	m, ok := a.localByID[strings.TrimPrefix(uri, "spotify:track:")]
	if !ok {
		return nil, false
	}
	return &m, true
}

// localKbps is the bitrate a downloaded file's name ends with, as
// " (128 kbps)" or "[128 kbps]": not part of the title.
var localKbps = regexp.MustCompile(`(?i)\s*[\[(]\s*\d+\s*kbps\s*[\])]`)

// splitLocalName reads a local file's name as its title, and its artist when
// it is named "Artist - Title".
func splitLocalName(name string) (title, artist string) {
	if i := strings.LastIndex(name, "."); i > 0 {
		name = name[:i]
	}
	name = strings.TrimSpace(name)
	if a, t, ok := strings.Cut(name, " - "); ok && strings.TrimSpace(a) != "" && strings.TrimSpace(t) != "" {
		return strings.TrimSpace(localKbps.ReplaceAllString(t, "")), strings.TrimSpace(a)
	}
	return strings.TrimSpace(localKbps.ReplaceAllString(name, "")), ""
}

// setLocalFolder turns the listing of the folder picked into the tracks the
// player queues, and where each one's audio is.
func (a *app) setLocalFolder(f androidaudio.LocalFolder) {
	a.localFolder = f.Name
	tracks := make([]spotify.Track, 0, len(f.Tracks))
	byID := make(map[string]spotify.Media, len(f.Tracks))
	used := map[string]bool{}
	for _, lt := range f.Tracks {
		id := localID(lt.URI)
		for used[id] {
			id += "x"
		}
		used[id] = true
		title, artist := splitLocalName(lt.Name)
		album := lt.Folder
		if album == "" {
			album = l10n.T("本地音乐")
		}
		name := artist
		if name == "" {
			name = lt.Folder
		}
		var artists []spotify.Artist
		if name != "" {
			artists = []spotify.Artist{{Name: name}}
		}
		tracks = append(tracks, spotify.Track{
			ID:       id,
			Name:     title,
			Artists:  artists,
			Album:    spotify.Album{Name: album},
			Duration: lt.DurationMS,
		})
		byID[id] = spotify.Media{File: lt.URI, Duration: time.Duration(lt.DurationMS) * time.Millisecond}
	}
	a.localTracks, a.localByID = tracks, byID
	a.redraw()
}

// loadLocal lists the tracks of the folder picked before, reading them in
// the background.
func (a *app) loadLocal() {
	if !androidaudio.Available() || a.localLoading {
		return
	}
	a.localLoading, a.localErr = true, ""
	go func() {
		ctx, cancel := context.WithTimeout(context.Background(), 5*time.Minute)
		defer cancel()
		f, err := androidaudio.LocalFolderTracks(ctx)
		a.post(func() {
			a.localLoading = false
			if err != nil {
				log.Printf("local: %v", err)
				a.localErr = l10n.T("无法读取本地音乐")
				return
			}
			a.localChoosing, a.localFolders = false, nil
			a.setLocalFolder(f)
		})
	}()
}

// pickLocalFolder asks for the phone's audio permission and offers the
// folders that have music, chosen in the app: Android's own folder picker
// turns down the root of storage, Download and other folders.
func (a *app) pickLocalFolder() {
	if !androidaudio.Available() || a.localLoading {
		return
	}
	a.localLoading, a.localErr = true, ""
	a.redraw()
	go func() {
		ctx, cancel := context.WithTimeout(context.Background(), 30*time.Minute)
		defer cancel()
		f, err := androidaudio.PickLocalFolder(ctx)
		a.post(func() {
			a.localLoading = false
			if err != nil {
				log.Printf("local: pick: %v", err)
				a.localErr = l10n.T("无法读取本地音乐")
				a.redraw()
				return
			}
			if f.Cancelled {
				a.redraw()
				return
			}
			if f.Choosing {
				a.localChoosing, a.localFolders = true, f.Folders
				a.redraw()
				return
			}
			a.localChoosing, a.localFolders = false, nil
			a.setLocalFolder(f)
		})
	}()
}

// chooseLocalFolder plays the music of folder ("" for all of it) and
// remembers the choice for the next launches.
func (a *app) chooseLocalFolder(folder string) {
	if !androidaudio.Available() || a.localLoading {
		return
	}
	a.localLoading, a.localErr = true, ""
	a.redraw()
	go func() {
		ctx, cancel := context.WithTimeout(context.Background(), 5*time.Minute)
		defer cancel()
		f, err := androidaudio.ChooseLocalFolder(ctx, folder)
		a.post(func() {
			a.localLoading = false
			if err != nil {
				log.Printf("local: choose: %v", err)
				a.localErr = l10n.T("无法读取本地音乐")
				a.redraw()
				return
			}
			a.localChoosing, a.localFolders = false, nil
			a.setLocalFolder(f)
		})
	}()
}

// forgetLocalFolder drops the folder picked before and its list.
func (a *app) forgetLocalFolder() {
	go func() {
		ctx, cancel := context.WithTimeout(context.Background(), 30*time.Second)
		defer cancel()
		if err := androidaudio.ForgetLocalFolder(ctx); err != nil {
			log.Printf("local: forget: %v", err)
		}
	}()
	a.localFolder, a.localTracks = "", nil
	a.localByID = map[string]spotify.Media{}
	a.localChoosing, a.localFolders = false, nil
	a.redraw()
}

// playLocalTracks plays tracks, which include the phone's own music, from
// start: no sign-in is asked for, as nothing of it comes from Spotify.
func (a *app) playLocalTracks(tracks []spotify.Track, start int) {
	if len(tracks) == 0 {
		return
	}
	a.playSource = playSource{}
	a.queuedFrom = nil
	a.pl.PlayQueue(tracks, start)
}

// localPlaying reports whether what plays is one of the phone's own tracks,
// and whether it plays.
func (a *app) localPlaying() (ours, playing bool) {
	cur := a.pl.Current()
	if cur == nil || !isLocalTrack(cur) {
		return false, false
	}
	return true, a.pl.Playing()
}

// localPage shows the phone's own music: the folder picked and its tracks.
func (a *app) localPage(c *ui.Context) {
	p := a.pal
	top, bottom := a.insets(c)
	pad := a.pagePadAt(c)
	if a.localChoosing {
		ui.Scroll(c.Key("local-choose")).Grow(1).Padding(top+pageGap, pad, bottom+48, pad).Children(func() {
			a.startMark(c)
			defer a.endMark(c)
			a.heading(c, l10n.T("本地音乐"), l10n.T("选择文件夹"))
			ui.Column(c.Key("local-folders")).Gap(10).Margin(10, 0, 16, 0).AlignItems(ui.Start).Children(func() {
				for i, folder := range a.localFolders {
					label := folder
					if label == "" {
						label = l10n.T("本地音乐")
					}
					if pillButton(c.Key("folder-"+strconv.Itoa(i)), iconFolder, label, p.hover.Over(p.bg), p.text).Clicked() {
						a.chooseLocalFolder(folder)
					}
				}
				if a.localLoading {
					ui.Text(c, l10n.T("正在读取…")).FontSize(13).TextColor(p.muted)
				}
			})
		})
		return
	}
	header := func(c *ui.Context) {
		a.heading(c, l10n.T("本地音乐"), a.localFolder)
		ui.Row(c).Wrap().Gap(10).Margin(0, 0, 16, 0).AlignItems(ui.Center).Children(func() {
			label, icon := l10n.T("选择文件夹"), iconFolder
			if a.localFolder != "" {
				label = l10n.T("更改文件夹")
			}
			if pillButton(c.Key("pick"), icon, label, p.accent, p.onAccent).Clicked() {
				a.pickLocalFolder()
			}
			if a.localFolder != "" {
				if pillButton(c.Key("forget"), iconTrash, l10n.T("移除文件夹"), p.hover.Over(p.bg), p.text).Clicked() {
					a.forgetLocalFolder()
				}
				if iconButton(c.Key("refresh"), iconRepeat, 18, p.muted, l10n.T("刷新")).Clicked() {
					a.loadLocal()
				}
			}
		})
	}
	if len(a.localTracks) == 0 {
		ui.Scroll(c.Key("local")).Grow(1).Padding(top+pageGap, pad, bottom+48, pad).Children(func() {
			a.startMark(c)
			defer a.endMark(c)
			header(c)
			switch {
			case a.localLoading:
				ui.Text(c, l10n.T("正在读取…")).FontSize(13).TextColor(p.muted).Margin(10, 0, 0, 0)
			case a.localErr != "":
				ui.Column(c).Padding(20, 0, 0, 0).Gap(12).AlignItems(ui.Start).Children(func() {
					ui.Text(c, a.localErr).TextColor(p.muted).FontSize(13)
					if ui.Button(c, l10n.T("重试")).Clicked() {
						a.loadLocal()
					}
				})
			case a.localFolder != "":
				ui.Text(c, l10n.T("这个文件夹里没有音乐")).TextColor(p.muted).FontSize(13).Margin(10, 0, 0, 0)
			default:
				ui.Text(c, l10n.T("选择手机里存放音乐的文件夹，就可以在这里播放，无需复制文件。")).TextColor(p.muted).FontSize(13).LineHeight(1.5).Margin(10, 0, 0, 0)
			}
		})
		return
	}
	head := func(c *ui.Context) {
		header(c)
		ui.Row(c).Gap(12).Margin(0, 0, 16, 0).AlignItems(ui.Center).Children(func() {
			ours, playing := a.localPlaying()
			if playPillButton(c.Key("play-all"), playing, p.accent, p.onAccent).Clicked() {
				if ours {
					a.pl.TogglePlay()
				} else {
					a.playLocalTracks(a.localTracks, 0)
				}
			}
			ui.Text(c, l10n.Count("songCount", len(a.localTracks))).FontSize(12.5).TextColor(p.muted)
			if a.localLoading {
				ui.Text(c, l10n.T("正在读取…")).FontSize(12.5).TextColor(p.muted)
			}
		})
	}
	a.trackRows(c, a.localTracks, true, head, nil, nil)
}
