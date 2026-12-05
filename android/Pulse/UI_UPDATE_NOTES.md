# Pulse Android UI update

This update refreshes the Android app with a restrained navy, white and light-grey design.

## Included
- Updated login and OTP verification screens.
- Friendly validation and API error messages instead of raw HTTP errors.
- High-importance Android heads-up notification for the development-only mock OTP.
- Runtime notification permission request on Android 13+.
- Updated wallet, listener and in-call screens.
- Error handling for wallet and call API operations.
- A recovery action to return to listener selection if call setup fails.

## OTP notification behavior
The notification is generated only when the backend response includes `dev_otp`.
It is a local Android notification; it does not send SMS or WhatsApp messages.
The Android notification permission must be allowed. Heads-up display can also depend on
the phone's notification settings, Do Not Disturb, and the notification channel settings.

## Backend and local network
The existing REST API, JWT session storage, call billing and heartbeat behavior are retained.
`ApiConfig.kt` still uses the laptop IP that was in the uploaded project:
`http://10.231.44.191:5000/`
Change this if the laptop's Wi-Fi IP changes. Phone and laptop must be on the same network.

## Build
Open the `Pulse` folder in Android Studio and allow Gradle sync. Then use Build > Make Project.
This environment could not run Gradle compilation because it could not reach services.gradle.org
to download the Gradle wrapper distribution. Please build once in Android Studio and share any
Build Output errors if they appear.
