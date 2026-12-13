import { initializeApp, getApps, getApp } from "firebase/app";
import { getAuth, GoogleAuthProvider } from "firebase/auth";
import {
  getFirestore,
  collection,
  addDoc,
  serverTimestamp,
} from "firebase/firestore";
import { getFunctions } from "firebase/functions";

export const OWNER_EMAIL = "armanhabib1357@gmail.com";
export const FIRESTORE_DATABASE_ID =
  process.env.NEXT_PUBLIC_FIRESTORE_DATABASE_ID ||
  "ai-studio-android-edulingo-d33bf6cc-d049-4448-b424-9d4a5c89749b";

const firebaseConfig = {
  apiKey: process.env.NEXT_PUBLIC_FIREBASE_API_KEY || "",
  authDomain:
    process.env.NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN ||
    "gen-lang-client-0854282379.firebaseapp.com",
  projectId:
    process.env.NEXT_PUBLIC_FIREBASE_PROJECT_ID ||
    "gen-lang-client-0854282379",
  storageBucket:
    process.env.NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET ||
    "gen-lang-client-0854282379.firebasestorage.app",
  messagingSenderId:
    process.env.NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID || "149996649103",
  appId: process.env.NEXT_PUBLIC_FIREBASE_APP_ID || "",
};

export const isFirebaseConfigured = Boolean(
  firebaseConfig.apiKey &&
    firebaseConfig.apiKey !== "your_firebase_web_api_key" &&
    firebaseConfig.projectId
);

let app = null;
let auth = null;
let db = null;
let functions = null;
const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: "select_account" });

if (isFirebaseConfigured) {
  app = getApps().length ? getApp() : initializeApp(firebaseConfig);
  auth = getAuth(app);
  db = getFirestore(app, FIRESTORE_DATABASE_ID);
  functions = getFunctions(app);
}

export { app, auth, db, functions, googleProvider };

export async function writeAuditLog(
  user,
  action,
  targetCollection,
  targetId,
  details = {}
) {
  if (!db || !user) return;
  await addDoc(collection(db, "audit_logs"), {
    actorUid: user.uid,
    actorEmail: user.email || "",
    action,
    targetCollection,
    targetId: String(targetId || "unknown"),
    details,
    createdAt: serverTimestamp(),
  });
}
