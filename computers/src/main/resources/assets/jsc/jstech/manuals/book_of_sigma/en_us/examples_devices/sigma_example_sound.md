---
section: examples_devices
order: 507
---
# Sound

Sound makes a beep or a tune through the machine, and plays a recording from its disks. This example uses the four sound calls, and one speaker found by its name. A program with a voice can tell you a craft is done, or that the power is out, while you are looking the other way.

A beep comes out of the speaker inside the case, and each new beep cuts off the one before it. A tune plays through the sound card, which plays every note of a chord. A recording from the machine's disks comes out of the monitor and the speakers linked to the computer.

## The program

```sgs Sound.sgs
using System.*;
using System.IO.*;
using System.Sound.*;
namespace Corpus;
class SoundCorpus {
    static void Main() {
        Sound.Beep(880, 200);
        bool tune = Sound.Tones("C4:250 E4 G4 C4+E4+G4:500");
        Sound.Stop();
        bool song = Sound.Play("Users/Public/Music/intro.ogg");
        Speaker desk = Speaker.Named("Desk left");
        if (desk != null) {
            bool alone = desk.Play("Users/Public/Music/alarm.wav");
            Console.PrintLine(desk.Name + alone);
        }
        Console.PrintLine("" + tune + song);
    }
}
```

For the beep and the tune, the computer is enough. For the recordings, it needs a monitor linked to it, the two files on its disk, and, on a Legacy computer, a sound card ([](jsc:sound_cards)). Change the two paths to recordings you have, such as ones Soundfoundry downloaded ([](jsc:soundfoundry)). For the last part, link a speaker and give it the name Desk left in its window ([](jsc:speakers)).

Run it, and you hear a beep, then a tune, with the recording beside it. The last line it prints is truetrue when both played.

## What the lines do

Table: Lines of the program

| Line | What it does |
| --- | --- |
| `Sound.Beep(880, 200)` | Plays a beep at 880 hertz for 200 milliseconds. |
| `Sound.Tones(...)` | Plays a tune: C4 for 250 milliseconds, then E4 and G4, then the chord C4, E4 and G4 for 500 milliseconds. It answers true when the tune plays. |
| `Sound.Stop()` | Stops the recordings the machine's programs are playing, so the next one starts in silence. |
| `Sound.Play(...)` | Plays a recording from the machine's disks. It answers false when it cannot be played. |
| `Speaker.Named("Desk left")` | Finds a speaker linked to the machine by its exact name. It gives null when none has that name. |
| `desk.Play(...)` | Plays a recording through that speaker only, and answers true when it plays. |
| `desk.Name` | The name of the speaker. |

None of these calls waits for the sound to end: the program goes on at once, so it may end while the music still plays.

> [!DEFINE] Beep
> A plain tone at one pitch, for a set time.

> [!DEFINE] Pitch
> How high a sound is, measured in hertz. 440 hertz is the note A4.

> [!DEFINE] Note
> A named pitch, such as C4, that a tune can play.

> [!DEFINE] Chord
> Several notes played together, written with plus signs, such as C4+E4+G4.

> [!DEFINE] Speaker
> A block that makes sound for the machine.

> [!DEFINE] Recording
> A music file on the machine's disk, such as an .ogg or a .wav file.

## If something goes wrong

> [!PROBLEM] Tones answers false, and no tune plays.
> Check that the machine's sound is on and that its volume is above 0.

> [!PROBLEM] A tune holds a word that is not a note, and the program stops with a message that ends "is not a note".
> Write notes such as C4, a pitch in hertz, or R for a rest.

> [!PROBLEM] A chord on the speaker inside the case sounds as its first note only.
> The computer has no sound card. Put one in, and the tune plays through it with the whole chord.

> [!PROBLEM] Speaker.Named gives null, because no speaker has that name.
> Test for null before you use the speaker, and check its name, capitals included.

> [!PROBLEM] Play answers false for a file that is missing or cannot be played.
> Check the path, the kind of the file, and that a monitor is linked to the computer.

> [!PROBLEM] A beep asks for a pitch below 20 or above 20,000 hertz.
> A beep is set to the nearest limit, so give a pitch from 20 to 20,000 hertz.

> [!SEE] jsc:soundfoundry, jsc:sigma_library
