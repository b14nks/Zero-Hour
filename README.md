# ZeroHour

An offline clock for Android 8 and newer with one-time and recurring alarms, a lap stopwatch and a countdown timer. ZeroHour uses native Android views and needs no network permission.

## Moving from 2.0 or earlier

ZeroHour 2.1 and later use the Android package ID `app.zerohour.android`. Android installs it alongside the [previous app](https://github.com/b14nks/Zero-Hour/releases/tag/v2.0). Your alarms, settings and widgets do not transfer automatically.

1. Keep the previous app installed while you set up ZeroHour. In Obtainium, remove the old tracking entry without uninstalling the app. Add the repository again using the steps below. You can also install the APK directly first.
2. Grant notification and alarm access, recreate your alarms and widgets, and test a short alarm.
3. Disable old alarms to avoid duplicates. Remove the previous app only once you have verified the new setup.

## Install and update with Obtainium

1. Install [Obtainium](https://obtainium.imranr.dev/) on your Android phone.
2. In Obtainium, choose **Add app** and paste the GitHub repository URL `https://github.com/b14nks/Zero-Hour`.
3. Add the app and select **Install**. If Android prompts you, allow Obtainium to install apps.

Obtainium tracks stable GitHub releases. If you already have the same version from the local F-Droid feed, keep it installed and add the repository in Obtainium for future updates. You can disable the local feed.

For a manual install, [download ZeroHour.apk](https://github.com/b14nks/Zero-Hour/releases/latest/download/ZeroHour.apk) or [view the latest release](https://github.com/b14nks/Zero-Hour/releases/latest).

## Follow KRNL

Theme sharing is available from ZeroHour 2.11. Landscape sharing requires ZeroHour 2.12 or later and a [KRNL release](https://github.com/b14nks/KRNL/releases/latest) with **Share landscape** in the same Android profile.

1. In ZeroHour, open the gear, enable **Follow KRNL theme**, **Follow KRNL landscape**, or both, and tap **Apply**.
2. In **KRNL → Settings → App connections → Zero Hour**, enable the corresponding **Share preset** or **Share landscape** switches.

ZeroHour follows the last applied choice for each enabled setting. All 20 presets and nine scenes are supported. **None** hides the landscape. Previews, custom colors, weather, location, motion settings, alarms and timers stay separate. ZeroHour uses its own sunrise and sunset settings.

Turning off sharing in KRNL stops new updates. Turning off either switch in ZeroHour and tapping **Apply** restores the previous local choice. Choosing a local theme or landscape and applying stops following just that setting.

## Themes

Choose **Frutiger Aero** and **Mountain sunset** for the lake and green hills. With Dynamic landscape enabled, the sun and moon follow ZeroHour’s daylight cycle. The moon uses an approximate lunar phase. [KRNL 1.22.1](https://github.com/b14nks/KRNL/releases/tag/v1.22.1) and later share these choices independently using the existing preset and landscape controls. [Preview the Aero clock](previews/Frutiger-Aero.png)

In 2.13.1, the clouds drift gently on the live mountain banner using the clock’s existing timer. Previews and reduced motion keep the sky still. The cloud effect works offline and uses no weather service.

![Frutiger Aero lake by day and night](previews/Aero-Landscape.png)

Tap the gear and open **Theme** or **Landscape** to preview a combination. Tap **Apply** to save both choices or **Cancel** to keep your current settings. Themes update all four tabs, dialogs, alerts and both widgets. Landscapes appear below the date on the Clock tab. They are drawn locally. Location permission is optional.

[Browse the theme and landscape gallery](previews/README.md)

| Phosphor | Sakura | Gameboy |
| --- | --- | --- |
| ![Pine forest](previews/Phosphor.png) | ![Japanese torii gate](previews/Sakura.png) | ![Pixel-art castle](previews/Gameboy.png) |

New installations follow Android with Paper in light mode and Monochrome in dark mode. Existing theme choices remain in place. Choose **Display → Theme → Follow device** and tap **Apply** to return to automatic switching. This turns off Follow KRNL theme and leaves landscape sharing alone.

**Themes** include EVA-UI, EVA-UI Modern, EVA-UI Mono, Nothing, Paper, Frost, Phosphor, Amber, Blueprint, Sakura, Midnight, Monochrome, Solaris, Industrial, Ocean, Bonsai, Vapor, Oxide, Gameboy and Frutiger Aero.

**Landscapes** include Mountain sunset, City skyline, Pine forest, Ocean waves, Desert dunes, Japanese torii gate, Lunar surface, Synthwave grid and Pixel-art castle. None is the default.

Choose a landscape and leave **Dynamic landscape** on to follow local time. Open **Sunrise / sunset** and enter a U.S. city and state (Boston, MA or Boston, Massachusetts) or a ZIP code (02108). Tap **Find** and check the match. You can also choose **Use approximate location** or enter latitude and longitude manually. Tap **Set**, then **Apply**. ZeroHour stores coordinates rounded to one decimal place (0.1°) locally and calculates sunrise and sunset offline as the seasons change. Opening the app also rounds any previously saved coordinates to this precision. It never tracks you in the background. Update the location after travel. **Reset to fixed hours** followed by **Apply** clears your coordinates and restores the default 6 AM to 6 PM cycle. Clouds drift by day and stars twinkle at night. **Reduce motion** stops these effects while the sky still follows the clock. Turn **Dynamic landscape** off for the original still scene.

![Nine landscapes at dawn, noon, dusk and midnight from left to right](previews/cycle.png)

| EVA-UI | Nothing | Paper |
| --- | --- | --- |
| ![EVA-UI](Preview0.png) | ![Nothing](Nothing.png) | ![Paper](Paper.png) |

EVA-UI Modern pairs amber controls with blue details. EVA-UI Mono uses grayscale throughout. Both use square panels and tabular sans-serif digits. They hide Subtle glow while preserving its saved value.

Nothing uses dotted digits, rounded controls and a red accent. Paper uses a warm light background, olive accents and plain numerals. Both palettes follow [KRNL](https://github.com/b14nks/KRNL).

## Preview

| Clock | Alarm | Stopwatch | Timer |
| --- | --- | --- | --- |
| ![Digital and Synapse](Preview0.png) | ![Alarm field](Preview1.png) | ![Phase convergence](Preview2.png) | ![Power countdown](Preview3.png) |

Rendered in Android simulation with sample data. [Display settings](Display.png) · [Alarm screen](Ringing.png)

## Display and controls

Tap the gear in the top bar to select **Digital + Synapse**, **Synapse only** or **Digital only**. The six connector columns fill in ten-second groups. In Synapse only, the top two tracks count hours and minutes. Reduce motion overrides animations. Scanlines, glow, Japanese labels, tap sounds and timer hundredths are independently selectable.

The alarm field is dim when off, orange when armed and mint during a five-minute snooze. It animates during the last 15 minutes and turns red when ringing. The **Next alarm** widget shows the nearest scheduled alarm and opens the Alarm tab. A digital clock widget is also available.

Under **Display settings → Privacy**, enable **Hide alarm times in notifications** and tap **Apply**. Future alarm notifications say “Alarm ringing” on both locked and unlocked screens. Android controls which actions are visible while locked. This setting leaves timers, the current clock on the ringing screen, widgets, and Android’s own next-alarm display unchanged.

On supported devices ZeroHour requests full-screen notification access for ringing alarms and finished timers. On Android 14 or later, the gear panel links to the system setting. Android may show a notification instead, especially while the phone is unlocked. Tap it for the full alert. The notification also has action buttons.

Phase convergence compares the last six splits to the mean of all completed laps. Mint is faster, orange slower. The history strip covers up to 24 laps. Sync measures consistency as 100% minus the mean absolute deviation divided by the average lap time, expressed as a percentage and floored at zero.

The timer shows remaining power, switches to amber at 25% and turns red at 10% or during the last ten seconds. Optional hundredths appear in the final minute.

[Version 1.5](https://github.com/b14nks/Zero-Hour/releases/tag/v1.5) and [version 2.0](https://github.com/b14nks/Zero-Hour/releases/tag/v2.0) remain available as archives.

## Credits

Offline U.S. postal lookup uses the [GeoNames postal directory](https://download.geonames.org/export/zip/US.zip) from [GeoNames](https://www.geonames.org/) under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). ZeroHour filters postal entries, rounds coordinates, and combines ZIP centers by postal city and state. Coverage varies. Use a ZIP if a city alias is missing. To regenerate the included index, run `python places.py path/to/US.zip`.


[Soham Waychal’s Evangelion UI (EVA-UI)](https://www.ff.bio/ui/evangelion) inspired the Synapse connectors, hexagonal fields, phase plots and countdown displays. The [Evangelion UI repository on GitHub](https://github.com/kernelzeroday/evangelion-ui) is a community mirror by kernelzeroday. ZeroHour implements its own Android controls and graphics.

## Optional local F-Droid installation

1. After following the build instructions below, connect the PC and Android phone to the same trusted private Wi-Fi. Run **Install with F-Droid.cmd** on this PC. If Windows prompts, allow access on private networks only.
2. On the phone, open the repository settings in a current F-Droid client. Add a repository by scanning the QR code shown in the PC browser or copying the whole URL including the fingerprint.
3. Refresh the repository, find **ZeroHour**, and install. Keep the terminal open until the download finishes. Close it to stop serving. Disable the local repository when offline to avoid refresh errors.

This is a custom signed F-Droid v2 repository. It is available only while the launcher is running. If your network isolates devices or the address changes, transfer `ZeroHour.apk` directly or relaunch and add the new URL. No public catalog listing has been made.

## Use

**Clock** shows 24-hour local time. To place a clock on your home screen, open your launcher’s widget picker and drag **ZeroHour** onto the home screen. The widget uses your phone’s local time and 12/24-hour preference. Tap it to open the app.

In **Alarm**, tap **Add alarm**, choose a time and tap **Next**. Tap the sound row to choose a tone, then select any combination of days. Tap **Save** to repeat weekly, or **Once** for a single alert. Saving with no days selected also creates a one-time alarm.

Tap an existing time to edit its sound or repeat days. In **Alarm / Sound**, select a tone and tap **Preview** to hear up to five seconds at alarm volume. Tap **Stop** to end the preview early. **More** opens Android’s picker for additional sounds. Choose **Default alarm** to follow your system setting.

Tap **Apply** to return to the editor, then **Save** or **Once** to commit the change. Canceling the sound picker keeps the previous choice. Canceling the editor discards pending changes. Alarms use the default alarm sound until you choose another. If a saved sound becomes unreadable, ZeroHour falls back to the default alarm channel. Android notification settings still apply.

Saving enables the alarm. Each time has one schedule. Tap the next date to disable it or **Off** to rearm it with the same days. Snoozing delays the current alert by five minutes and keeps the weekly schedule.

The stopwatch records cumulative lap times. Tap Set time for a custom countdown.

Grant notification and exact alarm access when prompted, then repeat the action. Alerts use Android alarm notifications with Dismiss and, for alarms, a five-minute Snooze. Check alarm volume, notification channel settings and Do Not Disturb with a short test before relying on them. Alerts time out after five minutes. Force-stopping the app prevents alarms. After reboot, scheduled alerts are restored after unlock. A running stopwatch stops at reboot.

## KRNL clock commands

With KRNL 1.15 or newer, type **alarm 7:30** for the next 07:30 or **timer 15m** for a 15-minute countdown. ZeroHour opens the corresponding tab. Allow notifications and alarm access before relying on alerts. If access is blocked, grant it and repeat the command.

The Android entry point requires com.android.alarm.permission.SET_ALARM. It accepts a one-time hour and minute or a duration of 1–86,400 seconds. Repeating alarms, ringing or snoozed alarms, and running or paused timers are preserved. Reset a timer before starting a different one. The standard launcher entry point cannot schedule requests.

## Build on Windows

Use Python 3.11+ and extract the following under .work, retaining their folder names.

- [Microsoft OpenJDK 17](https://aka.ms/download-jdk/microsoft-jdk-17-windows-x64.zip)
- [Android platform 35](https://dl.google.com/android/repository/platform-35_r02.zip)
- [Android build tools 35](https://dl.google.com/android/repository/build-tools_r35_windows.zip)

The build requires the existing release keystore and password in `.work/release.p12` and `.work/release.pass`. The optional F-Droid feed requires the matching `.work/repository.p12` and `.work/repository.pass`. The scripts stop if required files are missing. Independent builds need their own signing identity and cannot update official installs.

Run `python build.py`, then `python -m pip install --target .work/packages qrcode==8.2`, `python repository.py --prepare` and `python verify.py`. For future releases, update the version in AndroidManifest.xml and rebuild. The local feed checks the APK package, version and signing certificate before indexing it. SDK and permission metadata come from the APK.

Keep .work private. Back up its two .p12 signing keys and corresponding .pass files securely. The passwords are stored beside the keys and should be protected together. Losing the keys breaks update continuity. Never distribute .work. Serve only the files allowlisted by repository.py. Keep archived local builds outside the feed.

To update an existing installation of ZeroHour, keep the Android package ID unchanged and sign the new APK with the original release key.
