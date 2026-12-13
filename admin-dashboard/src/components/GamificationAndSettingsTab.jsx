"use client";

import { useEffect, useState } from "react";
import {
  Button,
  Card,
  CardBody,
  CardHeader,
  Input,
  Switch,
  Textarea,
} from "@heroui/react";
import { doc, setDoc, serverTimestamp } from "firebase/firestore";
import { db, writeAuditLog } from "@/lib/firebase";

export function GamificationAndSettingsTab({
  appConfig,
  dictionaryEntries,
  user,
  canEdit,
}) {
  const [globalCfg, setGlobalCfg] = useState({
    wordOfTheDayId: "peace_greeting",
    maintenanceMode: false,
    maintenanceMessage: "",
    announcementBanner: "",
    freeDictEnabled: true,
    wiktionaryEnabled: true,
    myMemoryEnabled: true,
  });

  const [gameCfg, setGameCfg] = useState({
    baseLessonXp: 15,
    perfectBonusXp: 10,
    dailyGoalOptionsCsv: "10,20,30,50",
    streakFreezeCostGems: 40,
    heartRefillCostGems: 30,
    quest1Title: "Earn 50 XP today",
    quest2Title: "Complete 2 lessons",
    leaderboardResetCadence: "Weekly (Sunday 23:59 UTC)",
  });

  const [aiCfg, setAiCfg] = useState({
    aiTutorEnabled: true,
    dailyAiLimit: 40,
    primaryModel: "gemini-4-hydrogen",
    fallbackModel: "gemini-3.5-flash-lite",
    tutorSystemPrompt:
      "You are Edu Lingo's multilingual tutor for Bangla, English, Arabic, and Urdu. Be concise, accurate, and clearly label AI explanations.",
    grammarTemplate:
      "Compare morphology, roots, register, and 2 natural examples across Bangla, English, Arabic, and Urdu.",
  });

  const [saving, setSaving] = useState(false);
  const [statusMsg, setStatusMsg] = useState("");

  useEffect(() => {
    if (appConfig.global_settings) {
      setGlobalCfg((prev) => ({ ...prev, ...appConfig.global_settings }));
    }
    if (appConfig.gamification_rules) {
      setGameCfg((prev) => ({ ...prev, ...appConfig.gamification_rules }));
    }
    if (appConfig.ai_tutor_config) {
      setAiCfg((prev) => ({ ...prev, ...appConfig.ai_tutor_config }));
    }
  }, [appConfig]);

  async function saveDoc(docId, data, action) {
    if (!canEdit || !db) return;
    setSaving(true);
    setStatusMsg("");
    try {
      await setDoc(
        doc(db, "app_config", docId),
        { ...data, updatedBy: user.uid, updatedAt: serverTimestamp() },
        { merge: true }
      );
      await writeAuditLog(user, action, "app_config", docId, data);
      setStatusMsg(`Updated ${docId} configuration.`);
    } catch (err) {
      setStatusMsg(`Save failed: ${err?.message}`);
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-xl font-bold text-slate-900">
          Gamification, AI Tutor & Global App Settings
        </h2>
        <p className="text-sm text-slate-500">
          Changes pushed to <code>/app_config</code> dynamically configure Android
          app behavior, Featured Word of the Day, AI Tutor limits, and maintenance controls.
        </p>
      </div>

      {statusMsg && (
        <div className="px-3 py-2 rounded-lg bg-emerald-50 border border-emerald-200 text-xs text-emerald-800">
          {statusMsg}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Gamification & Quests */}
        <Card className="border border-slate-200 shadow-xs">
          <CardHeader className="font-bold text-slate-900">
            Gamification Rules, Shop & Quests
          </CardHeader>
          <CardBody className="space-y-3">
            <div className="grid grid-cols-2 gap-3">
              <Input
                label="Base Lesson XP"
                type="number"
                value={String(gameCfg.baseLessonXp)}
                onValueChange={(v) =>
                  setGameCfg({ ...gameCfg, baseLessonXp: Number(v || 15) })
                }
              />
              <Input
                label="Perfect Bonus XP"
                type="number"
                value={String(gameCfg.perfectBonusXp)}
                onValueChange={(v) =>
                  setGameCfg({ ...gameCfg, perfectBonusXp: Number(v || 10) })
                }
              />
              <Input
                label="Streak Freeze Cost (Gems)"
                type="number"
                value={String(gameCfg.streakFreezeCostGems)}
                onValueChange={(v) =>
                  setGameCfg({ ...gameCfg, streakFreezeCostGems: Number(v || 40) })
                }
              />
              <Input
                label="Heart Refill Cost (Gems)"
                type="number"
                value={String(gameCfg.heartRefillCostGems)}
                onValueChange={(v) =>
                  setGameCfg({ ...gameCfg, heartRefillCostGems: Number(v || 30) })
                }
              />
            </div>
            <Input
              label="Daily Goal Options (XP CSV)"
              value={gameCfg.dailyGoalOptionsCsv}
              onValueChange={(v) => setGameCfg({ ...gameCfg, dailyGoalOptionsCsv: v })}
            />
            <Input
              label="Featured Daily Quest 1"
              value={gameCfg.quest1Title}
              onValueChange={(v) => setGameCfg({ ...gameCfg, quest1Title: v })}
            />
            <Input
              label="Leaderboard Reset Cadence"
              value={gameCfg.leaderboardResetCadence}
              onValueChange={(v) =>
                setGameCfg({ ...gameCfg, leaderboardResetCadence: v })
              }
            />
            {canEdit && (
              <Button
                color="primary"
                isLoading={saving}
                onPress={() =>
                  saveDoc("gamification_rules", gameCfg, "UPDATE_GAMIFICATION_RULES")
                }
              >
                Save Gamification Rules
              </Button>
            )}
          </CardBody>
        </Card>

        {/* Global App Settings & Providers */}
        <Card className="border border-slate-200 shadow-xs">
          <CardHeader className="font-bold text-slate-900">
            Global App Controls, Featured Word & Providers
          </CardHeader>
          <CardBody className="space-y-3">
            <Input
              label="Featured Word of the Day Entry ID"
              description={`Suggestions: ${dictionaryEntries
                .slice(0, 4)
                .map((e) => e.id)
                .join(", ") || "peace_greeting"}`}
              value={globalCfg.wordOfTheDayId}
              onValueChange={(v) =>
                setGlobalCfg({ ...globalCfg, wordOfTheDayId: v })
              }
            />
            <Input
              label="Global Announcement Banner"
              placeholder="Optional announcement displayed in app..."
              value={globalCfg.announcementBanner}
              onValueChange={(v) =>
                setGlobalCfg({ ...globalCfg, announcementBanner: v })
              }
            />
            <div className="flex items-center justify-between py-1">
              <span className="text-sm font-medium">Maintenance Mode</span>
              <Switch
                isSelected={globalCfg.maintenanceMode}
                onValueChange={(v) =>
                  setGlobalCfg({ ...globalCfg, maintenanceMode: v })
                }
              />
            </div>
            <Input
              label="Maintenance Banner Message"
              value={globalCfg.maintenanceMessage}
              onValueChange={(v) =>
                setGlobalCfg({ ...globalCfg, maintenanceMessage: v })
              }
            />
            <div className="grid grid-cols-3 gap-2 pt-1">
              <Switch
                size="sm"
                isSelected={globalCfg.freeDictEnabled}
                onValueChange={(v) =>
                  setGlobalCfg({ ...globalCfg, freeDictEnabled: v })
                }
              >
                FreeDict API
              </Switch>
              <Switch
                size="sm"
                isSelected={globalCfg.wiktionaryEnabled}
                onValueChange={(v) =>
                  setGlobalCfg({ ...globalCfg, wiktionaryEnabled: v })
                }
              >
                Wiktionary
              </Switch>
              <Switch
                size="sm"
                isSelected={globalCfg.myMemoryEnabled}
                onValueChange={(v) =>
                  setGlobalCfg({ ...globalCfg, myMemoryEnabled: v })
                }
              >
                MyMemory
              </Switch>
            </div>
            {canEdit && (
              <Button
                color="success"
                className="text-white"
                isLoading={saving}
                onPress={() =>
                  saveDoc("global_settings", globalCfg, "UPDATE_GLOBAL_SETTINGS")
                }
              >
                Save Global Settings
              </Button>
            )}
          </CardBody>
        </Card>

        {/* AI Tutor Configuration */}
        <Card className="border border-slate-200 shadow-xs lg:col-span-2">
          <CardHeader className="font-bold text-slate-900">
            Firebase AI Logic (Gemini) Tutor Policy & Prompt Templates
          </CardHeader>
          <CardBody className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-4">
              <Switch
                isSelected={aiCfg.aiTutorEnabled}
                onValueChange={(v) => setAiCfg({ ...aiCfg, aiTutorEnabled: v })}
              >
                Enable AI Tutor & Grammar Insights in Mobile App
              </Switch>
              <Input
                className="w-44"
                label="Daily AI Turns Limit"
                type="number"
                value={String(aiCfg.dailyAiLimit)}
                onValueChange={(v) =>
                  setAiCfg({ ...aiCfg, dailyAiLimit: Number(v || 40) })
                }
              />
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <Input
                label="Primary Gemini Model"
                value={aiCfg.primaryModel}
                onValueChange={(v) => setAiCfg({ ...aiCfg, primaryModel: v })}
              />
              <Input
                label="Fallback Gemini Model"
                value={aiCfg.fallbackModel}
                onValueChange={(v) => setAiCfg({ ...aiCfg, fallbackModel: v })}
              />
            </div>
            <Textarea
              label="AI Tutor System Instruction"
              value={aiCfg.tutorSystemPrompt}
              onValueChange={(v) => setAiCfg({ ...aiCfg, tutorSystemPrompt: v })}
            />
            <Textarea
              label="Deep Grammar Template"
              value={aiCfg.grammarTemplate}
              onValueChange={(v) => setAiCfg({ ...aiCfg, grammarTemplate: v })}
            />
            {canEdit && (
              <Button
                color="secondary"
                isLoading={saving}
                onPress={() =>
                  saveDoc("ai_tutor_config", aiCfg, "UPDATE_AI_TUTOR_CONFIG")
                }
              >
                Save AI Tutor Configuration
              </Button>
            )}
          </CardBody>
        </Card>
      </div>
    </div>
  );
}
