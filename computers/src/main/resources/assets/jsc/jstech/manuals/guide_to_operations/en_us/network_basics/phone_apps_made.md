---
section: network_basics
order: 105
icon: jsc:hightide_wave
---
# Apps made by players

You can write an app for a portable in Sigma#, run it on your own, and publish it for everyone on the network.

> [!DEFINE] Package
> The one file an app is installed from: .apk on Droidix, .qpa on qOS and .cab on Frames Pocket.

## Installing one

A portable's store lists the apps players published on the network's Mirror under Made by players, the games by themselves, the most installed first. Everything is free. Press one to read what it does and Install to have it.

Droidix also installs an .apk from its files: turn on Unknown apps in Developer options ([](jsc:portable_settings)), open Files and pick a package from the portable or from a computer of the network. qOS installs only from its store, or from Virtual Studio.

The first time an app wants the camera, your location or to send you notifications, it asks, and says why. What you answered can be changed under Privacy in the settings. An app runs while it is open, and three can be open at once; closed, it does something only now and then.

## Making one

1. In Virtual Studio, make a new project from the Phone App template. Its first page is `MainPage.sgs`, and `app.manifest` holds the app's name, its version, its maker and the drawing of its icon.
2. Choose the family to build for in the toolbar: Droidix, qOS or Frames Pocket.
3. Press Start with the emulator chosen. The app runs in the Emulator pane, on the face of a portable of that family.
4. Turn on Developer options on your own portable, choose it instead of the emulator and press Start: the package goes over the Wi-Fi and opens on it.
5. Build, then Publish, puts it in the Mirror's store. The network needs a Mirror ([](jsc:mirror)).

At a prompt, `sigma build --app <folder>` writes the package into the project's `bin` folder; add `--target qos` or `--target frames_pocket` for another family. The pages, the buttons and the calls an app has are in [Phone apps](jsc:sigma_phone_apps) of The Book of Sigma.

## If something goes wrong

> [!PROBLEM] Virtual Studio does not list your portable.
> It lists only portables that are yours, switched on, on the same network, with From Virtual Studio on in Developer options.

> [!PROBLEM] The store lists nothing made by players.
> Nobody has published an app for this family on the network, or the network has no Mirror.

> [!PROBLEM] An app stopped.
> It ran out of memory, or an error was left uncaught. Its last words are on its screen. Run it from Virtual Studio to see the whole error.

> [!SEE] jsc:portables, jsc:portable_settings, jsc:mirror
