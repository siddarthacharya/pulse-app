import { CallRecord, OtpRecord, User } from "./types";

export const users = new Map<string, User>();
export const otpRecords = new Map<string, OtpRecord>();
export const calls = new Map<string, CallRecord>();

export const LISTENER = {
  id: "listener-asha",
  name: "Asha"
};

// Required seeded assessment caller. Wallet starts at ₹0.
export const SEEDED_PHONE = "+910000000001";
export const seededUser: User = {
  id: "user-seeded-caller",
  phone: SEEDED_PHONE,
  walletBalance: 0
};

users.set(seededUser.id, seededUser);

export function resetStoreForTests(): void {
  users.clear();
  otpRecords.clear();
  calls.clear();
  const freshUser = { ...seededUser, walletBalance: 0 };
  users.set(freshUser.id, freshUser);
}
