# Video

How a mod on J's Core takes a video of what the game draws, keeps it, and plays it on a screen of its own. The Core
has a coder and a file format of its own, in plain Java, quick enough to take the game's picture as it is played; the
telephones of J's Computers film with it. Everything here is experimental: its shape may still change.

*Added 2026-12-22.*

There are two packages. `dev.jstech.core.video` knows nothing of the game: the coder, the reader and the file, which a
server or a tool uses too. `dev.jstech.core.client.video` is the player's side: taking a video, hearing the sounds
round it, and playing one.

## Taking one

A `VideoRecorder` is offered every picture the game draws and takes the ones that fall due at its pace. The picture
comes back from the graphics card a frame or two later, and threads of its own shrink it, code it and write the file,
so the game never waits.

```java
// The largest picture of sixteen by nine the window holds, with no more than 1,080 rows, at 60 a second.
final RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
final VideoShape shape = VideoShape.within(main.width, main.height, 16, 9, 1080, 60);
final VideoRecorder recorder = new VideoRecorder(shape, new VideoPace(60, 30, 24, 15, 10),
        VideoEncoder.worth(shape), 1, file);
final HeardSounds sounds = HeardSounds.begin(System.nanoTime());

// Every frame, on the game's thread, once what is filmed is drawn:
recorder.drawn(VideoSource.middle(main.getColorTextureId(), main.width, main.height, shape.width(), shape.height()),
        System.nanoTime(), Minecraft.getInstance().getFps());

// At the end; the file is whole when the future completes, off the game's thread.
final long now = System.nanoTime();
recorder.finish(sounds.end(now), now).thenAccept(index -> ...);
```

| Class | What it is |
| --- | --- |
| `VideoShape` | The size of its pictures and the most of them a second. `within` finds the largest one a source holds, never larger than what it is taken from. |
| `VideoPace` | How many pictures a second it takes: the first of the steps given that the game reaches, and one down whenever the machine does not write them in time. |
| `VideoSource` | What is filmed: a texture and the part of it. `middle` is the largest middle of the shape wanted. |
| `HeardSounds` | The sounds the game plays meanwhile. Nothing is recorded: each is written down with how loud, how high, from which side and how long it was heard, and the game of whoever watches plays it. |
| `VideoEncoder.worth(shape)` | The bits a second a video of that shape looks well at. |

The `slower` of a recorder shows it that many times slower than it was taken: 60 pictures a second shown at half speed
are slow motion.

## Playing one

`VideoPlayer` plays a file. It draws a little ahead on a thread of its own, and is asked for its texture each frame:

```java
final VideoPlayer player = new VideoPlayer(file, AudioChannels.MUSIC, () -> volume);
player.play();
// Every frame it is on a screen:
final VideoTexture picture = player.picture();
if (picture.ready()) {
    graphics.blit(picture.name(), x, y, 0, 0, width, height, width, height);
}
player.seek(12_500);     // milliseconds
player.close();
```

A player nobody asks for its picture pauses after a second and closes its file after twenty, so a window closed
without a word leaves nothing running. `VideoStrip` is the row of small pictures a player shows under the video.

## The file

A video is a `.jsv` file: a head, its pictures one after another, and at its end an index of where each is, when it is
shown and what was heard. `VideoFile.open` reads one without holding it in memory, `VideoFile.read` checks one that
came over the network, and both refuse a broken file with a `VideoException` rather than trust it.

`VideoFile.cut(from, to, out)` writes the part between two moments as a video of its own. No picture is drawn again:
the cut starts at the whole picture before `from` and is shown from there on, so it is quick and loses nothing.

`VideoEncoder` and `VideoDecoder` turn single pictures (`VideoFrame`) into packets and back, for a mod that keeps them
some other way.

## What it costs

With five threads on a desktop computer it codes about 130 pictures of 1,080 rows a second and reads about 560, at nine
to eleven megabits a second for a scene that moves. A server only keeps the files: `media.max_video_megabytes`
([settings](SETTINGS.md)) caps one, and the upload is paced as every recording's is.
