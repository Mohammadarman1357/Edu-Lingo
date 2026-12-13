"use client";

import { useEffect, useState } from "react";
import { Button, Chip } from "@heroui/react";
import {
  ChartColumn,
  BookOpen,
  GraduationCap,
  SlidersVertical,
  Persons,
  ArrowRightFromSquare,
} from "@gravity-ui/icons";
import { collection, onSnapshot, query, limit, orderBy } from "firebase/firestore";
import { db } from "@/lib/firebase";
import { AuthGate } from "@/components/AuthGate";
import { OverviewTab } from "@/components/OverviewTab";
import { DictionaryTab } from "@/components/DictionaryTab";
import { LearningTab } from "@/components/LearningTab";
import { GamificationAndSettingsTab } from "@/components/GamificationAndSettingsTab";
import { UsersAndPacksTab } from "@/components/UsersAndPacksTab";

function AdminConsole({ user, role, signOut }) {
  const [activeNav, setActiveNav] = useState("overview");
  const [users, setUsers] = useState([]);
  const [dictionaryEntries, setDictionaryEntries] = useState([]);
  const [learningContent, setLearningContent] = useState([]);
  const [offlinePacks, setOfflinePacks] = useState([]);
  const [wordReports, setWordReports] = useState([]);
  const [analyticsEvents, setAnalyticsEvents] = useState([]);
  const [leaderboard, setLeaderboard] = useState([]);
  const [adminRoles, setAdminRoles] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [appConfig, setAppConfig] = useState({});

  useEffect(() => {
    if (!db) return;
    const unsubs = [
      onSnapshot(query(collection(db, "users"), limit(200)), (s) =>
        setUsers(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(query(collection(db, "dictionary_entries"), limit(500)), (s) =>
        setDictionaryEntries(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(query(collection(db, "learning_content"), limit(200)), (s) =>
        setLearningContent(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(query(collection(db, "offline_packs"), limit(100)), (s) =>
        setOfflinePacks(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(query(collection(db, "word_reports"), limit(150)), (s) =>
        setWordReports(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(query(collection(db, "analytics_events"), limit(250)), (s) =>
        setAnalyticsEvents(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(query(collection(db, "leaderboard"), limit(100)), (s) =>
        setLeaderboard(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(query(collection(db, "admin_roles"), limit(50)), (s) =>
        setAdminRoles(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(
        query(collection(db, "audit_logs"), orderBy("createdAt", "desc"), limit(120)),
        (s) => setAuditLogs(s.docs.map((d) => ({ id: d.id, ...d.data() })))
      ),
      onSnapshot(collection(db, "app_config"), (s) => {
        const cfg = {};
        s.docs.forEach((d) => {
          cfg[d.id] = d.data();
        });
        setAppConfig(cfg);
      }),
    ];
    return () => unsubs.forEach((u) => u());
  }, []);

  const canEditDictionary = [
    "super_admin",
    "admin",
    "dictionary_editor",
  ].includes(role);
  const canEditCurriculum = [
    "super_admin",
    "admin",
    "content_manager",
  ].includes(role);
  const canEditSettings = ["super_admin", "admin"].includes(role);

  const navItems = [
    { key: "overview", label: "Overview", icon: ChartColumn },
    { key: "dictionary", label: "Dictionary", icon: BookOpen },
    { key: "learning", label: "Curriculum", icon: GraduationCap },
    { key: "gamification", label: "Settings & AI", icon: SlidersVertical },
    { key: "users", label: "Users & Packs", icon: Persons },
  ];

  return (
    <div className="min-h-screen flex flex-col lg:flex-row bg-slate-50">
      <aside className="lg:w-64 bg-white border-b lg:border-b-0 lg:border-r border-slate-200 p-4 flex flex-col justify-between gap-4">
        <div className="space-y-4">
          <div>
            <Chip size="sm" color="success" variant="flat" className="mb-1">
              Edu Lingo Admin
            </Chip>
            <h1 className="text-lg font-bold text-slate-900">
              4 Language Dictionary
            </h1>
            <p className="text-xs text-slate-500">By Mohammad Arman</p>
          </div>

          <nav className="flex lg:flex-col gap-1.5 overflow-x-auto pb-1 lg:pb-0">
            {navItems.map((item) => {
              const Icon = item.icon;
              const active = activeNav === item.key;
              return (
                <button
                  key={item.key}
                  onClick={() => setActiveNav(item.key)}
                  className={`flex items-center gap-2.5 px-3 py-2.5 rounded-xl text-sm font-medium whitespace-nowrap transition-colors ${
                    active
                      ? "bg-emerald-600 text-white shadow-xs"
                      : "text-slate-700 hover:bg-slate-100"
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>
        </div>

        <div className="pt-3 border-t border-slate-100 space-y-2">
          <div className="text-xs">
            <p className="font-semibold text-slate-800 truncate">{user.email}</p>
            <Chip size="sm" color="secondary" variant="flat" className="mt-1">
              {role}
            </Chip>
          </div>
          <Button
            size="sm"
            variant="flat"
            color="danger"
            className="w-full"
            startContent={<ArrowRightFromSquare className="w-4 h-4" />}
            onPress={signOut}
          >
            Sign Out
          </Button>
        </div>
      </aside>

      <main className="flex-1 p-4 md:p-8 max-w-7xl w-full mx-auto">
        {activeNav === "overview" && (
          <OverviewTab
            users={users}
            dictionaryEntries={dictionaryEntries}
            learningContent={learningContent}
            offlinePacks={offlinePacks}
            wordReports={wordReports}
            analyticsEvents={analyticsEvents}
            leaderboard={leaderboard}
          />
        )}
        {activeNav === "dictionary" && (
          <DictionaryTab
            entries={dictionaryEntries}
            user={user}
            canEdit={canEditDictionary}
            offlinePacks={offlinePacks}
          />
        )}
        {activeNav === "learning" && (
          <LearningTab
            items={learningContent}
            user={user}
            canEdit={canEditCurriculum}
          />
        )}
        {activeNav === "gamification" && (
          <GamificationAndSettingsTab
            appConfig={appConfig}
            dictionaryEntries={dictionaryEntries}
            user={user}
            canEdit={canEditSettings}
          />
        )}
        {activeNav === "users" && (
          <UsersAndPacksTab
            users={users}
            adminRoles={adminRoles}
            wordReports={wordReports}
            offlinePacks={offlinePacks}
            auditLogs={auditLogs}
            currentUser={user}
            currentRole={role}
          />
        )}
      </main>
    </div>
  );
}

export default function AdminDashboardPage() {
  return (
    <AuthGate>
      {({ user, role, signOut }) => (
        <AdminConsole user={user} role={role} signOut={signOut} />
      )}
    </AuthGate>
  );
}
