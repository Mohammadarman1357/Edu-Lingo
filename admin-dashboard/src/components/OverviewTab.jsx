"use client";

import { useMemo, useState } from "react";
import {
  Card,
  CardBody,
  CardHeader,
  Chip,
  Input,
  Select,
  SelectItem,
  Table,
  TableBody,
  TableCell,
  TableColumn,
  TableHeader,
  TableRow,
} from "@heroui/react";
import {
  ChartColumn,
  BookOpen,
  GraduationCap,
  Persons,
  Magnifier,
  CircleExclamation,
  CloudArrowUpIn,
} from "@gravity-ui/icons";
import { isMissingTranslation, isIncompleteDefinition } from "@/lib/grammar";

export function OverviewTab({
  users,
  dictionaryEntries,
  learningContent,
  offlinePacks,
  wordReports,
  analyticsEvents,
  leaderboard,
}) {
  const [dateWindow, setDateWindow] = useState("30d");
  const [quickFilter, setQuickFilter] = useState("");

  const now = Date.now();
  const cutoffMs = useMemo(() => {
    if (dateWindow === "7d") return now - 7 * 86400_000;
    if (dateWindow === "30d") return now - 30 * 86400_000;
    return 0;
  }, [dateWindow, now]);

  const metrics = useMemo(() => {
    const toMs = (ts) =>
      ts?.toMillis ? ts.toMillis() : ts ? new Date(ts).getTime() : 0;

    const activeUsers = users.filter((u) => toMs(u.updatedAt) >= cutoffMs);
    const totalXpAll = users.reduce((s, u) => s + Number(u.totalXp || 0), 0);
    const totalLessonsCompleted = users.reduce(
      (s, u) => s + Number(u.completedLessons || 0),
      0
    );
    const publishedWords = dictionaryEntries.filter(
      (d) => d.status === "published"
    );
    const missingTrans = dictionaryEntries.filter((d) => isMissingTranslation(d));
    const incompleteDefs = dictionaryEntries.filter((d) =>
      isIncompleteDefinition(d)
    );
    const publishedLessons = learningContent.filter(
      (c) => c.status === "published"
    );
    const aiEvents = analyticsEvents.filter((e) =>
      String(e.eventType || "").toLowerCase().includes("ai")
    );
    const searchEvents = analyticsEvents.filter((e) =>
      String(e.eventType || "").toLowerCase().includes("search")
    );
    const openReports = wordReports.filter((r) => r.status === "open");

    const posBuckets = {};
    dictionaryEntries.forEach((d) => {
      const k = d.partOfSpeech || "Noun";
      posBuckets[k] = (posBuckets[k] || 0) + 1;
    });

    const langBuckets = { en: 0, bn: 0, ar: 0, ur: 0 };
    users.forEach((u) => {
      if (langBuckets[u.learningLanguage] !== undefined) {
        langBuckets[u.learningLanguage] += 1;
      }
    });

    const coursePairs = {};
    users.forEach((u) => {
      const pair = `${u.nativeLanguage || "en"} → ${u.learningLanguage || "ar"}`;
      coursePairs[pair] = (coursePairs[pair] || 0) + 1;
    });

    return {
      totalUsers: users.length,
      activeUsers: activeUsers.length,
      suspendedUsers: users.filter((u) => u.suspended === true).length,
      totalWords: dictionaryEntries.length,
      publishedWords: publishedWords.length,
      missingTranslations: missingTrans.length,
      incompleteDefs: incompleteDefs.length,
      totalContent: learningContent.length,
      publishedLessons: publishedLessons.length,
      totalLessonsCompleted,
      totalXpAll,
      publishedPacks: offlinePacks.filter((p) => p.status === "published").length,
      aiCallsCount: aiEvents.length,
      searchEventsCount: searchEvents.length,
      openReportsCount: openReports.length,
      leaderboardParticipants: leaderboard.length,
      posBuckets: Object.entries(posBuckets).sort((a, b) => b[1] - a[1]).slice(0, 6),
      langBuckets,
      topCourses: Object.entries(coursePairs).sort((a, b) => b[1] - a[1]).slice(0, 5),
    };
  }, [
    users,
    dictionaryEntries,
    learningContent,
    offlinePacks,
    wordReports,
    analyticsEvents,
    leaderboard,
    cutoffMs,
  ]);

  const recentUsers = useMemo(() => {
    const q = quickFilter.trim().toLowerCase();
    return [...users]
      .filter(
        (u) =>
          !q ||
          (u.displayName || "").toLowerCase().includes(q) ||
          (u.userId || "").toLowerCase().includes(q)
      )
      .slice(0, 8);
  }, [users, quickFilter]);

  const kpiCards = [
    {
      label: "Registered Learners",
      value: metrics.totalUsers,
      sub: `${metrics.activeUsers} active (${dateWindow})`,
      icon: Persons,
      color: "text-emerald-600 bg-emerald-50",
    },
    {
      label: "Cloud Dictionary Entries",
      value: metrics.totalWords,
      sub: `${metrics.publishedWords} published • ${metrics.missingTranslations} missing scripts`,
      icon: BookOpen,
      color: "text-sky-600 bg-sky-50",
    },
    {
      label: "Curriculum Modules",
      value: metrics.totalContent,
      sub: `${metrics.publishedLessons} published • ${metrics.totalLessonsCompleted} learner completions`,
      icon: GraduationCap,
      color: "text-purple-600 bg-purple-50",
    },
    {
      label: "Offline Packs & Reports",
      value: `${metrics.publishedPacks} Packs`,
      sub: `${metrics.openReportsCount} open word reports • ${metrics.aiCallsCount} AI events`,
      icon: CloudArrowUpIn,
      color: "text-amber-600 bg-amber-50",
    },
  ];

  const maxLangCount = Math.max(1, ...Object.values(metrics.langBuckets));

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">
            Platform Overview & Real-Time Metrics
          </h2>
          <p className="text-sm text-slate-500">
            Live Firestore metrics across 4 Language Dictionary (Bangla, English, Arabic, Urdu)
          </p>
        </div>
        <div className="flex items-center gap-3">
          <Input
            size="sm"
            placeholder="Filter learners..."
            value={quickFilter}
            onValueChange={setQuickFilter}
            startContent={<Magnifier className="w-4 h-4 text-slate-400" />}
            className="w-48"
          />
          <Select
            size="sm"
            selectedKeys={[dateWindow]}
            onChange={(e) => setDateWindow(e.target.value || "30d")}
            className="w-36"
            aria-label="Date range"
          >
            <SelectItem key="7d">Last 7 days</SelectItem>
            <SelectItem key="30d">Last 30 days</SelectItem>
            <SelectItem key="all">All time</SelectItem>
          </Select>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-4">
        {kpiCards.map((card) => {
          const Icon = card.icon;
          return (
            <Card key={card.label} className="border border-slate-200 shadow-xs">
              <CardBody className="flex flex-row items-start gap-3">
                <div className={`p-2.5 rounded-xl ${card.color}`}>
                  <Icon className="w-5 h-5" />
                </div>
                <div className="min-w-0">
                  <p className="text-xs font-medium text-slate-500">{card.label}</p>
                  <p className="text-2xl font-bold text-slate-900">{card.value}</p>
                  <p className="text-xs text-slate-500 mt-0.5 truncate">{card.sub}</p>
                </div>
              </CardBody>
            </Card>
          );
        })}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
        <Card className="border border-slate-200 shadow-xs">
          <CardHeader className="pb-1 flex items-center gap-2">
            <ChartColumn className="w-4 h-4 text-sky-600" />
            <h3 className="font-semibold text-sm">Active Target Language Demand</h3>
          </CardHeader>
          <CardBody className="space-y-3">
            {[
              { code: "bn", name: "Bangla (বাংলা)", bar: "bg-emerald-500" },
              { code: "en", name: "English", bar: "bg-sky-500" },
              { code: "ar", name: "Arabic (العربية)", bar: "bg-amber-500" },
              { code: "ur", name: "Urdu (اردو)", bar: "bg-purple-500" },
            ].map((lang) => {
              const count = metrics.langBuckets[lang.code] || 0;
              const pct = Math.round((count / maxLangCount) * 100);
              return (
                <div key={lang.code} className="space-y-1">
                  <div className="flex justify-between text-xs">
                    <span className="font-medium text-slate-700">{lang.name}</span>
                    <span className="text-slate-500">{count} learners</span>
                  </div>
                  <div className="h-2.5 bg-slate-100 rounded-full overflow-hidden">
                    <div
                      className={`h-full rounded-full ${lang.bar}`}
                      style={{ width: `${Math.max(4, pct)}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </CardBody>
        </Card>

        <Card className="border border-slate-200 shadow-xs">
          <CardHeader className="pb-1">
            <h3 className="font-semibold text-sm">Dictionary Grammar Distribution</h3>
          </CardHeader>
          <CardBody className="space-y-2.5">
            {metrics.posBuckets.length === 0 ? (
              <p className="text-xs text-slate-400">
                Add dictionary entries to see grammatical category counts.
              </p>
            ) : (
              metrics.posBuckets.map(([pos, cnt]) => (
                <div key={pos} className="flex items-center justify-between text-sm">
                  <span className="text-slate-700 truncate">{pos}</span>
                  <Chip size="sm" variant="flat" color="primary">
                    {cnt}
                  </Chip>
                </div>
              ))
            )}
          </CardBody>
        </Card>

        <Card className="border border-slate-200 shadow-xs">
          <CardHeader className="pb-1 flex items-center gap-2">
            <CircleExclamation className="w-4 h-4 text-amber-600" />
            <h3 className="font-semibold text-sm">Editorial & System Health</h3>
          </CardHeader>
          <CardBody className="space-y-2.5 text-sm">
            <div className="flex justify-between">
              <span className="text-slate-600">Total XP Earned</span>
              <span className="font-bold text-slate-900">
                {metrics.totalXpAll.toLocaleString()} XP
              </span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-600">Incomplete Definitions</span>
              <Chip
                size="sm"
                color={metrics.incompleteDefs > 0 ? "warning" : "success"}
                variant="flat"
              >
                {metrics.incompleteDefs}
              </Chip>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-600">Open User Word Reports</span>
              <Chip
                size="sm"
                color={metrics.openReportsCount > 0 ? "danger" : "success"}
                variant="flat"
              >
                {metrics.openReportsCount}
              </Chip>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-600">Leaderboard Opted-In</span>
              <span className="font-semibold">{metrics.leaderboardParticipants}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-600">Suspended Accounts</span>
              <span className="font-semibold text-rose-600">
                {metrics.suspendedUsers}
              </span>
            </div>
          </CardBody>
        </Card>
      </div>

      <Card className="border border-slate-200 shadow-xs">
        <CardHeader>
          <h3 className="font-semibold text-sm">Recent Learner Activity</h3>
        </CardHeader>
        <CardBody className="p-0 overflow-x-auto">
          <Table aria-label="Recent learner activity" removeWrapper>
            <TableHeader>
              <TableColumn>LEARNER</TableColumn>
              <TableColumn>COURSE PAIR</TableColumn>
              <TableColumn>TOTAL XP</TableColumn>
              <TableColumn>STREAK</TableColumn>
              <TableColumn>LESSONS</TableColumn>
              <TableColumn>STATUS</TableColumn>
            </TableHeader>
            <TableBody emptyContent="No learner profiles synced to Firestore yet.">
              {recentUsers.map((u) => (
                <TableRow key={u.id}>
                  <TableCell>
                    <div className="font-semibold text-slate-900">{u.displayName}</div>
                    <div className="text-xs text-slate-400">{u.id}</div>
                  </TableCell>
                  <TableCell>
                    <Chip size="sm" variant="flat">
                      {u.nativeLanguage} → {u.learningLanguage}
                    </Chip>
                  </TableCell>
                  <TableCell className="font-semibold">{u.totalXp || 0}</TableCell>
                  <TableCell>{u.currentStreak || 0}d</TableCell>
                  <TableCell>{u.completedLessons || 0}</TableCell>
                  <TableCell>
                    <Chip
                      size="sm"
                      color={u.suspended ? "danger" : "success"}
                      variant="flat"
                    >
                      {u.suspended ? "Suspended" : "Active"}
                    </Chip>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardBody>
      </Card>
    </div>
  );
}
