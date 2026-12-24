---
section: social_and_media
order: 90
icon: jsc:cd_rom
---
# Soundfoundry

Soundfoundry, by Voidsoft, plays songs on the computer, from a file or from the network. The Media Player that comes with your desktop plays only the songs already on the computer ([](jsc:media_player)); Soundfoundry also finds new ones, keeps playlists, shares songs and records vinyl.

It installs on every desktop but the one of UNIX System V, on a Legacy computer or newer, and takes 4 megabytes (MB) of disk space. Its CD is of the Legacy era: look in the abandoned buildings of that era ([](jsc:abandoned_buildings)), buy it from a Programmer ([](jsc:computer_villagers)), or install `soundfoundry` when your network's Mirror holds it ([](jsc:programs)).

A Legacy computer needs a sound card for it. Without one, the song line says NO SOUND CARD INSTALLED, and the volume, balance and playlist buttons turn grey. From the Transition on, the board has sound of its own ([](jsc:sound_cards)). You also need a monitor or speakers for the sound to come out of ([](jsc:speakers)).

## Your first song

The mod brings no music of its own. The songs come from you, from the server you play on, or from music discs.

1. Open Soundfoundry and find Import from Your Computer... It is in the menu of the small player, and on the Your Library page of the wide window.
2. Choose a song from the real computer you play Minecraft on. It takes Ogg Vorbis (.ogg) and Wave (.wav) files.
3. The song is copied into the music folder of the computer. Pick it, and press play.

A song takes its own size on the disk. Whoever runs the server sets how large a song may be, 32 MB if they changed nothing.

> [!DEFINE] Playlist
> The list of songs queued to play, in order.

## Its two looks

The window depends on the desktop. On Frames 10 and newer, and on KDE Plasma, GNOME and Cinnamon from the Standard era on, it is a wide window with a sidebar, made for streaming. On every other desktop it is a small player of metal plates.

The small player has a SHUFFLE and a REPEAT button, and a PL button that shows the playlist, where ADD, REM and SEL work. NET opens the network share window. The volume and the balance are sliders, and the song line shows MONO or STEREO, and its bit rate and sample rate. One button says where the sound goes:

Table: Output button

| Label | Plays the sound through |
| --- | --- |
| `OUT -` | Nothing. |
| `OUT MON` | The monitor. |
| `OUT SPK` | The speakers. |
| `OUT MON+SPK` | The monitor and the speakers. |

Its menu holds the ways to fill the playlist: open a file or a folder, add to the playlist, remove or keep the selected songs, sort the list, and save or open a playlist. A playlist holds at most 500 songs, and its name is at most 32 characters.

The wide window has its pages in the sidebar:

Table: The pages of the wide window

| Page | What is there |
| --- | --- |
| Home | The albums of the catalogue, and what the network has. |
| Search | Songs by any word of their name, artist or album. |
| Your Library | The songs in this computer's music folder, with the buttons that import one and send one to the network. |
| Vinyl | The Vinyl RW Drive on the computer's cable. |
| Playlists | The Liked Songs and the playlists you make. |

At the foot of the sidebar you pick the Soundfoundry Server it streams from. With none on the network, this window plays the computer's own files and nothing else.

## Songs from the network

On the small player, NET opens the share window, whose tabs are SEARCH, DOWNLOADS and SHARED. It searches two places: Voidsoft Music, the catalogue of albums that whoever runs the server offers, and the Shared folder in the music folder of each computer of your network that has Soundfoundry. Put a song in your own Shared folder, and the others find it.

A search finds every word you type in a song's title, artist, album or file name, in any order and any case. A query holds at most 64 characters. Songs from the network arrive at the speed of the slowest cable on the way, and several downloads at once share that speed.

A song plays from one of three places: a file on this computer's disk, a song of the library that this computer already has on its own disk, or a stream from the Soundfoundry Server the computer picked. A downloaded or imported song is kept in the music folder of the computer.

> [!DEFINE] Stream
> A song sent while it plays, instead of kept on the computer first.

> [!DEFINE] Share
> A song sent to the server's library, so that the others on the network can play it.

## Soundfoundry Server

The Soundfoundry Server runs on a server in a rack. It streams the music catalogue to every Soundfoundry on the network ([](jsc:server_racks)). Its library is the songs in its own music folder, and each computer's shared songs sit in a folder named after that computer. The Upload to network button of Your Library sends one there.

It comes on a USB stick of the Standard era, found and sold as the player is, and a Mirror calls it `sfserver`. It takes 32 MB of disk space.

> [!DEFINE] Soundfoundry Server
> The service on a rack server that streams the network's music to every Soundfoundry you play it on.

The server streams only while it has the memory to hold the stream open, 4 MB for each computer that listens. So a computer asks to listen before it plays, and asks again every little while.

## On a telephone

Soundfoundry is Droidix's own music app, and the stores of qOS and Frames Pocket have it ([](jsc:portable_apps)). It plays the network's Soundfoundry Server wherever an access point reaches the telephone, and keeps songs on it to play with no network. The music goes on with the screen closed, and the lock shows its controls.

## Vinyl

With a Vinyl RW Drive on the computer's cable ([](jsc:vinyl_rw_drives)), Soundfoundry records the music discs a jukebox plays and cuts them onto vinyl. On the small player, the VNL button opens the drive's plate, with Record, Stop, Cut and Eject and the list of recordings; on the wide window, the Vinyl page in the sidebar does the same. The recordings are kept in Music/Vinyl.

## If something goes wrong

> [!PROBLEM] The song line says NO SOUND CARD INSTALLED.
> Install a sound card in the computer.

> [!PROBLEM] The song plays, and you hear nothing.
> Look at the output button: it may play through speakers that are not linked. Then check the volume, and that a monitor or a speaker of this computer is near you.

> [!PROBLEM] The catalogue is empty.
> Nobody offered an album yet. Whoever runs the server puts the albums in the folder config/jstech/soundfoundry/catalog of the server.

> [!PROBLEM] A network song does not play.
> No Soundfoundry Server is on the network, or the server has no memory to spare for the stream. Install a Soundfoundry Server on a server in a rack of the network, or give that server more memory.

> [!PROBLEM] It does not take the song you import.
> Only .ogg and .wav files are music here. Turn an MP3 into an .ogg first, and see that the disk has room for it.

> [!SEE] jsc:sound_cards, jsc:speakers
