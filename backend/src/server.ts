import "dotenv/config";
import crypto from "node:crypto";
import express, { Request, Response } from "express";
import cors from "cors";
import { requestOtp, verifyOtp, publicUser } from "./auth";
import { authenticate } from "./middleware";
import { additionalCharge } from "./billing";
import { calls, LISTENER, users } from "./store";
import { CallRecord } from "./types";

const app = express();

app.use(cors());
app.use(express.json());

function fail(res: Response, error: unknown, status = 400) {
  return res.status(status).json({
    error: error instanceof Error ? error.message : "Unexpected error",
  });
}

function getOwnedCall(callId: string, userId: string): CallRecord | undefined {
  const call = calls.get(callId);
  return call?.callerId === userId ? call : undefined;
}

function callResponse(
  call: CallRecord,
  walletBalance: number,
  now = Date.now(),
) {
  const effectiveEnd = call.endedAt ?? now;

  return {
    id: call.id,
    listener: {
      id: call.listenerId,
      name: call.listenerName,
    },
    status: call.status,
    elapsedSeconds: Math.max(
      0,
      Math.floor((effectiveEnd - call.startedAt) / 1000),
    ),
    billedMinutes: call.billedMinutes,
    walletBalance,
    endReason: call.endReason ?? null,
  };
}

// Health check
app.get("/health", (_req, res) => {
  return res.json({
    status: "ok",
    service: "pulse-backend",
  });
});

// Request OTP
app.post("/auth/otp/request", (req, res) => {
  try {
    const { phone } = req.body ?? {};

    if (typeof phone !== "string") {
      return res.status(400).json({
        error: "phone is required",
      });
    }

    return res.json(requestOtp(phone));
  } catch (error) {
    return fail(res, error);
  }
});

// Verify OTP
app.post("/auth/otp/verify", (req, res) => {
  try {
    const { phone, code } = req.body ?? {};

    if (typeof phone !== "string" || typeof code !== "string") {
      return res.status(400).json({
        error: "phone and code are required as strings",
      });
    }

    return res.json(verifyOtp(phone, code));
  } catch (error) {
    return fail(res, error);
  }
});

// Get wallet balance
app.get("/wallet", authenticate, (req, res) => {
  return res.json({
    walletBalance: req.user!.walletBalance,
    currency: "INR",
  });
});

// Mock wallet top-up
app.post("/wallet/topups", authenticate, (req, res) => {
  const amount = Number(req.body?.amount);

  if (!Number.isInteger(amount) || amount <= 0 || amount > 10000) {
    return res.status(400).json({
      error: "amount must be a positive whole number up to 10000",
    });
  }

  req.user!.walletBalance += amount;

  return res.json({
    message: "Mock top-up successful",
    walletBalance: req.user!.walletBalance,
    currency: "INR",
  });
});

// Get available listeners
app.get("/calls/listeners", authenticate, (_req, res) => {
  return res.json({
    listeners: [LISTENER],
  });
});

// Start call
app.post("/calls", authenticate, (req, res) => {
  const listenerId = req.body?.listener_id;

  if (listenerId !== LISTENER.id) {
    return res.status(400).json({
      error: "Unknown listener. Use listener-asha.",
    });
  }

  const user = req.user!;

  const activeCall = [...calls.values()].find(
    (call) => call.callerId === user.id && call.status === "active",
  );

  if (activeCall) {
    return res.status(409).json({
      error: "You already have an active call",
      call: callResponse(activeCall, user.walletBalance),
    });
  }

  if (user.walletBalance < 1) {
    return res.status(402).json({
      error: "Insufficient wallet balance. Top up at least ₹1.",
    });
  }

  // Billing policy: debit the first started minute when the call connects.
  user.walletBalance -= 1;

  const call: CallRecord = {
    id: crypto.randomUUID(),
    callerId: user.id,
    listenerId: LISTENER.id,
    listenerName: LISTENER.name,
    status: "active",
    startedAt: Date.now(),
    billedMinutes: 1,
  };

  // If the first-minute debit exhausts the wallet, end immediately.
  if (user.walletBalance === 0) {
    call.status = "ended";
    call.endedAt = call.startedAt;
    call.endReason = "insufficient_balance";
  }

  calls.set(call.id, call);

  return res.status(201).json({
    call: callResponse(call, user.walletBalance),
  });
});

// Heartbeat
app.post("/calls/:id/heartbeat", authenticate, (req, res) => {
  // Fix: normalize Express route parameter to a string.
  const callId = Array.isArray(req.params.id)
    ? req.params.id[0]
    : req.params.id;

  const call = getOwnedCall(callId, req.user!.id);

  if (!call) {
    return res.status(404).json({
      error: "Call not found",
    });
  }

  if (call.status !== "active") {
    return res.json({
      call: callResponse(call, req.user!.walletBalance),
    });
  }

  const elapsedSeconds = Math.floor((Date.now() - call.startedAt) / 1000);

  const chargeDue = additionalCharge(elapsedSeconds, call.billedMinutes);

  if (chargeDue > 0) {
    const affordableMinutes = Math.min(chargeDue, req.user!.walletBalance);

    req.user!.walletBalance -= affordableMinutes;
    call.billedMinutes += affordableMinutes;

    if (affordableMinutes < chargeDue || req.user!.walletBalance === 0) {
      call.status = "ended";
      call.endedAt = Date.now();
      call.endReason = "insufficient_balance";
    }
  }

  return res.json({
    call: callResponse(call, req.user!.walletBalance),
  });
});

// End call
app.post("/calls/:id/end", authenticate, (req, res) => {
  // Fix: normalize Express route parameter to a string.
  const callId = Array.isArray(req.params.id)
    ? req.params.id[0]
    : req.params.id;

  const call = getOwnedCall(callId, req.user!.id);

  if (!call) {
    return res.status(404).json({
      error: "Call not found",
    });
  }

  if (call.status === "active") {
    call.status = "ended";
    call.endedAt = Date.now();
    call.endReason = "user";
  }

  return res.json({
    call: callResponse(call, req.user!.walletBalance),
  });
});

// Unknown routes
app.use((_req, res) => {
  return res.status(404).json({
    error: "Route not found",
  });
});

// Server
const port = Number(process.env.PORT || 5000);

if (require.main === module) {
  app.listen(port, "0.0.0.0", () => {
    console.log(`Pulse backend running at http://localhost:${port}`);
    console.log("Seeded caller: +910000000001 | initial wallet: ₹0");
    console.log("Listener: Asha (listener-asha)");
    console.log("OTP delivery is MOCK ONLY. OTP is printed in this terminal.");
  });
}

export { app };
