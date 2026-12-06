# Pulse – Audio Call Mock Application

Pulse is an Android application that simulates paid audio calls using a wallet-based billing system. Users can log in using mock OTP authentication, add wallet credits, and start a call with a listener.

The backend manages authentication, wallet balance, call sessions, and billing. Audio functionality is mocked; no real audio or WebRTC integration is used.

## Tech Stack

### Android Application

- Kotlin
- Jetpack Compose
- Android Studio
- Retrofit / HTTP API integration
- DataStore for session token storage

### Backend

- Node.js
- TypeScript
- Express.js
- JWT Authentication
- In-memory data storage

### Deployment

- Backend hosted on Render
- GitHub repository for source code

## Project Structure

```text
pulse-app/
│
├── android/              # Android application
│
├── backend/              # Node.js + TypeScript backend
│   ├── src/
│   ├── .env.example
│   ├── package.json
│   └── tsconfig.json
│
├── .gitignore
└── README.md
```

## Backend Deployment

The backend is hosted on Render.

**Hosted Backend URL:**

https://pulse-app-c6ax.onrender.com/

**Health Check:**

https://pulse-app-c6ax.onrender.com/health

The Android application is already configured to use the hosted backend URL.

## Prerequisites

Install the following tools before running the application:

- Android Studio
- Android SDK
- JDK compatible with the Android project
- Node.js (version 22 or later recommended)
- npm
- Git

## 1. Clone the Repository

```bash
git clone https://github.com/siddarthacharya/pulse-app.git
```

Navigate to the project:

```bash
cd pulse-app
```

## 2. Run the Android Application

1. Open Android Studio.
2. Select **Open**.
3. Choose the `android` folder from the cloned repository.
4. Wait for Gradle synchronization to complete.
5. Start an Android emulator or connect an Android device.
6. Click **Run** to launch the application.

### Backend URL Configuration

The Android application is already configured to use the deployed Render backend.

Configuration file:

```text
android/app/src/main/java/com/pulse/app/data/remote/ApiConfig.kt
```

Hosted backend configuration:

```kotlin
const val BASE_URL = "https://pulse-app-c6ax.onrender.com/"
```

### Running with a Local Backend

If you want to run the backend locally instead of using Render, change the `BASE_URL` in `ApiConfig.kt`.

For an Android emulator:

```kotlin
const val BASE_URL = "http://10.0.2.2:5000/"
```

For a physical Android device, use your computer's local network IP address:

```kotlin
const val BASE_URL = "http://YOUR_LOCAL_IP:5000/"
```

Make sure your Android device and computer are connected to the same network when using a local backend.

## 3. Run the Backend Locally

Open a terminal and navigate to the backend folder:

```bash
cd backend
```

Install dependencies:

```bash
npm install
```

### Environment Configuration

The repository includes a `.env.example` file.

It contains example environment variable names and placeholder values. It does not contain actual secrets or production credentials.

To configure your local environment, create a `.env` file based on `.env.example`:

```bash
cp .env.example .env
```

On Windows PowerShell, you can use:

```powershell
Copy-Item .env.example .env
```

Update the values in `.env` for your local environment. Use a secure, private JWT secret.

### Start the Backend

Run the development server:

```bash
npm run dev
```

The backend will run locally at:

```text
http://localhost:5000
```

Health check:

```text
http://localhost:5000/health
```

To build the TypeScript project:

```bash
npm run build
```

To start the compiled backend:

```bash
npm start
```

## 4. Test Account

The backend includes a seeded caller account:

| Field                  | Value         |
| ---------------------- | ------------- |
| Phone Number           | +910000000001 |
| Initial Wallet Balance | ₹0            |
| Listener               | Asha          |
| Listener ID            | listener-asha |

OTP authentication is mocked for assessment purposes. No real SMS provider is integrated. During local development, the mock OTP is printed in the backend terminal.

Add wallet credits using the mock top-up functionality before starting a call.

## 5. Application Features

- Mock OTP authentication
- JWT-based authentication
- Wallet balance management
- Mock wallet top-ups
- Listener listing
- Start and end calls
- Live call duration display
- Server-side wallet billing
- Automatic call termination when wallet balance is exhausted
- Duplicate heartbeat protection against repeated billing for the same started minute
- Logout functionality
- Back navigation and active-call exit confirmation

## 6. Billing Logic

The backend is the source of truth for wallet balance and call billing.

- ₹1 is charged for each started minute.
- The first minute is charged when the call connects.
- Additional minutes are charged through heartbeat requests.
- The Android application sends heartbeat requests approximately every 15 seconds.
- Repeated heartbeats within an already billed minute do not cause duplicate charges.
- The call automatically ends when the wallet balance is insufficient for the next charge.

Example:

| Call Duration | Total Charge |
| ------------- | -----------: |
| 30 seconds    |           ₹1 |
| 60 seconds    |           ₹1 |
| 61 seconds    |           ₹2 |
| 120 seconds   |           ₹2 |
| 121 seconds   |           ₹3 |

## 7. API Endpoints

| Method | Endpoint               | Description             |
| ------ | ---------------------- | ----------------------- |
| POST   | `/auth/otp/request`    | Request OTP             |
| POST   | `/auth/otp/verify`     | Verify OTP              |
| GET    | `/wallet`              | Get wallet balance      |
| POST   | `/wallet/topups`       | Add mock wallet credits |
| GET    | `/calls/listeners`     | Get available listeners |
| POST   | `/calls`               | Start a call            |
| POST   | `/calls/:id/heartbeat` | Send call heartbeat     |
| POST   | `/calls/:id/end`       | End a call              |
| GET    | `/health`              | Backend health check    |

Authenticated endpoints require a valid JWT token.

## 8. Running Tests

From the backend directory:

```bash
npm test
```

The tests cover the billing and call behaviour configured in the project.

## 9. Important Notes

- This is a mock audio-call application created for an engineering assessment.
- No actual audio connection or SMS delivery is implemented.
- Wallet top-ups are simulated; no real payments are processed.
- The backend currently uses in-memory storage. Data may reset when the server restarts or redeploys.
- The `.env.example` file is safe to share because it contains placeholders, not actual secrets.
- Do not commit your actual `.env` file, JWT secrets, or other credentials.
- The Android application can use either the deployed Render backend or a locally running backend by changing the base URL.

## 10. Author

**Siddartha Acharya**

GitHub: https://github.com/siddarthacharya

---

**Pulse – Mock Audio Call Application**
