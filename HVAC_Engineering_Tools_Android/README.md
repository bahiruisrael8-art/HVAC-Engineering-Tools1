# HVAC Engineering Tools — Android + Flask project

This project packages your three original Flask HVAC calculators as an Android app with **offline calculations** and an optional **online Flask website**.

## What is included

- `app/`: Android Studio application (Java + WebView).
- `app/src/main/assets/index.html`: self-contained offline app; no network needed for calculations.
- `flask_server/`: deployable copy of your original Python Flask site, with Gunicorn and Render deployment configuration.
- `.github/workflows/android-apk.yml`: optional GitHub Actions workflow to build a debug APK.

## The three calculators

1. Airflow: `airflow(L/s) = cooling_load(kW) × 1000 / (1.2 × ΔT)`; CFM uses 2.11888 and m³/h uses 3.6.
2. Duct sizing: `area(ft²) = airflow(CFM) / velocity(FPM)`; converts to m² and computes the equivalent square side.
3. Duct BOQ: `area each(m²) = 2 × (width(mm) + height(mm)) × length(m) / 1,000,000`; quantity and 10% allowance are applied as in your Flask source.

The offline JavaScript preserves these calculation formulas and positive-number validation. It is a local implementation of the calculators; it does not run Python inside Android.

## Build the APK using Android Studio

1. Install **Android Studio** on a Windows, Mac or Linux computer.
2. Extract this ZIP file.
3. In Android Studio choose **Open**, then select the extracted `HVAC_Engineering_Tools_Android` folder (the folder containing `settings.gradle`).
4. Allow Gradle sync. Install Android SDK Platform 35 and a compatible Android SDK Build-Tools version if Android Studio asks.
5. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
6. When the build completes, choose **locate**. The debug APK is at:
   `app/build/outputs/apk/debug/app-debug.apk`
7. Copy the APK to your Android phone and install it. You may need to allow installation from that file manager/browser. Only install APKs you built or trust.

This workspace contains Android source code, not a prebuilt APK. An Android SDK/Gradle build environment is required to compile the APK; this environment did not have the Android SDK installed.

## Build APK through GitHub (optional)

1. Create a GitHub repository and upload the contents of this project folder.
2. Open the repository's **Actions** tab and run **Build Android APK** (or push to `main`).
3. Download the `HVAC-Engineering-Tools-debug-apk` artifact from the completed workflow run. It contains `app-debug.apk`.

## Deploy the online Flask website

1. Create a GitHub repository and upload the contents of the `flask_server` folder (not the Android project root) to it.
2. In Render, create a **New → Web Service** and connect that repository.
3. Use these settings:
   - Runtime: Python
   - Build command: `pip install -r requirements.txt`
   - Start command: `gunicorn app:app`
4. Deploy. Render will provide an HTTPS address such as `https://your-service.onrender.com`.
5. Open HVAC Engineering Tools on your phone, tap **Online Flask site**, paste that HTTPS address and tap **Connect**.

The Android app remembers the website address on that phone. If you have not deployed Flask yet, the offline calculators still work. Free hosting services may sleep when unused and take time to wake up.

## Technical notes

- App name: **HVAC Engineering Tools**
- Android application ID: `com.hvacengineeringtools`
- Minimum Android version: Android 6.0 (API 23)
- Online mode requires internet and a deployed HTTPS Flask site.
- Offline mode runs all three calculators locally on the phone.
- The online Flask server is not bundled or run inside the APK.
- Engineering results are preliminary estimates, not construction approval. Follow project specifications and applicable codes; check pressure losses, fittings, noise, ventilation, latent loads and other design conditions as appropriate.
