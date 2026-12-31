---
section: one_file
order: 301
---
# Generations, and going back

Every time you rebuild, NixOS keeps the machine as it was and makes a new one beside it. So a change that went wrong is never more than one step away from undone.

> [!DEFINE] Generation
> One of the machines a NixOS computer has been: its number, its day, and everything the file said that day.

## Going back from the prompt

1. Type nixos-rebuild list-generations and press [[Enter]], to see the ones there are. The one that is running is marked current.
2. Type sudo nixos-rebuild switch --rollback and press [[Enter]].

The computer goes back to the generation before. It fetches nothing, so it works with no network at all: what an old generation needs is still on the disk.

Going back does not touch configuration.nix. Correct the file before you rebuild, or the next generation will have the same mistake.

## Going back from the boot menu

Use this when the computer comes up wrong and you cannot get to the prompt.

1. Turn the computer on. Its menu lists the generations, the newest first.
2. Move with [[Up]] and [[Down]]. Beside the list you see what is different in the one you are on.
3. Press [[Enter]] to start it.

That is for this start alone. Press [[D]] first if you want the computer to start with it from now on.

## The room they take

A program that only an old generation uses is still on the disk, and its size counts. When you are sure you will not go back, let the old ones go:

1. Type sudo nix-collect-garbage -d and press [[Enter]].

It keeps the generation that is running and tells you how much room came back. You cannot go back to the others after it.

```command
id: jsc:command/linux/nix-collect-garbage
```

## If something goes wrong

> [!PROBLEM] The rollback says there is no generation before this one.
> You are on the first there is, or you let the older ones go.

> [!PROBLEM] The computer started with an old generation, and started with the new one the next day.
> One you pick in the menu is for that start alone. Press [[D]] on it to keep it.

> [!SEE] jsc:nixos_configuration, jsc:boot_menu
