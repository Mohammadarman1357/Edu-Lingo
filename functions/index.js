const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

const app = initializeApp();
const DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  "ai-studio-android-edulingo-d33bf6cc-d049-4448-b424-9d4a5c89749b";
const INITIAL_OWNER_EMAIL = (
  process.env.OWNER_EMAIL || "armanhabib1357@gmail.com"
).toLowerCase();

const db = getFirestore(app, DATABASE_ID);
const auth = getAuth(app);

const ALLOWED_ROLES = [
  "super_admin",
  "admin",
  "dictionary_editor",
  "content_manager",
  "analytics_viewer",
];

async function requireCallerRole(request, allowedRoles) {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication is required.");
  }
  const uid = request.auth.uid;
  const claimRole = request.auth.token?.role;
  if (typeof claimRole === "string" && allowedRoles.includes(claimRole)) {
    return { uid, email: request.auth.token?.email || "", role: claimRole };
  }
  const roleDoc = await db.collection("admin_roles").doc(uid).get();
  if (roleDoc.exists) {
    const data = roleDoc.data();
    if (data?.active === true && allowedRoles.includes(data.role)) {
      return { uid, email: data.email || request.auth.token?.email || "", role: data.role };
    }
  }
  throw new HttpsError("permission-denied", "Insufficient administrative privileges.");
}

async function writeAuditLog(actorUid, actorEmail, action, targetCollection, targetId, details = {}) {
  await db.collection("audit_logs").add({
    actorUid,
    actorEmail,
    action,
    targetCollection,
    targetId,
    details,
    createdAt: FieldValue.serverTimestamp(),
  });
}

/**
 * Callable: Bootstraps the initial super_admin account strictly for armanhabib1357@gmail.com
 * with a verified email when no conflicting public elevation exists.
 */
exports.bootstrapInitialOwner = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Sign in with Google first.");
  }
  const email = (request.auth.token?.email || "").toLowerCase();
  const verified = request.auth.token?.email_verified === true;
  if (!verified || email !== INITIAL_OWNER_EMAIL) {
    throw new HttpsError(
      "permission-denied",
      "Only the designated verified owner account can initialize super_admin access."
    );
  }

  const uid = request.auth.uid;
  await auth.setCustomUserClaims(uid, { role: "super_admin" });
  await db.collection("admin_roles").doc(uid).set(
    {
      uid,
      email,
      displayName: request.auth.token?.name || "Mohammad Arman",
      role: "super_admin",
      active: true,
      updatedAt: FieldValue.serverTimestamp(),
    },
    { merge: true }
  );

  await writeAuditLog(uid, email, "BOOTSTRAP_SUPER_ADMIN", "admin_roles", uid, {
    method: "bootstrapInitialOwner",
  });

  return { ok: true, uid, role: "super_admin" };
});

/**
 * Callable: Assigns or revokes an admin RBAC role (super_admin only).
 */
exports.setAdminRole = onCall(async (request) => {
  const actor = await requireCallerRole(request, ["super_admin"]);
  const { targetUid, email, displayName, role, active } = request.data || {};
  if (!targetUid || typeof targetUid !== "string") {
    throw new HttpsError("invalid-argument", "targetUid is required.");
  }
  if (!ALLOWED_ROLES.includes(role)) {
    throw new HttpsError("invalid-argument", `Invalid role: ${role}`);
  }
  const isActive = active !== false;
  if (targetUid === actor.uid && !isActive) {
    throw new HttpsError("failed-precondition", "Super Admin cannot deactivate themselves.");
  }

  await auth.setCustomUserClaims(targetUid, { role: isActive ? role : null });
  await db.collection("admin_roles").doc(targetUid).set(
    {
      uid: targetUid,
      email: String(email || "").slice(0, 120),
      displayName: String(displayName || "Admin").slice(0, 80),
      role,
      active: isActive,
      updatedAt: FieldValue.serverTimestamp(),
    },
    { merge: true }
  );

  await writeAuditLog(actor.uid, actor.email, "SET_ADMIN_ROLE", "admin_roles", targetUid, {
    role,
    active: isActive,
  });

  return { ok: true, targetUid, role, active: isActive };
});

/**
 * Callable: Suspend or reactivate a learner account (super_admin or admin).
 */
exports.setUserSuspension = onCall(async (request) => {
  const actor = await requireCallerRole(request, ["super_admin", "admin"]);
  const { targetUserId, suspended } = request.data || {};
  if (!targetUserId || typeof targetUserId !== "string") {
    throw new HttpsError("invalid-argument", "targetUserId is required.");
  }
  const flag = Boolean(suspended);
  await db.collection("users").doc(targetUserId).set(
    {
      suspended: flag,
      status: flag ? "suspended" : "active",
      updatedAt: FieldValue.serverTimestamp(),
    },
    { merge: true }
  );

  await writeAuditLog(
    actor.uid,
    actor.email,
    flag ? "SUSPEND_USER" : "REACTIVATE_USER",
    "users",
    targetUserId,
    { suspended: flag }
  );

  return { ok: true, targetUserId, suspended: flag };
});

/**
 * Callable: Bulk import dictionary entries with server-side validation and batching.
 */
exports.bulkImportDictionary = onCall(async (request) => {
  const actor = await requireCallerRole(request, ["super_admin", "admin", "dictionary_editor"]);
  const entries = request.data?.entries;
  if (!Array.isArray(entries) || entries.length === 0 || entries.length > 250) {
    throw new HttpsError("invalid-argument", "Provide between 1 and 250 dictionary entries.");
  }

  const batch = db.batch();
  let count = 0;
  for (const item of entries) {
    if (!item || typeof item.englishWord !== "string" || !item.englishWord.trim()) continue;
    const rawId =
      item.entryId ||
      item.id ||
      `${item.englishWord.trim().toLowerCase().replace(/[^a-z0-9]+/g, "_")}_${(item.partOfSpeech || "noun").toLowerCase().replace(/[^a-z0-9]+/g, "_")}`;
    const docId = rawId.slice(0, 100);
    const ref = db.collection("dictionary_entries").doc(docId);
    batch.set(
      ref,
      {
        entryId: docId,
        englishWord: String(item.englishWord || "").trim(),
        banglaWord: String(item.banglaWord || "").trim(),
        arabicWord: String(item.arabicWord || "").trim(),
        urduWord: String(item.urduWord || "").trim(),
        englishIpa: String(item.englishIpa || "").trim(),
        banglaTranslit: String(item.banglaTranslit || "").trim(),
        arabicTranslit: String(item.arabicTranslit || "").trim(),
        urduTranslit: String(item.urduTranslit || "").trim(),
        partOfSpeech: String(item.partOfSpeech || "Noun").trim(),
        posBangla: String(item.posBangla || "").trim(),
        posArabic: String(item.posArabic || "").trim(),
        posUrdu: String(item.posUrdu || "").trim(),
        englishDefinition: String(item.englishDefinition || "").trim(),
        banglaDefinition: String(item.banglaDefinition || "").trim(),
        arabicDefinition: String(item.arabicDefinition || "").trim(),
        urduDefinition: String(item.urduDefinition || "").trim(),
        exampleEnglish: String(item.exampleEnglish || "").trim(),
        exampleBangla: String(item.exampleBangla || "").trim(),
        exampleArabic: String(item.exampleArabic || "").trim(),
        exampleUrdu: String(item.exampleUrdu || "").trim(),
        synonymsCsv: String(item.synonymsCsv || "").trim(),
        antonymsCsv: String(item.antonymsCsv || "").trim(),
        etymology: String(item.etymology || "").trim(),
        grammarNote: String(item.grammarNote || "").trim(),
        category: String(item.category || "General").trim(),
        difficulty: String(item.difficulty || "Beginner").trim(),
        packId: String(item.packId || "cloud_published").trim(),
        status: ["draft", "published", "archived"].includes(item.status) ? item.status : "draft",
        version: Number(item.version || 1),
        updatedBy: actor.uid,
        updatedAt: FieldValue.serverTimestamp(),
      },
      { merge: true }
    );
    count++;
  }
  await batch.commit();
  await writeAuditLog(actor.uid, actor.email, "BULK_IMPORT_DICTIONARY", "dictionary_entries", "batch", {
    importedCount: count,
  });

  return { ok: true, importedCount: count };
});

/**
 * Callable: Validates & records an idempotent lesson reward transactionally.
 */
exports.recordValidatedLessonReward = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required.");
  }
  const uid = request.auth.uid;
  const { claimId, courseId, lessonId, xpEarned, gemsEarned, perfect } = request.data || {};
  if (!claimId || !courseId || !lessonId) {
    throw new HttpsError("invalid-argument", "claimId, courseId, and lessonId are required.");
  }
  const safeXp = Math.min(200, Math.max(0, Number(xpEarned || 0)));
  const safeGems = Math.min(100, Math.max(0, Number(gemsEarned || 0)));

  const claimRef = db.collection("users").doc(uid).collection("rewardClaims").doc(String(claimId).slice(0, 120));
  const userRef = db.collection("users").doc(uid);

  const result = await db.runTransaction(async (tx) => {
    const existingClaim = await tx.get(claimRef);
    if (existingClaim.exists) {
      return { duplicate: true };
    }
    const userSnap = await tx.get(userRef);
    if (userSnap.exists && userSnap.data()?.suspended === true) {
      throw new HttpsError("permission-denied", "Account is suspended.");
    }
    tx.set(claimRef, {
      claimId: String(claimId).slice(0, 120),
      courseId: String(courseId).slice(0, 20),
      lessonId: String(lessonId).slice(0, 64),
      xpEarned: safeXp,
      gemsEarned: safeGems,
      perfect: Boolean(perfect),
      createdAt: FieldValue.serverTimestamp(),
    });
    return { duplicate: false };
  });

  return { ok: true, ...result };
});
