---
section: library_toolkit
order: 464
---
# Path, Directory and watching a file

With these your program finds its way around the disks: it takes paths apart, makes and lists folders, reads a file's size and when it last changed, and is told when it changes. Path and Directory live in System.IO, beside File: write using System.IO.\*; at the top of the file. All of it came with Sigma# 3 ([](jsc:sigma_version_three)).

{{table}} shows the members of Path. They only work on the text of a path, so the file or the folder does not have to exist.

Table: Path members

| Member | What it gives |
| --- | --- |
| `Path.Combine(folder, name)` | The name inside the folder, with the separator the folder is written with. |
| `Path.FileName(path)` | The name at the end of the path. |
| `Path.Extension(path)` | The name's ending with its dot, such as .log, or empty text. |
| `Path.Folder(path)` | The folder the path is in. |

Folders, and the facts of a file, are handled with these members:

Table: Directory and File members

| Member | What it does |
| --- | --- |
| `Directory.Exists(path)` | True when the folder is there. |
| `Directory.Make(path)` | Makes the folder. It gives false when it cannot. |
| `Directory.Delete(path)` | Deletes the folder, when it is empty. It gives false when it cannot. |
| `Directory.Files(path)` | A List with the names of the files in it. |
| `Directory.Folders(path)` | A List with the names of the folders in it. |
| `File.Size(path)` | The file's size in bytes, or -1 when it is not there. |
| `File.Changed(path)` | The world tick the file last changed in, which you compare with Time.Tick, or -1 when it is not there. |
| `File.Watch(path, handler)` | Calls the handler with a FileEvent each time the file changes, appears or goes. It gives a Subscription: dispose of it to stop ([](jsc:sigma_dispose)). |
| `FileEvent.Path, FileEvent.Changed, FileEvent.Previous` | The path watched, and the tick it changed in now and before, -1 for a file that is not there. |

Size, Changed and Watch read the files on this machine's own drives. A watch costs nothing to set: the machine looks once a tick, as it does for a watch on the network. A program watches at most 64 things at once, files and items together.

This program reads its list again each time you save the file. It is a script, so that it stays up to be told:

```sgs Reload.sgs
using System.*;
using System.IO.*;

namespace Watching;

class Reload : IScript {
    string list = "";

    public void OnInit() {
        File.Watch("list.txt", Changed);
        list = File.Exists("list.txt") ? File.Read("list.txt") : "";
    }

    void Changed(FileEvent e) {
        list = e.Changed < 0 ? "" : File.Read(e.Path);
        Console.PrintLine("Read " + Path.FileName(e.Path) + " again");
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

> [!DEFINE] Separator
> The character between the folders of a path: a backslash on Frames and MC-DOS, a slash on the Unix systems.

## If something goes wrong

> [!PROBLEM] File.Size gives -1 for a file on another computer's share.
> Size, Changed and Watch read this machine's own drives only. Copy the file here first.

> [!PROBLEM] Directory.Delete gives false.
> Delete what is inside the folder first, its files and its folders. The folder your prompt stands in cannot be deleted either.

> [!PROBLEM] The handler of File.Watch is never called.
> The program ended: one with a Main is gone when its Main returns. Watch a file from a script, which stays up ([](jsc:sigma_entry_points)).

> [!SEE] jsc:files_and_file_handles, jsc:file_tree, jsc:network_watches
