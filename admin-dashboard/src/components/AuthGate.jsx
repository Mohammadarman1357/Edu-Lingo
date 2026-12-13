"use client";

import { useEffect, useState } from "react";
import {
  Button,
  Card,
  CardBody,
  CardHeader,
  Chip,
  Spinner,
} from "@heroui/react";
import {
  ShieldCheck,
  ArrowRightFromSquare,
  Person,
  CircleExclamation,
} from "@gravity-ui/icons";
import {
  onAuthStateChanged,
  signInWithPopup,
  signOut,
} from "firebase/auth";
import {
  doc,
  getDoc,
  setDoc,
  serverTimestamp,
} from "firebase/firestore";
import { httpsCallable } from "firebase/functions";
import {
  auth,
  db,
  functions,
  googleProvider,
  isFirebaseConfigured,
  OWNER_EMAIL,
  writeAuditLog,
} from "@/lib/firebase";

export function AuthGate({ children }) {
  const [user, setUser] = useState(null);
  const [roleDoc, setRoleDoc] = useState(null);
  const [loading, setLoading] = useState(true);
  const [bootstrapping, setBootstrapping] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!isFirebaseConfigured || !auth || !db) {
      setLoading(false);
      return;
    }
    const unsub = onAuthStateChanged(auth, async (u) => {
      setUser(u);
      setError("");
      if (!u) {
        setRoleDoc(null);
        setLoading(false);
        return;
      }
      setLoading(true);
      try {
        const ref = doc(db, "admin_roles", u.uid);
        const snap = await getDoc(ref);
        if (snap.exists() && snap.data()?.active === true) {
          setRoleDoc(snap.data());
        } else {
          setRoleDoc(null);
        }
      } catch (err) {
        setError(err?.message || "Unable to verify admin role.");
        setRoleDoc(null);
      } finally {
        setLoading(false);
      }
    });
    return () => unsub();
  }, []);

  async function handleGoogleLogin() {
    if (!auth) return;
    setError("");
    try {
      await signInWithPopup(auth, googleProvider);
    } catch (err) {
      setError(err?.message || "Google sign-in failed.");
    }
  }

  async function handleOwnerBootstrap() {
    if (!user || !db) return;
    setBootstrapping(true);
    setError("");
    try {
      // First attempt Cloud Function bootstrapInitialOwner (sets Auth Custom Claims + Firestore admin_roles)
      if (functions) {
        try {
          const fn = httpsCallable(functions, "bootstrapInitialOwner");
          await fn();
          await user.getIdToken(true);
        } catch {
          // Fallback to rule-guarded verified-owner bootstrap in Firestore when Functions aren't deployed yet
          await setDoc(doc(db, "admin_roles", user.uid), {
            uid: user.uid,
            email: user.email || OWNER_EMAIL,
            displayName: user.displayName || "Mohammad Arman",
            role: "super_admin",
            active: true,
            updatedAt: serverTimestamp(),
          });
          await writeAuditLog(
            user,
            "BOOTSTRAP_SUPER_ADMIN",
            "admin_roles",
            user.uid,
            { email: user.email }
          );
        }
      }
      const snap = await getDoc(doc(db, "admin_roles", user.uid));
      if (snap.exists()) {
        setRoleDoc(snap.data());
      }
    } catch (err) {
      setError(err?.message || "Owner bootstrap denied by security rules.");
    } finally {
      setBootstrapping(false);
    }
  }

  if (!isFirebaseConfigured) {
    return (
      <div className="min-h-screen flex items-center justify-center p-6 bg-slate-50">
        <Card className="max-w-xl w-full shadow-lg border border-amber-200">
          <CardHeader className="flex gap-3 items-center bg-amber-50/70">
            <CircleExclamation className="w-6 h-6 text-amber-600" />
            <div>
              <h1 className="text-lg font-bold text-slate-900">
                Firebase Web Configuration Required
              </h1>
              <p className="text-xs text-slate-600">
                4 Language Dictionary (Edu Lingo) Admin Console
              </p>
            </div>
          </CardHeader>
          <CardBody className="space-y-3 text-sm text-slate-700">
            <p>
              Set your public Firebase Web App config in{" "}
              <code className="px-1.5 py-0.5 bg-slate-100 rounded">
                admin-dashboard/.env.local
              </code>{" "}
              using{" "}
              <code className="px-1.5 py-0.5 bg-slate-100 rounded">
                .env.example
              </code>{" "}
              for project{" "}
              <strong>gen-lang-client-0854282379</strong>.
            </p>
            <p className="text-xs text-slate-500">
              Firestore database ID:{" "}
              <code>ai-studio-android-edulingo-d33bf6cc-d049-4448-b424-9d4a5c89749b</code>
            </p>
          </CardBody>
        </Card>
      </div>
    );
  }

  if (loading) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center gap-3 bg-slate-50">
        <Spinner size="lg" color="success" />
        <p className="text-sm text-slate-600 font-medium">
          Verifying administrator session...
        </p>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="min-h-screen flex items-center justify-center p-6 bg-gradient-to-br from-emerald-50 via-white to-sky-50">
        <Card className="max-w-md w-full shadow-xl border border-slate-200">
          <CardHeader className="flex flex-col items-start gap-2 pb-2">
            <Chip color="success" variant="flat" size="sm">
              4 Language Dictionary • Admin Portal
            </Chip>
            <h1 className="text-2xl font-bold text-slate-900">
              Edu Lingo Administration
            </h1>
            <p className="text-sm text-slate-600">
              Sign in with an authorized Google administrator account to manage
              Bangla, English, Arabic & Urdu dictionary content, curriculum,
              gamification, offline packs, and learners.
            </p>
          </CardHeader>
          <CardBody className="space-y-4">
            {error && (
              <div className="p-3 rounded-lg bg-red-50 text-red-700 text-xs border border-red-200">
                {error}
              </div>
            )}
            <Button
              color="primary"
              size="lg"
              className="w-full font-semibold"
              startContent={<ShieldCheck className="w-5 h-5" />}
              onPress={handleGoogleLogin}
            >
              Sign in with Google
            </Button>
            <p className="text-xs text-slate-400 text-center">
              Protected by Firebase Authentication & Zero-Trust RBAC Rules •
              Developed by Mohammad Arman
            </p>
          </CardBody>
        </Card>
      </div>
    );
  }

  if (!roleDoc) {
    const isOwnerEmail =
      (user.email || "").toLowerCase() === OWNER_EMAIL && user.emailVerified;
    return (
      <div className="min-h-screen flex items-center justify-center p-6 bg-slate-50">
        <Card className="max-w-lg w-full shadow-lg border border-slate-200">
          <CardHeader className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Person className="w-5 h-5 text-slate-600" />
              <div>
                <h2 className="text-lg font-bold text-slate-900">
                  {isOwnerEmail
                    ? "Initialize Owner Super Admin Access"
                    : "Access Restricted"}
                </h2>
                <p className="text-xs text-slate-500">{user.email}</p>
              </div>
            </div>
            <Chip color={isOwnerEmail ? "success" : "danger"} variant="flat" size="sm">
              {isOwnerEmail ? "Verified Owner" : "Unauthorized"}
            </Chip>
          </CardHeader>
          <CardBody className="space-y-4 text-sm text-slate-700">
            {error && (
              <div className="p-3 rounded-lg bg-red-50 text-red-700 text-xs border border-red-200">
                {error}
              </div>
            )}
            {isOwnerEmail ? (
              <>
                <p>
                  Your verified owner Google account (
                  <strong>{OWNER_EMAIL}</strong>) has not provisioned its{" "}
                  <code>super_admin</code> role document yet. Click below to
                  securely initialize owner permissions.
                </p>
                <Button
                  color="success"
                  className="w-full font-semibold text-white"
                  isLoading={bootstrapping}
                  onPress={handleOwnerBootstrap}
                >
                  Provision Super Admin Access
                </Button>
              </>
            ) : (
              <p>
                Your account does not have an active administrator role in{" "}
                <code>admin_roles</code>. Public self-registration as admin is
                disabled. Ask the Super Admin ({OWNER_EMAIL}) to assign your
                role.
              </p>
            )}
            <Button
              variant="bordered"
              color="danger"
              startContent={<ArrowRightFromSquare className="w-4 h-4" />}
              onPress={() => signOut(auth)}
            >
              Sign Out
            </Button>
          </CardBody>
        </Card>
      </div>
    );
  }

  return children({
    user,
    role: roleDoc.role,
    roleDoc,
    signOut: () => signOut(auth),
  });
}
