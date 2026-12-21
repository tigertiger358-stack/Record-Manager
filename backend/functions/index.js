const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue, Timestamp } = require("firebase-admin/firestore");
const { getAuth } = require("firebase-admin/auth");
const crypto = require("node:crypto");

initializeApp();
const db = getFirestore();
const auth = getAuth();

function requireAdmin(request) {
  if (!request.auth || request.auth.token.admin !== true) {
    throw new HttpsError("permission-denied", "Admin access required.");
  }
}
function digest(value) {
  return crypto.createHash("sha256").update(value).digest("hex");
}
function randomCode() {
  return crypto.randomBytes(7).toString("hex").toUpperCase();
}
function cleanName(value) {
  if (typeof value !== "string") return "";
  return value.trim().replace(/\\s+/g, " ").slice(0, 60);
}

// Admin creates a one-use invite. The raw token is returned only once.
exports.createInvite = onCall({ enforceAppCheck: true }, async (request) => {
  requireAdmin(request);
  const token = crypto.randomBytes(32).toString("base64url");
  const tokenHash = digest(token);
  const hours = Math.min(Math.max(Number(request.data?.validHours) || 72, 1), 168);
  await db.collection("invites").doc(tokenHash).create({
    createdBy: request.auth.uid,
    createdAt: FieldValue.serverTimestamp(),
    expiresAt: Timestamp.fromMillis(Date.now() + hours * 3600000),
    usedAt: null,
    revoked: false
  });
  return { token, expiresInHours: hours };
});

// Anyone holding a valid link may request membership; approval is still mandatory.
exports.submitInviteRequest = onCall({ enforceAppCheck: true }, async (request) => {
  const token = String(request.data?.token || "");
  const name = cleanName(request.data?.name);
  if (token.length < 30 || !name) throw new HttpsError("invalid-argument", "Valid invite and name required.");
  const inviteRef = db.collection("invites").doc(digest(token));
  const inviteSnap = await inviteRef.get();
  if (!inviteSnap.exists) throw new HttpsError("not-found", "Invite is invalid.");
  const invite = inviteSnap.data();
  if (invite.revoked || invite.usedAt || !invite.expiresAt || invite.expiresAt.toMillis() < Date.now()) {
    throw new HttpsError("failed-precondition", "Invite is expired or already used.");
  }
  const requestRef = db.collection("inviteRequests").doc();
  await db.runTransaction(async (tx) => {
    const fresh = await tx.get(inviteRef);
    const data = fresh.data();
    if (!fresh.exists || data.revoked || data.usedAt || data.expiresAt.toMillis() < Date.now()) {
      throw new HttpsError("failed-precondition", "Invite is no longer available.");
    }
    tx.update(inviteRef, { usedAt: FieldValue.serverTimestamp() });
    tx.create(requestRef, {
      name,
      status: "pending",
      createdAt: FieldValue.serverTimestamp(),
      inviteId: inviteRef.id
    });
  });
  return { requestId: requestRef.id, status: "pending" };
});

// Admin approves a pending request; generated member code is shown only in this response.
exports.approveInviteRequest = onCall({ enforceAppCheck: true }, async (request) => {
  requireAdmin(request);
  const requestId = String(request.data?.requestId || "");
  if (!requestId) throw new HttpsError("invalid-argument", "Request ID required.");
  const reqRef = db.collection("inviteRequests").doc(requestId);
  const reqSnap = await reqRef.get();
  if (!reqSnap.exists || reqSnap.data().status !== "pending") {
    throw new HttpsError("not-found", "Pending request not found.");
  }
  const req = reqSnap.data();
  const member = await auth.createUser({ displayName: req.name, disabled: false });
  await auth.setCustomUserClaims(member.uid, { member: true });
  const memberCode = randomCode();
  const codeHash = digest(memberCode);
  const batch = db.batch();
  batch.create(db.collection("members").doc(member.uid), {
    name: req.name,
    active: true,
    createdAt: FieldValue.serverTimestamp()
  });
  batch.create(db.collection("memberCodes").doc(codeHash), {
    uid: member.uid,
    active: true,
    createdAt: FieldValue.serverTimestamp()
  });
  batch.update(reqRef, {
    status: "approved",
    approvedAt: FieldValue.serverTimestamp(),
    approvedBy: request.auth.uid,
    memberUid: member.uid
  });
  await batch.commit();
  return { name: req.name, memberCode };
});

// Exchange a member code for a Firebase custom token. Protect this endpoint with App Check
// and configure platform-level abuse monitoring/rate limits before production launch.
exports.loginWithMemberCode = onCall({ enforceAppCheck: true }, async (request) => {
  const code = String(request.data?.memberCode || "").trim().toUpperCase();
  if (!/^[A-F0-9]{14}$/.test(code)) throw new HttpsError("invalid-argument", "Member code is invalid.");
  const codeSnap = await db.collection("memberCodes").doc(digest(code)).get();
  if (!codeSnap.exists || !codeSnap.data().active) {
    throw new HttpsError("unauthenticated", "Member code is invalid or disabled.");
  }
  const memberSnap = await db.collection("members").doc(codeSnap.data().uid).get();
  if (!memberSnap.exists || !memberSnap.data().active) {
    throw new HttpsError("permission-denied", "Membership is inactive.");
  }
  const customToken = await auth.createCustomToken(codeSnap.data().uid, { member: true });
  return { customToken, displayName: memberSnap.data().name };
});
