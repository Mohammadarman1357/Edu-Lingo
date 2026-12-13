/**
 * Secure one-time owner bootstrap script using Firebase Admin SDK (Application Default Credentials).
 * Usage:
 *   GOOGLE_APPLICATION_CREDENTIALS=/path/to/service-account.json node scripts/bootstrap-owner.js <OWNER_UID>
 */
const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

const OWNER_EMAIL = "armanhabib1357@gmail.com";
const DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  "ai-studio-android-edulingo-d33bf6cc-d049-4448-b424-9d4a5c89749b";

async function main() {
  const targetUid = process.argv[2];
  const app = initializeApp();
  const auth = getAuth(app);
  const db = getFirestore(app, DATABASE_ID);

  const user = targetUid
    ? await auth.getUser(targetUid)
    : await auth.getUserByEmail(OWNER_EMAIL);

  if ((user.email || "").toLowerCase() !== OWNER_EMAIL) {
    throw new Error(`Refusing to grant initial owner role to non-owner email: ${user.email}`);
  }

  await auth.setCustomUserClaims(user.uid, { role: "super_admin" });
  await db.collection("admin_roles").doc(user.uid).set(
    {
      uid: user.uid,
      email: user.email,
      displayName: user.displayName || "Mohammad Arman",
      role: "super_admin",
      active: true,
      updatedAt: FieldValue.serverTimestamp(),
    },
    { merge: true }
  );

  await db.collection("audit_logs").add({
    actorUid: user.uid,
    actorEmail: user.email,
    action: "CLI_BOOTSTRAP_SUPER_ADMIN",
    targetCollection: "admin_roles",
    targetId: user.uid,
    createdAt: FieldValue.serverTimestamp(),
  });

  console.log(`Super Admin role provisioned for ${user.email} (${user.uid}).`);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
