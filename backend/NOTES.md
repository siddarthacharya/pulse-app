# Pulse implementation notes

## Decisions
1. **Backend stack:** Express + TypeScript on Node.js 24.
2. **Storage:** In-memory Maps instead of SQLite. The assessment permits an in-memory store; this avoids native module compilation on Windows. State resets on restart.
3. **OTP:** Mock-only. The server generates a six-digit OTP, prints it to the terminal, and exposes `dev_otp` only outside production. OTP expires after five minutes, is single-use, and has a five-attempt limit.
4. **Billing:** Charge ₹1 on call connection for the first started minute. Later heartbeats charge only the difference between elapsed started minutes and already billed minutes.
5. **Media:** No real audio transport is implemented; call state is simulated through API calls.

## Billing examples
- 15 seconds: ₹1 total.
- 60 seconds: ₹1 total.
- 61 seconds: ₹2 total.
- Repeated heartbeat at 15 and 30 seconds: no second charge.
- Wallet cannot become negative. A call ends when the wallet is exhausted.

## Known trade-off
In-memory state is not durable and is intended for the assessment/demo only. Restarting the backend resets wallets, OTPs, and calls.

## AI-assisted work
Review the implementation and tests yourself before submission. Record one concrete AI-generated mistake you identify and the manual correction you make here, including the file and reason.
