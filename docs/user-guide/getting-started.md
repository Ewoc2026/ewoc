# Getting Started

Ewoc helps you ride an FTMS-compatible smart trainer with a clear path from setup to session summary. This guide is for the first time you want to connect a trainer, choose a workout mode, and start riding.

## What You Need

- An Android phone or tablet with Bluetooth enabled.
- An FTMS-compatible smart trainer or exercise bike.
- Optional: a BLE heart-rate monitor.

Before you start:
- Wake the trainer and keep it nearby.
- Make sure no other app is trying to control the trainer at the same time.
- If you use a heart-rate strap, wake it before scanning.

## Follow the Setup Flow

Ewoc uses a step-by-step setup flow before each session. The exact UI may evolve, but the core path stays the same:

1. Set up the rider profile.
2. Connect the trainer and any optional sensors.
3. Choose the workout mode.
4. Review the summary and start the session.

## Set Up the Rider Profile

The most important profile value is FTP. Ewoc uses FTP to scale workout targets and chart previews.

If you already know your FTP:
- Enter your current value in watts.

If you do not know your FTP yet:
- Start with a reasonable estimate.
- Update it later after more riding or after completing the baseline FTP ramp test.

Optional profile details such as age and sex help when heart-rate-based behavior or guidance needs them. They are less important than getting FTP roughly right.

## Connect Your Trainer

In the device step, search for the trainer and choose it from the list.

If the trainer does not appear:
- Check that Bluetooth is enabled.
- Make sure the trainer is powered on and awake.
- Move the phone or tablet closer.
- Close other apps that might already be connected to the trainer.

If you want extra confidence before your first real ride:
- Run the compatibility check when that option is available.

## Calibrate Distance

The **Distance** section is in **Device setup**, below device selection.
Its correction factor starts at **1.000**. If you have not already calibrated
distance, Ewoc offers a distance check once after the first completed ride
with usable, positive trainer distance.

### Upgrading from 1.0.5 or Earlier

Version 1.0.6 removes the previous fixed division by ten and reads distance
in standard trainer units. The displayed distance may therefore change after
updating. If the trainer reports ten times the expected distance, use a
correction factor of **0.100**. Keep **1.000** when the distance is already
correct. You can enter a known factor before riding: open **Device setup →
Distance → Check distance → Enter correction factor**.

### Compare Distances or Enter a Known Factor

Use the distance shown by Ewoc and the actual distance from the **same ride**,
both in **whole metres**. The automatic offer fills in Ewoc's value. Enter the
distance from your chosen reference source, review the calculated correction
factor and save it. For example, `12000` m in Ewoc and `10000` m from the
reference produce **0.833**. If you already know the factor,
choose **Enter correction factor**, enter the value, review the preview and save.
This also works before the first ride, without any comparison distances.

If the distance already looks right, or neither a reference nor a known factor
is available, choose **Skip**. **Check distance** remains available in **Device
setup**. When reopening the app later, you may need to enter both comparison
distances yourself. **Cancel** in the direct editor leaves the current factor
and calibration status unchanged.

After calibration, **Change correction factor** edits it directly. Both a comma
and a point are accepted as decimal separators for the factor; comparison
distances accept positive whole numbers. Factors range from **0.001 to 100**
and are saved to three decimal places. The direct editor shows how an
illustrative 10,000 m would change with the factor being saved: for example,
0.100 gives 1,000 m. This example updates as you type and disappears for invalid
input; it is not the distance of your current ride.

Changes apply to future rides' live distance, summary and FIT export.
They do not change speed or previously completed rides. The factor is shared
across trainers, so review it when changing equipment.

## Choose a Workout Mode

Ewoc supports more than one way to ride. Pick the mode that matches what you are trying to do today.

### Built-In Workout

Use this if:
- You want the simplest possible first guided ride.
- You want to feel how app-controlled trainer riding works before exploring other features.

### FTP Ramp Test

Use this if:
- You want a first estimate of your current FTP.
- You want to refresh an older FTP value with a structured baseline test.

### Import Workout File

Use this if:
- You already have a workout file you want to ride.
- You want to open an existing `.zwo`, `.xml`, or `.ewo` file through Ewoc.

### Telemetry-Only Ride

Use this if:
- You want to ride without a structured workout.
- You only need live telemetry and a session record.

## Review the Summary

Before you start, check:
- trainer connection status
- selected workout mode
- estimated workout duration
- rider profile basics, especially FTP

If something looks wrong, go back one step and fix it before starting.

## Start Your First Ride

When everything looks ready:
- press the start action
- begin pedaling when prompted
- follow the on-screen targets and messages during the session

At the end of the ride, Ewoc takes you to a summary view with key session metrics such as duration, power, cadence, and other session totals.

## Save or Share a FIT File

On the ride summary, **Export .fit** saves a copy of the ride, while
**Share .fit** opens Android's sharing options so you can choose a receiving
app. Complete the save or share while the summary is open.

For manual saving, select **Ask** under **Rider profile → FIT export
preference**. If you have not chosen a preference yet, **Export .fit** first
offers **Always**, **Ask** and **Never**; choose **Ask** to continue with the
manual export.

- If a writable default folder is available, **Export .fit** saves there.
- Otherwise, Android's file picker opens. Choose a destination and confirm
  the save. Cancelling returns to the summary, where you can choose
  **Export .fit** again.
- **Share .fit** does not need a default folder. Choose a receiving app and
  complete its save or send action. Ewoc does not send the file automatically.

A default folder is optional. Open **Workout mode** and select **Structured
workout** if needed, then choose **Set default folder** in the **Workout file**
section. Grant access to the folder you choose. The same folder is used for
workout files and FIT exports.

**Always** tries to save automatically after each ride and needs a writable
default folder. It does not open a file picker if saving fails. **Never**
disables automatic saving and the manual **Export .fit** button. That button
is also disabled with **Always**, but **Share .fit** remains available with
either preference. See [FIT save recovery](troubleshooting.md#fit-file-will-not-save)
if an automatic save fails.

## Good First-Ride Choices

If you are not sure what to do first, start here:

- easiest first guided session: one of the built-in workouts
- best first FTP estimate path: `FTP Ramp Test`
- lowest-friction fallback: `Telemetry-only ride`

## If Something Does Not Work

Use these first checks:

- Trainer not found: re-check Bluetooth, wake the trainer, and close other trainer-control apps.
- Start is blocked: return to the summary and look for the step that is still incomplete.
- File import failed: confirm the file format and see the import error guidance in the app.

For deeper help, see:
- [Troubleshooting](troubleshooting.md)

Codex wrote the distance-calibration and FIT save/share guidance and checked
it against the implementation. The operator selected the calibration wording
and performed the trainer rides used in its validation.
