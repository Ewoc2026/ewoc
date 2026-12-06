# Troubleshooting

This page covers common issues during setup, trainer connection, riding,
workout-file import and FIT export. Start with the shortest checks first.

## Trainer Not Found

If the trainer does not appear in the scan list:

- Make sure Bluetooth is enabled on the phone or tablet.
- Wake the trainer by pedaling or powering it on again.
- Move the device closer to the trainer.
- Close other apps that may already be connected to the trainer.
- Try scanning again after a short pause.

If the trainer still does not appear:
- restart Bluetooth on the device
- restart the trainer if possible
- run the compatibility path if available

## Trainer Connects but Start Is Still Blocked

If the app connects to the trainer but you still cannot start:

- return to the setup summary
- check which setup step is still incomplete
- confirm that the rider profile has a valid FTP value
- confirm that the selected mode has a real workout or a valid telemetry-only path

The setup summary is usually the fastest place to see what still needs attention.

## Trainer Connects but the Ride Does Not Behave as Expected

Examples:
- no trainer resistance change
- targets look wrong
- session feels like telemetry only when you expected guided control

Check these first:
- confirm the selected mode is a guided workout, not telemetry only
- confirm the correct workout was selected
- confirm FTP is set to a realistic value
- confirm no other app is still controlling the trainer

If the problem continues:
- include trainer brand and model in any support message

## Distance Looks Too Large or Too Small

Open **Device setup → Distance** and review the correction factor. In
version 1.0.6, Ewoc reads standard trainer distance without the previous fixed
division by ten, so an update can change the displayed value.

If the trainer reports ten times the expected distance, use **0.100**. If the
distance is already correct, keep **1.000**. You can enter a known factor before
the first ride, or calculate it by comparing Ewoc's displayed distance with
the actual distance from the same ride, in whole metres. Follow
[Calibrate Distance](getting-started.md#calibrate-distance).

The factor is shared across trainers; review it when changing equipment.
Changes affect future rides' live distance, summary and FIT export. They do
not alter speed or completed rides, so changing the factor after a ride will
not change that ride's exported distance.

## FIT File Will Not Save

With **Ask** selected in **Rider profile → FIT export preference**, choose
**Export .fit** on the summary. If no writable default folder is available,
Android's file picker opens. Choose a destination and confirm the save.
If you cancel, the summary remains available: choose **Export .fit** again.

If **Always** automatic saving fails, use **Share .fit** from the current
summary to save or send the ride through another app. **Export .fit** is
disabled with **Always** and **Never**. For future rides, either select
**Ask** for manual export or use **Set default folder** under **Workout mode →
Structured workout** to select a writable folder again and grant access.

See [Save or Share a FIT File](getting-started.md#save-or-share-a-fit-file)
for the complete flow and the optional default folder.

## Workout File Will Not Import

If workout import fails, the most likely causes are:
- unsupported content inside the file
- unsupported file type
- a damaged or empty file

Check these first:
- confirm the file extension is one Ewoc supports in that import path
- try opening a different known-good workout file
- confirm the file is not empty

Important current limitation:
- files that contain `free_ride` segments are intentionally not accepted on the app import path

If you see an import error:
- read the action-oriented message first
- keep the technical detail if you plan to report the problem

## Workout Looks Close but Not Quite Right

Use the editor when:
- the workout idea is good but one block should change
- the duration is close but you want exact tuning
- you want a different title or a clearer structure

Do not treat every near miss as a failure. In many cases, editing the workout is faster than finding another file.

## Session Ends Unexpectedly or Connection Drops

First steps:
- keep the phone or tablet near the trainer
- confirm battery/power state on the trainer
- avoid other Bluetooth-heavy apps during the ride

If the issue looks repeatable:
- include the trainer model, host device model, and what happened right before the failure

## Send Feedback

Open the information **(i)** button on Ewoc's main menu. The About dialog
shows **ewoc@oikumene.works** and these contact options:

- **Write email** opens your email app with the recipient filled in. Write
  and send your message there.
- **Copy address** copies the address so you can use another email app or
  webmail. This also works when Ewoc cannot open an email app.
- **Feedback on GitHub** opens the
  [issue tracker](https://github.com/Ewoc2026/ewoc/issues) as an alternative.
  Creating an issue requires a GitHub account.

The button labels follow the app's language. On a small screen or with large
text, scroll the dialog to reach the remaining links. **Close** stays visible.
Ewoc does not send a message automatically or attach diagnostic data.

Codex wrote the distance, FIT save and feedback guidance and checked it against
the implemented app.

## What To Send to Support

If you contact support, include:
- what you were trying to do
- device model
- trainer model
- whether the issue happened during setup, import, editing, or the live ride
- screenshots if they help

Short support reports are fine if they contain the important facts.

Good example:
- `Android tablet, trainer model, trainer connected but guided workout would not start after importing a .zwo file`

## When To Stop Troubleshooting and Just Ride

Choose a simpler path for the current session if needed:
- use one of the built-in workouts
- use telemetry-only mode
- use a known-good existing workout

It is better to get a usable ride today and debug the perfect setup afterward than to lose the whole session to troubleshooting.
