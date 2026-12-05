export interface User {
  id: string;
  phone: string;
  walletBalance: number;
}

export interface OtpRecord {
  phone: string;
  code: string;
  expiresAt: number;
  attempts: number;
}

export type CallStatus = "active" | "ended";

export interface CallRecord {
  id: string;
  callerId: string;
  listenerId: string;
  listenerName: string;
  status: CallStatus;
  startedAt: number;
  endedAt?: number;
  billedMinutes: number;
  endReason?: "user" | "insufficient_balance" | "server";
}
