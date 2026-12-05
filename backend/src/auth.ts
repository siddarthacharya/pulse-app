import crypto from "node:crypto";
import jwt from "jsonwebtoken";
import { otpRecords, users, SEEDED_PHONE } from "./store";
import { User } from "./types";

const JWT_SECRET = process.env.JWT_SECRET || "local-development-secret-change-me";
const OTP_EXPIRY_MINUTES = Number(process.env.OTP_EXPIRY_MINUTES || 5);

export function normalizePhone(phone: string): string {
  return phone.replace(/[\s()-]/g, "");
}

export function generateOtp(): string {
  return String(crypto.randomInt(100000, 1000000));
}

export function requestOtp(phoneInput: string) {
  const phone = normalizePhone(phoneInput);
  if (!/^\+[1-9]\d{7,14}$/.test(phone)) {
    throw new Error("Phone must be in international format, for example +910000000001");
  }

  // The assessment provides one seeded caller. Other valid numbers can also log in
  // during local development and receive an in-memory wallet.
  let user = [...users.values()].find((item) => item.phone === phone);
  if (!user) {
    user = {
      id: `user-${crypto.randomUUID()}`,
      phone,
      walletBalance: 0
    };
    users.set(user.id, user);
  }

  const code = generateOtp();
  const expiresAt = Date.now() + OTP_EXPIRY_MINUTES * 60 * 1000;
  otpRecords.set(phone, { phone, code, expiresAt, attempts: 0 });

  // Mock SMS only: never sends an actual SMS.
  console.log(`[MOCK SMS] OTP for ${phone}: ${code}`);

  return {
    message: "Mock OTP generated. Check the backend terminal.",
    expiresInSeconds: OTP_EXPIRY_MINUTES * 60,
    ...(process.env.NODE_ENV !== "production" ? { dev_otp: code } : {})
  };
}

export function verifyOtp(phoneInput: string, codeInput: string) {
  const phone = normalizePhone(phoneInput);
  const record = otpRecords.get(phone);

  if (!record) throw new Error("OTP not requested");
  if (Date.now() > record.expiresAt) {
    otpRecords.delete(phone);
    throw new Error("OTP expired. Request a new OTP.");
  }
  if (record.attempts >= 5) {
    otpRecords.delete(phone);
    throw new Error("Too many incorrect attempts. Request a new OTP.");
  }

  record.attempts += 1;
  if (record.code !== String(codeInput).trim()) {
    throw new Error("Invalid OTP");
  }

  otpRecords.delete(phone); // OTP is single-use.
  const user = [...users.values()].find((item) => item.phone === phone);
  if (!user) throw new Error("User not found");

  const token = jwt.sign({ userId: user.id }, JWT_SECRET, { expiresIn: "7d" });
  return { token, user: publicUser(user) };
}

export function getUserFromToken(token: string): User {
  const payload = jwt.verify(token, JWT_SECRET) as { userId: string };
  const user = users.get(payload.userId);
  if (!user) throw new Error("User not found");
  return user;
}

export function publicUser(user: User) {
  return { id: user.id, phone: user.phone, walletBalance: user.walletBalance };
}
