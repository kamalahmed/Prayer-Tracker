# Critical self-review — beta.16 / Phase 24

## Scope
Baseline `23b6e68` (beta.15). Version **0.1.0-beta.16 / 17**.
The Qibla compass on a Galaxy Z Fold disagreed with a reference app on an iPhone by about 36° and 23°, and once showed "aligned" about 70° away from the real direction while warning of magnetic interference.

This is a local self-review (JVM/Robolectric), not a hardware or third-party audit. Room stays **v4**.

## Findings
### Proven in code
- **Alignment ignored warnings.** The alignment check only looked at the angle, so "You're facing the Qibla" could appear together with "Magnetic interference nearby".
- **Sideways tilt at reading angles shifted the heading.** The handover from the top edge to the back of the phone began at about 15° of tilt, and each axis's horizontal projection was stretched to full length. At 30° tilt with 20° sideways roll this moved the heading by about 18°. A phone lying flat, or tilted without sideways roll, was not affected.
- **The accuracy percentage was a fixed guess.** 90% was shown whenever the magnetometer reported high accuracy and no heading-error estimate was available. The interference range was also wide (20–70 µT).
- **An unreliable sample could be ignored.** A sample accuracy of 0 was always discarded.
- **Nothing cross-checked the rotation vector.** If the phone's fused heading drifted from the magnetometer, the app could not tell.

### Checked and correct
- The source is `TYPE_ROTATION_VECTOR`, then `TYPE_GEOMAGNETIC_ROTATION_VECTOR`, then accelerometer + magnetometer. The screenshots show no fallback label, so the rotation vector was in use. `TYPE_GAME_ROTATION_VECTOR` is never used.
- The smoothing filter converges within a fraction of a second and cannot hold an old value.
- Alignment hysteresis is only 3° in and 6° out.
- Declination is added with the correct sign. In Sharjah it is about +2° east.
- Display rotation is read from the view's own display on every sample, and the 0/90/180/270° mapping matches Android's `remapCoordinateSystem`.
- The Qibla bearing (258°) matches the reference app.

### Suspected, not proven
- Magnetic disturbance or poor calibration on the Fold: a case, metal nearby, or the phone's own magnets when folded or unfolded. The varying offset and the interference warning fit this.
- The phone's own sensor fusion lagging or drifting.
- How the Fold maps sensor axes to its inner and cover screens cannot be confirmed without the device.
- The comparison used two different phones, so the iPhone's own error is also unknown.

## Changes
- Interference is now outside 25–65 µT. Unreliable or low magnetometer accuracy, a large heading error, or sustained drift means calibration is needed.
- In those states the dial shows "Compass not reliable", alignment and its vibration are blocked, and a **Fix compass** button opens the calibration guide. The guide now mentions recalibrating after folding or unfolding.
- The accuracy percentage is capped when the field is unknown or near the limits, or when the two headings disagree.
- The heading uses the top edge alone up to 30° of tilt, hands over to the back axis by about 72°, and no longer stretches short projections.
- The rotation vector is cross-checked against the direct accelerometer + magnetometer heading. A difference over 20° held for 3 seconds while still is treated as needing calibration. The app does not replace the fused heading with the raw one, because the raw magnetometer is noisier and can be disturbed too.
- A reading that stops updating for 3 seconds cannot claim alignment.
- Long-pressing the help button opens a diagnostics panel: sensor name and type, magnetic azimuth, rotation-vector azimuth, their difference, shown heading, declination, field strength, accuracy levels, heading error, pitch, roll, display rotation, screen size and fold posture from the hinge sensor. It can be copied.
- All new text is in English and Bangla.

## Verification
Fresh clean serial gate (build cache disabled):
```
./gradlew --no-daemon --no-build-cache --no-parallel --max-workers=1 clean testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew --no-daemon assembleRelease   # after commit (embeds the git revision)
```
- **383 unit/Robolectric tests: 0 failures, 0 errors, 0 skipped.** 17 are new in `phase24/` (`QiblaAccuracyTest` 11, `QiblaAccuracyUiTest` 6).
- `lintDebug`: **0 errors**, 137 warnings, 3 hints.

## Known limits
- This does not correct a magnetometer that is itself off while reporting good accuracy and a normal field.
- Not run on a real phone. The drift threshold and the new tilt handover need a device check.
- Fold posture is only shown when the phone exposes a hinge-angle sensor.
- Between 30° and 72° of tilt the heading still blends the two axes.

No push or publication is part of this phase.
