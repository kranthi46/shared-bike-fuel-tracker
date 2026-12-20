import assert from "node:assert/strict";
import {parseUpi} from "./src/upi.mjs";
assert.deepEqual(parseUpi("₹1,200.50\n20/12/2026\nUPI Ref: 123456789012"), {amount:"1200.50",date:"2026-12-20"});
assert.ok(parseUpi("Pending\n₹500").warning);
assert.equal(parseUpi("₹100\n₹200").amount,"");
assert.equal(parseUpi("31 Feb 2026").date,"");
assert.equal(parseUpi("₹220\nCashback ₹20").amount,"220.00");
assert.equal(parseUpi("Rs. 220\n20 Dec 2026").amount,"220.00");
assert.equal(parseUpi("$220.00").uncertain,true);
