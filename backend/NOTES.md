# NOTES.md – Pulse

## 1. Project Overview

Pulse is a mock audio-call application where users can connect with a listener and pay using wallet credits. The Android application communicates with a Node.js backend, which manages authentication, wallet balance, call sessions, and billing.

## 2. Key Design Decisions

### 2.1 Technology Stack

- **Android:** Kotlin and Jetpack Compose.
- **Backend:** Node.js, TypeScript, and Express.js.
- **Authentication:** JWT-based authentication with mock OTP verification.
- **Storage:** In-memory storage for users, OTPs, and call records.

### 2.2 Authentication

- Users log in using their phone number and OTP.
- OTP verification is mocked; no real SMS provider is integrated.
- OTPs have a limited validity period.
- The backend issues a JWT after successful verification.

### 2.3 Wallet Management

- The backend is the source of truth for wallet balance.
- Users can add mock wallet credits through the top-up feature.
- Wallet balance is validated before starting a call.
- The Android application displays the balance received from the backend.

### 2.4 Call and Billing Logic

- Users can initiate a call with the seeded listener, Asha.
- Audio calling is mocked; no real audio or WebRTC integration is used.
- The first minute is charged when the call starts.
- Billing is ₹1 per started minute.
- The Android application sends heartbeat requests approximately every 15 seconds.
- The backend tracks `billedMinutes` to prevent duplicate charges for multiple heartbeats within the same billing minute.
- The backend automatically ends the call when the wallet balance is exhausted.
- Users can manually end an active call.

### 2.5 Call State Management

- The backend maintains the actual call status and billing information.
- The Android application manages the call screen, elapsed-time display, and heartbeat lifecycle.
- Previous call state and timers are reset when starting a new call.
- Back navigation and logout are handled to avoid leaving an active call unintentionally.

### 2.6 Mocked Services

The following features are simulated for this assessment:

- OTP delivery instead of real SMS integration.
- Wallet top-up instead of real payment gateway integration.
- Audio calling instead of actual audio communication.

### 2.7 Storage Limitation

The backend currently uses in-memory storage. Data such as wallet balances, OTPs, and call records can be lost when the backend process restarts. A persistent database would be appropriate for a production application.

## 3. AI Mistake I Fixed Manually – Unable to Start a New Call After Ending a Call

**Problem:** After ending a call, I was unable to start another call. The previous call ID remained in the Android app's call state, preventing the `startCall()` function from executing.

**Changes I Made:**

1. Updated the condition in `startCall()`.

   **Before:**

   ```kotlin
   if (_state.value.callId != null) return
   ```

   **After:**

   ```kotlin
   if (_state.value.loading || _state.value.status == "active") return
   ```

2. Changed the logic to check whether a call is currently loading or active instead of checking whether a call ID exists.
3. Reset the previous call state so a new call can be initiated after ending the previous one.
4. Ensured the new call can receive its own call ID and start its timer and heartbeat process.

**Result:** Users can now end a call and start another call without restarting the application.

## 4. Testing Considerations

The following important scenarios should be tested:

- Multiple heartbeat requests within the same minute must not result in duplicate billing.
- A 61-second call should be billed for two minutes.
- A call should automatically end when the wallet balance reaches zero.
- No additional amount should be deducted after a call has ended.
- Users should be able to start another call after ending the previous call.
- Users should not be able to start multiple calls simultaneously.

## 5. Future Improvements

- Replace in-memory storage with a persistent database such as PostgreSQL.
- Integrate a real SMS OTP provider.
- Integrate a payment gateway for wallet top-ups.
- Integrate WebRTC or an audio communication provider for real-time audio calls.
- Add production-level logging, monitoring, and rate limiting.
