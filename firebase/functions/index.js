const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

const AUTHORIZED_ADMIN_UID = "PKXUd3HNwQR52ijWSSuz10uFaHG3";

// Callable function to grant admin=true custom claim strictly from trusted server
exports.grantAdminClaim = functions.https.onCall(async (data, context) => {
  if (!context.auth || (context.auth.uid !== AUTHORIZED_ADMIN_UID && context.auth.token.admin !== true)) {
    throw new functions.https.HttpsError("permission-denied", "Only authorized Admin can grant claims.");
  }
  const targetUid = String(data.targetUid || "").trim();
  if (!targetUid) {
    throw new functions.https.HttpsError("invalid-argument", "targetUid is required.");
  }
  await admin.auth().setCustomUserClaims(targetUid, { admin: true });
  return { ok: true, targetUid };
});
