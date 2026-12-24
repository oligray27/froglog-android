# FrogLog for Android

The Android app for [FrogLog](https://froglog.co.uk), with home screen widgets, a layout for foldable phones, and Remote Start, which starts games on your PC through [LilyPad](https://wiki.froglog.co.uk/lilypad).

**[Download the latest version](https://github.com/oligray27/froglog-android/releases/latest)**. The [wiki](https://wiki.froglog.co.uk/android-app) explains how to install and use it.

## Install and update with Obtainium

1. Install [Obtainium](https://obtainium.imranr.dev).
2. Add app, paste this repository's URL, and leave the source as GitHub.
3. Install the APK it finds. Obtainium then tells you when a new release is out.

Releases are named `froglog-<version>.apk` and are all signed with the same key, so each one installs over the last, including version 2 over version 1.

## The code here is version 1's

Version 1 was a [Capacitor](https://capacitorjs.com) app that wrapped the website. Version 2, from December 2026, is a new app written in React Native, and its source isn't public. This repository is still where its releases are published, but the "Source code" files GitHub attaches to each release are version 1's.

Version 1 is retired and gets no more updates. Its code stays here for anyone who wants to read or build on it.

### Building version 1

You need the Android SDK, JDK 17 or later (Android Studio's bundled one works) and Node.

```
npm install
cd android
./gradlew assembleLiveDebug     # signed with your debug key
```

Push notifications and the widgets' background refreshes need `android/app/google-services.json` from your own Firebase project. Without it the app builds, but push does nothing.

The widgets are in `android/app/src/main/java/uk/co/froglog/app/widgets/`.

## Licence

Copyright (C) 2026 Oli Gray. The code in this repository is licensed under the [GNU General Public License v3.0](LICENSE): you can use, study, change and share it, but anything you distribute that is built on it must be released under the same licence, with its source. That doesn't cover version 2.

The FrogLog name, the frog and lily pad artwork and the app's icons are not covered by it, and are not licensed for reuse.
