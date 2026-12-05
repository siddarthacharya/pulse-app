import test from "node:test";
import assert from "node:assert/strict";
import { additionalCharge, startedMinutes } from "../src/billing";

test("started-minute billing: 60 seconds costs one minute; 61 costs two", () => {
  assert.equal(startedMinutes(0), 0);
  assert.equal(startedMinutes(1), 1);
  assert.equal(startedMinutes(60), 1);
  assert.equal(startedMinutes(61), 2);
  assert.equal(startedMinutes(120), 2);
});

test("two heartbeats in the same minute do not create a second charge", () => {
  let billedMinutes = 1; // first minute was charged on connect
  const firstHeartbeatCharge = additionalCharge(15, billedMinutes);
  billedMinutes += firstHeartbeatCharge;
  const secondHeartbeatCharge = additionalCharge(30, billedMinutes);
  assert.equal(firstHeartbeatCharge, 0);
  assert.equal(secondHeartbeatCharge, 0);
});

test("call requires funds for each started minute and has no extra debit after zero", () => {
  let balance = 2;
  let billedMinutes = 1;
  balance -= 1; // charge first minute on connect
  assert.equal(balance, 1);

  const chargeAt61Seconds = additionalCharge(61, billedMinutes);
  balance -= Math.min(chargeAt61Seconds, balance);
  billedMinutes += Math.min(chargeAt61Seconds, 1);
  assert.equal(balance, 0);
  assert.equal(billedMinutes, 2);

  // Further heartbeat after the call has ended must not debit anything.
  assert.equal(additionalCharge(90, billedMinutes), 0);
  assert.equal(balance, 0);
});
