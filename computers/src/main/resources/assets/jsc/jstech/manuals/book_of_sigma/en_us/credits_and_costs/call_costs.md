---
section: credits_and_costs
order: 481
---
# What each call costs

A program reaches the computer, the network and other computers through calls. Each call you make costs its one instruction, plus a price on top, and both come out of the computer's credits ([](jsc:credits_per_tick)). The price depends on how much work the call does, so a call that reads a whole file costs more than one that reads a name.

You need not know the prices by heart. Virtual Studio shows the price of a call in its suggestions as you write it ([](jsc:sigma_editors)), and this page has them all. It matters when a program does something every tick: 200 instructions once are nothing, and 200 instructions every tick may be all an old computer has.

The price has three parts. The fixed part is always paid. A row is one entry of a list that the call brings back, such as one file name, and each row adds the second part. A block is 4,096 bytes, or 4 kilobytes (KB), of memory that the call reads or writes. Each block adds the third part, and a part of a block counts as a whole block.

A call that only touches the program itself is free, so only its instruction is paid. Printing to the console and reading typed lines are free, and so are the calls that look at the program's own name and arguments. Going over a long text or a long list has a price, though: a call that does costs one instruction more for every 64 letters or places it goes over.

## The price levels

Every call is priced at one of these levels. The same levels apply on every computer.

{{table}} shows the price levels.

Table: The price levels

| Level | Price in instructions | What it is for |
| --- | --- | --- |
| Glance | 5 | a look at something the computer already knows about itself |
| Glance at the network | 10 | a look at something the network already knows |
| Gather | 30 | gathering what the computer holds: its disks, its programs and what it runs |
| Read | 50 | reading from a disk or the network |
| Read, per 4 KB | 1 | added to a read for every block read |
| Write | 100 | writing, which cannot be taken back |
| Write, per 4 KB | 2 | added to a write for every block written |
| Draw | 50 | changing what a window shows, which the computer then draws again |
| Draw, per KB | 10 | added for every kilobyte of a value given to a window component, counted by whole blocks of 4 KB |
| Submit | 200 | asking the network to do work for the whole network |
| Start a thread | 49 | starting a thread, on top of the call |
| Call across a Gateway | 100 | calling a computer of another mod through a Gateway |
| Each extra argument across a Gateway | 5 | for each thing handed across a Gateway |
| Send across a Gateway | 20 | saying something to a computer across a Gateway, or turning one on or off |

An exception has a price too: a throw costs 50 instructions, and 5 instructions more for each call it leaves ([](jsc:sigma_exceptions)).

## Calls for programs and processes

Table: Program and process calls

| Call | Price in instructions |
| --- | --- |
| `Program.SetName(name)` | free |
| `Program.Name, Program.Args, Program.Current, Program.LastError(), Program.DroppedEvents` | free |
| `Program.Exit(code)` | free |
| `Program.OnMessage(handler)` | free |
| `Program.Start(path)` | 200, and the longer forms, with arguments and a priority, cost the same. |
| `Program.Shell(line)` | 200, plus 1 per row |
| `Process.Id, Process.Name, Process.Host` | free |
| `Process.Running` | 5 |
| `Process.ExitCode` | 5 |
| `Process.Wait()` | free, and so is the form with ticks. |
| `Process.Kill()` | 10 |
| `Process.Output()` | 50, plus 1 per row |
| `Process.Send(number, text)` | 10 |
| `Thread.Start(action)` | 49 |
| `Thread.Sleep, Thread.Yield, Thread.Join, Thread.Stop` | free |
| `Thread.Id, Thread.Running, Thread.Current` | free |

## Calls for files and folders

A file opened with File.Open is read into the program's own memory, so the reads and writes on it are free until Close sends them to the disk.

Table: File and folder calls

| Call | Price in instructions |
| --- | --- |
| `File.Exists, Directory.Exists` | 10 |
| `File.Size, File.Changed` | 5 |
| `File.Read, File.TryRead, File.Open` | 50, plus 1 per block |
| `File.Write, File.Append, FILE.Close()` | 100, plus 2 per block |
| `File.Delete, File.Move, File.MkDir, Directory.Make, Directory.Delete` | 100 |
| `File.List, Directory.Files, Directory.Folders` | 50, plus 1 per row |
| `File.Watch(path, handler)` | free |
| `FILE.ReadLine, FILE.Read, FILE.Scan, FILE.Write, FILE.Seek` | free |
| `Path.Combine, Path.FileName, Path.Extension, Path.Folder` | free |
| `Settings.Get, Settings.Names` | 50 |
| `Settings.Set, Settings.Remove` | 100 |
| `Settings.Path` | 5 |

## Calls for the computer and the network

Table: Computer, network and remote calls

| Call | Price in instructions |
| --- | --- |
| `Computer.Name, Cpu, Os, RamMb, FreeRamMb, Online` | 5 |
| `Computer.Disks, Programs, Processes` | 30 |
| `Network.Online, Network.Current, Network.Computer(name)` | 10 |
| `Network.Capacity, Network.Used, Network.Total(name)` | 50 |
| `Network.Computers, Network.Find(name), Network.Servers, Network.Stock, Network.Types` | 50, plus 1 per row |
| `Network.Watch, WatchBelow, WatchAbove, OnEvent` | free |
| `Network.SendTo, Network.SendAllTo` | 200 |
| `Mainframe.Online, Mainframe.PeakToday` | 10 |
| `Mainframe.Stats(type)` | 50 |
| `Mainframe.Work()` | 50, plus 1 per row |
| `RemoteComputer.Start(path)` | 200 |
| `RemoteComputer.Shell(line)` | 200 |
| `RemoteComputer.Send(number, text)` | 10 |
| `RemoteComputer.Processes()` | 50, plus 1 per row |
| `Supercomputers.WeatherToday()` | 10 |
| `Supercomputers.Top500()` | 50, plus 1 per row |
| `Gateway.Online, Current, Names, Select` | 5 |
| `Gateway.Computers, Gateway.Peripherals` | 30, plus 1 per row |
| `Gateway.Call(peripheral, method)` | 100, plus 5 for each value handed over |
| `Gateway.Send(number, text)` | 20 |
| `Gateway.TurnOn, Shutdown, Reboot` | 20 |
| `Gateway.OnMessage(handler)` | free |

The network's Operations, its query language and its messages reach furthest, so they cost the most:

Table: Operations, IQL and messages

| Call | Price in instructions |
| --- | --- |
| `Operations.Pull, Push, Craft, Update, Send, Receive` | 200 |
| `Operations.Cancel, Reprioritise, Pause, Resume, Retry, Lock, Unlock, Compose` | 200 |
| `Operations.Sample, Train, Infer, Load, Unload` | 200 |
| `Operations.Get(id)` | 50 |
| `Operations.List()` | 50, plus 1 per row |
| `Operations.OnSettled(handler)` | free |
| `Iql.Run, Query, Exec, RunFile, and the same on an IqlConnection` | 100, plus 1 per row |
| `Iql.Connect(name)` | 10 |
| `EventLog.Write(level, text)` | 100 |
| `Channel.Send(name, value)` | 200 |
| `Channel.Listen, Channel.Close` | free |
| `Port.Connect, Port.SendTo, Connection.Send, Connection.Close` | 200 |
| `Port.Listen, Port.Bind, Port.Close` | free |
| `Http.Get, Post, Put, Patch, Delete, Head, Options, Send` | 200 |
| `Http.Serve, Http.ServeSecure, and what a server listens to` | free |
| `HttpRequest.Respond(status, text)` | 200 |

## Calls for what the computer reads and commands

Table: Readings, sound and devices

| Call | Price in instructions |
| --- | --- |
| `Power, Thermal, Wireless and Navigation, each value read` | 5 |
| `DiskHealth.Of(drive), Sensors.Read(name), Signals.Radio(name), Signals.Send(name, value)` | 5 |
| `DiskHealth.All(), Sensors.Names(), Signals.Heard()` | 30 |
| `Calendar.Hour and its other values` | 5 |
| `Time.Tick, Time.DayTime, Time.Day, Stopwatch` | free |
| `Navigation.GoTo, HoldAltitude, FollowRoute, Dock, Release` | 100 |
| `Redstone.Named, In, Out, Level` | 5 |
| `Bus.Named and each setting of a Bus` | 10 |
| `CraftInterface.Named, CraftRouter.Named and each of their settings` | 10 |
| `Sound.Beep, Sound.Tones, Sound.Stop, Speaker.Named` | 5 |
| `Sound.Play(file), Speaker.Play(file)` | 50 |
| `Rotation, Scanner and Train, each call and value` | 5 |
| `Uplink.Named, Uplink.Keep, Uplink.Stock` | 5 |
| `Uplink.Order(item, amount)` | 100 |
| `MeNetwork and RsNetwork: Nearest, Count, Items, Energy, CraftingCpus` | 10 |
| `MeNetwork and RsNetwork: Craft, Insert, Extract` | 100 |
| `Done, Brought and Failure of a craft asked of them` | 5 |
| `Miner.Status and its other values` | 5 |
| `Miner.Start, Stop, SetAddress, UsePool, MineAlone` | 100 |
| `Wallet.Balance, Chain.Height, Chain.Difficulty, Chain.Reward, Pool.Of` | 10 |
| `Wallet.Address(path)` | 50 |
| `Pool.Names()` | 30 |
| `Wallet.Send(path, to, amount, label)` | 200 |

## Calls for windows

Making a widget and reading what it holds are free. What costs is changing it, because the computer has to draw it again for everyone looking at the window.

Table: Window calls

| Call | Price in instructions |
| --- | --- |
| `new Button(text), and any other widget` | free |
| `Reading a value, such as box.Text` | free |
| `Writing a value, such as label.Text = "ready"` | 50 |
| `Add and Clear on any widget, each stroke on a Canvas, OperationView.Show` | 50 |
| `Window.Show(), MessageBox.Show(title, text), and Show on a file dialog` | 100 |
| `Window.Close()` | 50 |
| `GenericComponent.Data, written` | 50, plus 40 per block |

The calls of Math, Convert, Random, Console, List, Map, Queue, Stack, Set, StringBuilder, Json, Csv, Hash and Base64 are the program's own work, so they are free but for the text and the places they go over. Regex costs 1 instruction for every 4 KB of text. What the calls of a telephone app or of a system of your own cost, Virtual Studio shows as it does for the others.

## If something goes wrong

> [!PROBLEM] A program slows down when it reads a long list.
> A call that brings back a list costs more as the list grows, one row at a time. Ask for less, or make the call once and keep its answer.

> [!PROBLEM] A call that reads a big file costs more than expected.
> Reading a file costs 50 instructions, plus 1 for each 4 KB block. A 40 KB file is ten blocks, so reading it with File.Read costs 60 instructions.

> [!PROBLEM] A script that checks the network on every tick makes the whole computer slow.
> Ask less often: count the ticks in OnTick and look once a second, every 20 ticks. Better, let the network tell you: Network.Watch costs nothing to wait on ([](jsc:network_watches)).

> [!SEE] jsc:credits_per_tick, jsc:what_operations_are
