# Zero Hour

An offline clock for Android 8 and newer with one-time and recurring alarms, a lap stopwatch and a countdown timer. Zero Hour uses native Android views and needs no network permission.

## Install and update with Obtainium

1. Install [Obtainium](https://obtainium.imranr.dev/) on your Android phone.
2. In Obtainium, choose **Add app** and paste the GitHub repository URL `https://github.com/b14nks/Zero-Hour`.
3. Add the app and select **Install**. If Android prompts you, allow Obtainium to install apps.

Obtainium tracks stable GitHub releases. If you already have the same version from the local F-Droid feed, keep it installed and add the repository in Obtainium for future updates. You can disable the local feed.

For a manual install, [download ZeroHour.apk](https://github.com/b14nks/Zero-Hour/releases/latest/download/ZeroHour.apk) or [view the latest release](https://github.com/b14nks/Zero-Hour/releases/latest).

## Preview

![Clock and alarm preview](Preview0.png)
![Stopwatch and timer preview](Preview1.png)

These previews use sample data and the app’s dial drawing code. Fonts and spacing may vary on Android.

## Credits

[Soham Waychal’s Evangelion UI (EVA-UI)](https://www.ff.bio/ui/evangelion) inspired the segmented dials, countdown colors and control panels. The [Evangelion UI repository on GitHub](https://github.com/kernelzeroday/evangelion-ui) is a community mirror by kernelzeroday. Zero Hour implements its own Android controls and graphics.

## Optional local F-Droid installation

1. After following the build instructions below, connect the PC and Android phone to the same trusted private Wi-Fi. Run **Install with F-Droid.cmd** on this PC. If Windows prompts, allow access on private networks only.
2. On the phone, open the repository settings in a current F-Droid client. Add a repository by scanning the QR code shown in the PC browser or copying the whole URL including the fingerprint.
3. Refresh the repository, find **Zero Hour**, and install. Keep the terminal open until the download finishes. Close it to stop serving. Disable the local repository when offline to avoid refresh errors.

This is a custom signed F-Droid v2 repository. It is available only while the launcher is running. If your network isolates devices or the address changes, transfer `ZeroHour.apk` directly or relaunch and add the new URL. No public catalog listing has been made.

## Use

**Clock** shows 24-hour local time. To place a clock on your home screen, open your launcher’s widget picker and drag **Zero Hour** onto the home screen. The widget uses your phone’s local time and 12/24-hour preference. Tap it to open the app.

In **Alarm**, tap **Add alarm**, choose a time and tap **Next**. Tap the sound row to choose a tone, then select any combination of days. Tap **Save** to repeat weekly, or **Once** for a single alert. Saving with no days selected also creates a one-time alarm.

Tap an existing time to edit its sound or repeat days. In **Alarm / Sound**, select a tone and tap **Preview** to hear up to five seconds at alarm volume. Tap **Stop** to end the preview early. **More** opens Android’s picker for additional sounds. Choose **Default alarm** to follow your system setting.

Tap **Apply** to return to the editor, then **Save** or **Once** to commit the change. Canceling the sound picker keeps the previous choice. Canceling the editor discards pending changes. Alarms use the default alarm sound until you choose another. If a saved sound becomes unreadable, Zero Hour falls back to the default alarm channel. Android notification settings still apply.

Saving enables the alarm. Each time has one schedule. Tap the next date to disable it or **Off** to rearm it with the same days. Snoozing delays the current alert by five minutes and keeps the weekly schedule.

The stopwatch records cumulative lap times. Tap Set time for a custom countdown.

Grant notification and exact alarm access when prompted, then repeat the action. Alerts use Android alarm notifications with Dismiss and, for alarms, a five-minute Snooze. Check alarm volume, notification channel settings and Do Not Disturb with a short test before relying on them. Alerts time out after five minutes. Force-stopping the app prevents alarms. After reboot, scheduled alerts are restored after unlock. A running stopwatch stops at reboot.

## Build on Windows

Use Python 3.11+ and extract the following under .work, retaining their folder names.

- [Microsoft OpenJDK 17](https://aka.ms/download-jdk/microsoft-jdk-17-windows-x64.zip)
- [Android platform 35](https://dl.google.com/android/repository/platform-35_r02.zip)
- [Android build tools 35](https://dl.google.com/android/repository/build-tools_r35_windows.zip)

Run `python build.py`, then `python -m pip install --target .work/packages qrcode==8.2`, `python repository.py --prepare` and `python verify.py`. Update the app version in the manifest and repository script together for future releases.

Keep .work private. Back up its two .p12 signing keys and corresponding .pass files securely. The passwords are stored beside the keys and should be protected together. Losing the keys breaks update continuity. Never distribute .work. Only repo contains public repository files.

To update an existing installation of Zero Hour, keep the Android package ID unchanged and sign the new APK with the original release key.
