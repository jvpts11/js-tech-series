---
section: network_operation
order: 108
icon: jsc:tape_library
covers_family: jsc:backups
---
# Backups and the Tape Library

The Backup Service backs the network up and puts it back. It runs on a server in a rack, like the Messenger Service, and the Backup Console is its window on any desktop computer: the service keeps the jobs and the backups, the console sets them and restores them. You install both as you install any program ([](jsc:programs)): the service on a server mounted in a rack of the network ([](jsc:network_services)), the console on the desktop you want to work from.

> [!DEFINE] Backup Service
> The service on a rack server that backs the network up and restores it.

> [!DEFINE] Backup Console
> The desktop window of the Backup Service, in four tabs: Jobs, Back up, Restore and Tapes.

{{table}} shows what a backup keeps.

Table: What a backup keeps

| Part | What it is |
| --- | --- |
| Items | What the network's storage holds. |
| Files | The files in every computer's home folder. |
| Settings | Every computer's settings. |
| .craft patterns | The recipes of the network's Crafting Computers. |
| IQL and Sigma# scripts | The scripts on every computer, and the Mainframe's saved views, procedures and jobs. |
| System images | Every computer's system, which puts a corrupted one right. |
| Teracoin wallets | Every computer's wallet files, each holding the key of its address: a lost one takes its coins with it. |

## Where it goes

A job writes its backups to a Tape Library or to a drive of another server. On a drive a backup is one file, in the drive's Backups folder, that weighs what the backup weighs. A Tape Library is cold storage, huge and slow: a tape winds to the end of what is written before it writes, and to the backup before it reads, which takes a while.

{{table}} shows the tapes.

Table: The tapes

| Tape | Era | Holds |
| --- | --- | --- |
| 9-track reel | Vintage | 150 items, 150 MB |
| DLT | Legacy | 2,560 items, 40 GB |
| LTO-3 | Transition | 1,600 items, 400 GB |
| LTO-6 | Standard | 10,240 items, 2.5 TB |
| LTO-9 | Advanced | 73,728 items, 18 TB |

On a tape, an item weighs what it weighs on a disk of the tape's era. A library takes only the tapes of its own era, and serves the network of the servers in its rack.

To set a library up, mount it in a rack of the network as you mount a server: hold it and click the front of the cabinet. Then click the cabinet with an empty hand to open the rack screen, and put the tapes in the library's slots ([](jsc:rack_equipment)).

## Making a job

1. Open the Backup Console, and press New job... in the Jobs tab. The Back up tab opens on a new job.
2. Under What to back up, type the job's Name and tick the parts it keeps. A name is one word of letters, digits and underscores.
3. Under Where, choose The Tape Library or Another server's disk. When the network has several, Next steps through them.
4. Under When, choose By hand, or As an Automation Engine job with a day and an hour.
5. Press Create. The job joins the list of the Jobs tab, where Run now runs it, Edit... changes it and Delete takes it away.

## A backup across tapes

A backup larger than the room left on a tape fills that room and goes on onto the next tape that has room. Each part is marked as one of so many. Only when all the tapes together have too little room does the job fail for want of room. In the Tapes tab, a tape filled to the end says "full" after the amount it holds, and when the last backup on a tape is one of several parts, its time reads, for example, "part 1 of 2".

## When it runs

A job runs by hand, with Run now in the Jobs tab, or at an hour you give it: every day, or one day of the week. A timed job is an Automation Engine job as well, which runs BACKUP and the job's name at that hour ([](jsc:automation_engine)), so the network needs the Automation Engine on its Mainframe for it.

## Restoring

The Restore tab lists every backup the network holds, the newest first. Choose one, then Restore. A backup on a drive comes back at once; one on a tape waits while the tape winds to it, and the bar shows how long. A backup that spans tapes is read part by part, so a restore reads every part, and it goes on from one tape to the next.

Items come back only when they stopped existing. The network keeps a book of losses: what a dead disk took, what a Defrag gave up on, what a RAID 0 lost with a drive, and what a DROP destroyed. Restoring gives back, item by item, the lesser of what the backup holds and what the book lost since the backup was made, and each loss comes back once, whatever backup you restore it from. What was taken out, exported or crafted still exists, so it never comes back: a backup undoes a DROP, not a SELECT.

> [!DEFINE] Book of losses
> The network's record of the items that stopped existing: when, how many, how and where.

Files, settings, patterns and scripts are written back over what is there now. A system image comes back only on the computers you tick, and puts each one's system back as it was, which fixes a corrupted system.

## The tapes

The Tapes tab lists the tapes of a library with their labels, what each holds and when it was last written. Label writes a name on a tape. Erase wipes it, and the backups on it go for good. Eject takes the tape out of its slot, in front of the rack. Neither touches the tape the drive is working on.

## If something goes wrong

> [!PROBLEM] The console says No Backup Service is running on this network.
> Install the Backup Service on a server in a rack of the network, and let the server run.

> [!PROBLEM] A job's last run says no room.
> Its tapes or its drive are full. Put a blank tape in the library, erase one, or choose another drive.

> [!PROBLEM] A job's last run says nowhere to go.
> Its library has no tapes, or its server or drive is gone. Edit the job and choose where it writes.

> [!PROBLEM] A timed job never runs.
> Install the Automation Engine on the Mainframe; the status bar says when there is none.

> [!PROBLEM] A restore gives nothing back.
> Nothing the backup holds was lost since it was made, or a restore already gave it back.

> [!PROBLEM] Create stays greyed out.
> A job needs a name, at least one part ticked, and somewhere to go. A name is one word of letters, digits and underscores, and the note under the parts says so when yours is not. When Where says none here, mount a Tape Library or give another server a disk.

> [!PROBLEM] The Tapes tab says there is no Tape Library on this network.
> Mount a Tape Library in a rack whose servers are on this network, and put tapes of its era in it.

> [!SEE] jsc:network_services, jsc:rack_equipment, jsc:automation_engine
