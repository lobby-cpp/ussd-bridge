# USSD Bridge

Minimal native Kotlin starter for Android TelephonyManager.sendUssdRequest().

- Minimum Android: 8.0 (API 26)
- Target SDK: 28
- Build: Gradle 8.9 and JDK 17
- Android Studio is not required.

## Build
Push to main. GitHub Actions builds app/build/outputs/apk/debug/app-debug.apk.
Download the ussd-bridge-debug-apk artifact from the workflow run.

## Test
1. Insert and enable the MTN SIM.
2. Open USSD Bridge.
3. Enter *170# or another code.
4. Tap Send USSD and grant Phone permission.
5. Read the response.

## Limitations
- Uses the Android default telephony subscription; no SIM selector yet.
- USSD behavior depends on handset, SIM, radio and carrier.
- This API does not provide general interactive menu automation.
- A USSD response is not proof of completed payment.
- No PINs or payment credentials are collected.
