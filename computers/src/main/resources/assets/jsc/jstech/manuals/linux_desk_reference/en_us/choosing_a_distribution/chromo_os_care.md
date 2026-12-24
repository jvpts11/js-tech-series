---
section: choosing_a_distribution
order: 288
---
# Keeping ChromoOS well

ChromoOS looks after its own files, so there is little to do when one goes missing.

> [!DEFINE] Verified Boot
> The check ChromoOS makes of its own files as it starts. It puts back any that are gone, and says that it is repairing itself while it does.

Verified Boot is always on. It touches only the files of the system: yours, and those of the programs you installed, stay as they are.

> [!DEFINE] Powerwash
> The button that takes every file, program and setting off the computer and leaves ChromoOS as new. The items stored on the disk stay.

To powerwash a computer, open Settings, choose About, and press Reset beside Powerwash. It asks once more before anything goes, and then the computer starts over. A disk that ChromoOS shares with another system cannot be powerwashed.

## If something goes wrong

> [!PROBLEM] The computer stops at "ChromoOS is missing or damaged."
> The kernel, /boot/vmlinuz, is gone, and Verified Boot starts from it. Put a ChromoOS medium in a drive of the computer, start from it, and choose Recover ChromoOS: your files stay, and everything else is written again.

> [!PROBLEM] The start takes longer, and says it is repairing itself.
> Files of the system were deleted or corrupted. Wait: they are back when the desktop comes up.

> [!SEE] jsc:chromo_os, jsc:first_boot
