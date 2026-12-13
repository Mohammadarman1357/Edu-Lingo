"use client";

import { useMemo, useState } from "react";
import {
  Button,
  Card,
  CardBody,
  Chip,
  Input,
  Modal,
  ModalBody,
  ModalContent,
  ModalFooter,
  ModalHeader,
  Select,
  SelectItem,
  Table,
  TableBody,
  TableCell,
  TableColumn,
  TableHeader,
  TableRow,
  Textarea,
  useDisclosure,
} from "@heroui/react";
import {
  Plus,
  Magnifier,
  Pencil,
  TrashBin,
  CloudArrowUpIn,
  ArrowDownToLine,
  CircleCheck,
  Archive,
} from "@gravity-ui/icons";
import {
  doc,
  setDoc,
  deleteDoc,
  updateDoc,
  serverTimestamp,
  writeBatch,
} from "firebase/firestore";
import { httpsCallable } from "firebase/functions";
import { db, functions, writeAuditLog } from "@/lib/firebase";
import {
  GRAMMATICAL_CATEGORIES,
  entriesToCsv,
  isIncompleteDefinition,
  isMissingTranslation,
  mapPosToAllLanguages,
  parseCsvRecords,
} from "@/lib/grammar";

const EMPTY_ENTRY = {
  id: "",
  englishWord: "",
  banglaWord: "",
  arabicWord: "",
  urduWord: "",
  englishIpa: "",
  banglaTranslit: "",
  arabicTranslit: "",
  urduTranslit: "",
  partOfSpeech: "Noun",
  posBangla: "বিশেষ্য",
  posArabic: "اسم",
  posUrdu: "اسم",
  englishDefinition: "",
  banglaDefinition: "",
  arabicDefinition: "",
  urduDefinition: "",
  exampleEnglish: "",
  exampleBangla: "",
  exampleArabic: "",
  exampleUrdu: "",
  synonymsCsv: "",
  antonymsCsv: "",
  relatedWordsCsv: "",
  arabicRoot: "",
  arabicGender: "",
  urduGender: "",
  pluralForm: "",
  singularForm: "",
  etymology: "",
  grammarNote: "",
  audioUrl: "",
  category: "General",
  difficulty: "Beginner",
  packId: "cloud_published",
  status: "draft",
  sensesJson: "",
};

export function DictionaryTab({ entries, user, canEdit, offlinePacks }) {
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("all");
  const [posFilter, setPosFilter] = useState("all");
  const [qualityFilter, setQualityFilter] = useState("all");
  const [editing, setEditing] = useState(EMPTY_ENTRY);
  const [bulkText, setBulkText] = useState("");
  const [saving, setSaving] = useState(false);
  const [feedback, setFeedback] = useState("");

  const editorModal = useDisclosure();
  const bulkModal = useDisclosure();

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return entries.filter((e) => {
      if (statusFilter !== "all" && e.status !== statusFilter) return false;
      if (
        posFilter !== "all" &&
        !String(e.partOfSpeech || "")
          .toLowerCase()
          .includes(posFilter.toLowerCase())
      ) {
        return false;
      }
      if (qualityFilter === "missing_translation" && !isMissingTranslation(e))
        return false;
      if (
        qualityFilter === "incomplete_definition" &&
        !isIncompleteDefinition(e)
      )
        return false;
      if (!q) return true;
      return (
        (e.englishWord || "").toLowerCase().includes(q) ||
        (e.banglaWord || "").toLowerCase().includes(q) ||
        (e.arabicWord || "").toLowerCase().includes(q) ||
        (e.urduWord || "").toLowerCase().includes(q) ||
        (e.category || "").toLowerCase().includes(q)
      );
    });
  }, [entries, search, statusFilter, posFilter, qualityFilter]);

  function openNew() {
    setEditing({ ...EMPTY_ENTRY });
    editorModal.onOpen();
  }

  function openEdit(item) {
    setEditing({ ...EMPTY_ENTRY, ...item, id: item.id });
    editorModal.onOpen();
  }

  function handlePosSelect(posKey) {
    const mapped = mapPosToAllLanguages(posKey);
    setEditing((prev) => ({ ...prev, ...mapped }));
  }

  async function saveEntry() {
    if (!canEdit || !db || !editing.englishWord.trim()) return;
    setSaving(true);
    setFeedback("");
    try {
      const slug =
        editing.id?.trim() ||
        `${editing.englishWord
          .trim()
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, "_")}_${editing.partOfSpeech
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, "_")}`.slice(0, 100);
      const isNew = !editing.id;
      const payload = {
        entryId: slug,
        englishWord: editing.englishWord.trim(),
        banglaWord: editing.banglaWord.trim(),
        arabicWord: editing.arabicWord.trim(),
        urduWord: editing.urduWord.trim(),
        englishIpa: editing.englishIpa.trim(),
        banglaTranslit: editing.banglaTranslit.trim(),
        arabicTranslit: editing.arabicTranslit.trim(),
        urduTranslit: editing.urduTranslit.trim(),
        partOfSpeech: editing.partOfSpeech.trim() || "Noun",
        posBangla: editing.posBangla.trim(),
        posArabic: editing.posArabic.trim(),
        posUrdu: editing.posUrdu.trim(),
        englishDefinition: editing.englishDefinition.trim(),
        banglaDefinition: editing.banglaDefinition.trim(),
        arabicDefinition: editing.arabicDefinition.trim(),
        urduDefinition: editing.urduDefinition.trim(),
        exampleEnglish: editing.exampleEnglish.trim(),
        exampleBangla: editing.exampleBangla.trim(),
        exampleArabic: editing.exampleArabic.trim(),
        exampleUrdu: editing.exampleUrdu.trim(),
        synonymsCsv: editing.synonymsCsv.trim(),
        antonymsCsv: editing.antonymsCsv.trim(),
        relatedWordsCsv: editing.relatedWordsCsv.trim(),
        arabicRoot: editing.arabicRoot.trim(),
        arabicGender: editing.arabicGender.trim(),
        urduGender: editing.urduGender.trim(),
        pluralForm: editing.pluralForm.trim(),
        singularForm: editing.singularForm.trim(),
        etymology: editing.etymology.trim(),
        grammarNote: editing.grammarNote.trim(),
        audioUrl: editing.audioUrl.trim(),
        category: editing.category.trim() || "General",
        difficulty: editing.difficulty || "Beginner",
        packId: editing.packId || "cloud_published",
        status: editing.status || "draft",
        sensesJson: editing.sensesJson || "",
        isVerified: editing.status === "published",
        version: Number(editing.version || 1) + (isNew ? 0 : 1),
        updatedBy: user.uid,
        updatedAt: serverTimestamp(),
      };
      await setDoc(doc(db, "dictionary_entries", slug), payload, { merge: true });
      await writeAuditLog(
        user,
        isNew ? "CREATE_DICTIONARY_ENTRY" : "UPDATE_DICTIONARY_ENTRY",
        "dictionary_entries",
        slug,
        { status: payload.status, englishWord: payload.englishWord }
      );
      setFeedback(`Saved "${payload.englishWord}" (${payload.status}).`);
      editorModal.onClose();
    } catch (err) {
      setFeedback(`Error: ${err?.message || "Unable to save entry"}`);
    } finally {
      setSaving(false);
    }
  }

  async function setEntryStatus(entry, nextStatus) {
    if (!canEdit || !db) return;
    await updateDoc(doc(db, "dictionary_entries", entry.id), {
      status: nextStatus,
      isVerified: nextStatus === "published",
      updatedAt: serverTimestamp(),
    });
    await writeAuditLog(
      user,
      `SET_ENTRY_STATUS_${nextStatus.toUpperCase()}`,
      "dictionary_entries",
      entry.id,
      { englishWord: entry.englishWord }
    );
    setFeedback(`Marked "${entry.englishWord}" as ${nextStatus}.`);
  }

  async function removeEntry(entry) {
    if (!canEdit || !db) return;
    await deleteDoc(doc(db, "dictionary_entries", entry.id));
    await writeAuditLog(
      user,
      "DELETE_DICTIONARY_ENTRY",
      "dictionary_entries",
      entry.id,
      { englishWord: entry.englishWord }
    );
    setFeedback(`Deleted "${entry.englishWord}".`);
  }

  async function handleBulkImport() {
    if (!canEdit || !bulkText.trim()) return;
    setSaving(true);
    setFeedback("");
    try {
      let parsed = [];
      const trimmed = bulkText.trim();
      if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
        const json = JSON.parse(trimmed);
        parsed = Array.isArray(json) ? json : [json];
      } else {
        parsed = parseCsvRecords(trimmed);
      }
      if (!parsed.length) {
        setFeedback("No valid CSV or JSON entries found.");
        setSaving(false);
        return;
      }

      if (functions) {
        try {
          const fn = httpsCallable(functions, "bulkImportDictionary");
          const res = await fn({ entries: parsed.slice(0, 250) });
          setFeedback(`Bulk imported ${res.data?.importedCount || parsed.length} entries via Cloud Functions.`);
          bulkModal.onClose();
          setBulkText("");
          return;
        } catch {
          // Fallback to direct Firestore batch if Cloud Function isn't deployed yet
        }
      }

      const batch = writeBatch(db);
      let count = 0;
      parsed.slice(0, 250).forEach((item) => {
        if (!item.englishWord) return;
        const pos = mapPosToAllLanguages(item.partOfSpeech || "Noun");
        const docId = (
          item.entryId ||
          item.id ||
          `${item.englishWord.toLowerCase().replace(/[^a-z0-9]+/g, "_")}_${pos.partOfSpeech
            .toLowerCase()
            .replace(/[^a-z0-9]+/g, "_")}`
        ).slice(0, 100);
        batch.set(
          doc(db, "dictionary_entries", docId),
          {
            ...EMPTY_ENTRY,
            ...pos,
            ...item,
            entryId: docId,
            status: ["draft", "published", "archived"].includes(item.status)
              ? item.status
              : "draft",
            updatedBy: user.uid,
            updatedAt: serverTimestamp(),
          },
          { merge: true }
        );
        count++;
      });
      await batch.commit();
      await writeAuditLog(user, "BULK_IMPORT_DICTIONARY", "dictionary_entries", "batch", {
        importedCount: count,
      });
      setFeedback(`Imported ${count} entries.`);
      bulkModal.onClose();
      setBulkText("");
    } catch (err) {
      setFeedback(`Bulk import failed: ${err?.message}`);
    } finally {
      setSaving(false);
    }
  }

  function handleExportCsv() {
    const csv = entriesToCsv(filtered);
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `4lang_dictionary_${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">
            Multilingual Dictionary Manager
          </h2>
          <p className="text-sm text-slate-500">
            Manage English, Bangla (বাংলা), Arabic (العربية), Urdu (اردو),
            4-language grammatical categories, and publication state.
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Button
            size="sm"
            variant="flat"
            startContent={<ArrowDownToLine className="w-4 h-4" />}
            onPress={handleExportCsv}
          >
            Export CSV
          </Button>
          {canEdit && (
            <>
              <Button
                size="sm"
                variant="flat"
                color="secondary"
                startContent={<CloudArrowUpIn className="w-4 h-4" />}
                onPress={bulkModal.onOpen}
              >
                Bulk Import
              </Button>
              <Button
                size="sm"
                color="success"
                className="text-white font-semibold"
                startContent={<Plus className="w-4 h-4" />}
                onPress={openNew}
              >
                Add Word
              </Button>
            </>
          )}
        </div>
      </div>

      {feedback && (
        <div className="px-3 py-2 rounded-lg bg-emerald-50 border border-emerald-200 text-xs text-emerald-800">
          {feedback}
        </div>
      )}

      <Card className="border border-slate-200 shadow-xs">
        <CardBody className="grid grid-cols-1 md:grid-cols-4 gap-3">
          <Input
            size="sm"
            placeholder="Search Bangla, English, Arabic, Urdu..."
            value={search}
            onValueChange={setSearch}
            startContent={<Magnifier className="w-4 h-4 text-slate-400" />}
          />
          <Select
            size="sm"
            label="Status"
            selectedKeys={[statusFilter]}
            onChange={(e) => setStatusFilter(e.target.value || "all")}
          >
            <SelectItem key="all">All Statuses</SelectItem>
            <SelectItem key="published">Published</SelectItem>
            <SelectItem key="draft">Draft</SelectItem>
            <SelectItem key="ai_pending">AI Review Queue</SelectItem>
            <SelectItem key="archived">Archived</SelectItem>
          </Select>
          <Select
            size="sm"
            label="Grammar POS"
            selectedKeys={[posFilter]}
            onChange={(e) => setPosFilter(e.target.value || "all")}
          >
            <SelectItem key="all">All Categories</SelectItem>
            {GRAMMATICAL_CATEGORIES.map((c) => (
              <SelectItem key={c.en}>
                {c.en} • {c.bn} • {c.ar}
              </SelectItem>
            ))}
          </Select>
          <Select
            size="sm"
            label="Quality Filter"
            selectedKeys={[qualityFilter]}
            onChange={(e) => setQualityFilter(e.target.value || "all")}
          >
            <SelectItem key="all">All Entries</SelectItem>
            <SelectItem key="missing_translation">
              Missing Translation
            </SelectItem>
            <SelectItem key="incomplete_definition">
              Incomplete Definition
            </SelectItem>
          </Select>
        </CardBody>
      </Card>

      <Card className="border border-slate-200 shadow-xs">
        <CardBody className="p-0 overflow-x-auto">
          <Table aria-label="Dictionary entries" removeWrapper>
            <TableHeader>
              <TableColumn>ENGLISH / IPA</TableColumn>
              <TableColumn>BANGLA (বাংলা)</TableColumn>
              <TableColumn>ARABIC (العربية)</TableColumn>
              <TableColumn>URDU (اردو)</TableColumn>
              <TableColumn>POS (4-LANG)</TableColumn>
              <TableColumn>STATUS</TableColumn>
              <TableColumn>ACTIONS</TableColumn>
            </TableHeader>
            <TableBody emptyContent="No dictionary entries match your filter.">
              {filtered.map((entry) => (
                <TableRow key={entry.id}>
                  <TableCell>
                    <div className="font-bold text-slate-900">
                      {entry.englishWord}
                    </div>
                    <div className="text-xs text-slate-400">
                      {entry.englishIpa || "—"} • {entry.category || "General"}
                    </div>
                  </TableCell>
                  <TableCell className="font-bn">
                    {entry.banglaWord || (
                      <span className="text-rose-500 text-xs">Missing</span>
                    )}
                  </TableCell>
                  <TableCell className="font-ar">
                    {entry.arabicWord || (
                      <span className="text-rose-500 text-xs">Missing</span>
                    )}
                  </TableCell>
                  <TableCell className="font-ur">
                    {entry.urduWord || (
                      <span className="text-rose-500 text-xs">Missing</span>
                    )}
                  </TableCell>
                  <TableCell>
                    <div className="text-xs font-medium text-slate-700">
                      {entry.partOfSpeech}
                    </div>
                    <div className="text-[11px] text-slate-400">
                      {entry.posBangla || ""} {entry.posArabic || ""}
                    </div>
                  </TableCell>
                  <TableCell>
                    <Chip
                      size="sm"
                      variant="flat"
                      color={
                        entry.status === "published"
                          ? "success"
                          : entry.status === "ai_pending"
                          ? "warning"
                          : entry.status === "archived"
                          ? "default"
                          : "primary"
                      }
                    >
                      {entry.status || "draft"}
                    </Chip>
                  </TableCell>
                  <TableCell>
                    <div className="flex items-center gap-1">
                      {canEdit && (
                        <>
                          <Button
                            isIconOnly
                            size="sm"
                            variant="light"
                            aria-label="Edit word"
                            onPress={() => openEdit(entry)}
                          >
                            <Pencil className="w-4 h-4" />
                          </Button>
                          {entry.status !== "published" ? (
                            <Button
                              isIconOnly
                              size="sm"
                              variant="light"
                              color="success"
                              aria-label="Publish word"
                              onPress={() => setEntryStatus(entry, "published")}
                            >
                              <CircleCheck className="w-4 h-4" />
                            </Button>
                          ) : (
                            <Button
                              isIconOnly
                              size="sm"
                              variant="light"
                              color="warning"
                              aria-label="Archive word"
                              onPress={() => setEntryStatus(entry, "archived")}
                            >
                              <Archive className="w-4 h-4" />
                            </Button>
                          )}
                          <Button
                            isIconOnly
                            size="sm"
                            variant="light"
                            color="danger"
                            aria-label="Delete word"
                            onPress={() => removeEntry(entry)}
                          >
                            <TrashBin className="w-4 h-4" />
                          </Button>
                        </>
                      )}
                    </div>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardBody>
      </Card>

      {/* Word CRUD Modal */}
      <Modal
        isOpen={editorModal.isOpen}
        onOpenChange={editorModal.onOpenChange}
        size="4xl"
        scrollBehavior="inside"
      >
        <ModalContent>
          <ModalHeader>
            {editing.id ? `Edit Word: ${editing.englishWord}` : "Add New 4-Language Word"}
          </ModalHeader>
          <ModalBody className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
              <Input
                label="English Word *"
                value={editing.englishWord}
                onValueChange={(v) => setEditing({ ...editing, englishWord: v })}
              />
              <Input
                label="Bangla (বাংলা)"
                className="font-bn"
                value={editing.banglaWord}
                onValueChange={(v) => setEditing({ ...editing, banglaWord: v })}
              />
              <Input
                label="Arabic (العربية)"
                className="font-ar"
                value={editing.arabicWord}
                onValueChange={(v) => setEditing({ ...editing, arabicWord: v })}
              />
              <Input
                label="Urdu (اردو)"
                className="font-ur"
                value={editing.urduWord}
                onValueChange={(v) => setEditing({ ...editing, urduWord: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
              <Input
                label="English IPA"
                value={editing.englishIpa}
                onValueChange={(v) => setEditing({ ...editing, englishIpa: v })}
              />
              <Input
                label="Bangla Translit"
                value={editing.banglaTranslit}
                onValueChange={(v) => setEditing({ ...editing, banglaTranslit: v })}
              />
              <Input
                label="Arabic Translit"
                value={editing.arabicTranslit}
                onValueChange={(v) => setEditing({ ...editing, arabicTranslit: v })}
              />
              <Input
                label="Urdu Translit"
                value={editing.urduTranslit}
                onValueChange={(v) => setEditing({ ...editing, urduTranslit: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
              <Select
                label="Grammatical Category"
                selectedKeys={[
                  GRAMMATICAL_CATEGORIES.find(
                    (c) => c.en.toLowerCase() === editing.partOfSpeech.toLowerCase()
                  )?.key || "Noun",
                ]}
                onChange={(e) => handlePosSelect(e.target.value)}
              >
                {GRAMMATICAL_CATEGORIES.map((c) => (
                  <SelectItem key={c.key}>{c.en}</SelectItem>
                ))}
              </Select>
              <Input
                label="POS Bangla"
                value={editing.posBangla}
                onValueChange={(v) => setEditing({ ...editing, posBangla: v })}
              />
              <Input
                label="POS Arabic"
                value={editing.posArabic}
                onValueChange={(v) => setEditing({ ...editing, posArabic: v })}
              />
              <Input
                label="POS Urdu"
                value={editing.posUrdu}
                onValueChange={(v) => setEditing({ ...editing, posUrdu: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <Textarea
                label="English Definition"
                value={editing.englishDefinition}
                onValueChange={(v) => setEditing({ ...editing, englishDefinition: v })}
              />
              <Textarea
                label="Bangla Definition"
                value={editing.banglaDefinition}
                onValueChange={(v) => setEditing({ ...editing, banglaDefinition: v })}
              />
              <Textarea
                label="Arabic Definition"
                value={editing.arabicDefinition}
                onValueChange={(v) => setEditing({ ...editing, arabicDefinition: v })}
              />
              <Textarea
                label="Urdu Definition"
                value={editing.urduDefinition}
                onValueChange={(v) => setEditing({ ...editing, urduDefinition: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <Input
                label="English Example"
                value={editing.exampleEnglish}
                onValueChange={(v) => setEditing({ ...editing, exampleEnglish: v })}
              />
              <Input
                label="Bangla Example"
                value={editing.exampleBangla}
                onValueChange={(v) => setEditing({ ...editing, exampleBangla: v })}
              />
              <Input
                label="Arabic Example"
                value={editing.exampleArabic}
                onValueChange={(v) => setEditing({ ...editing, exampleArabic: v })}
              />
              <Input
                label="Urdu Example"
                value={editing.exampleUrdu}
                onValueChange={(v) => setEditing({ ...editing, exampleUrdu: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
              <Input
                label="Arabic Root (e.g. ك-ت-ب)"
                value={editing.arabicRoot}
                onValueChange={(v) => setEditing({ ...editing, arabicRoot: v })}
              />
              <Input
                label="Arabic Gender"
                value={editing.arabicGender}
                onValueChange={(v) => setEditing({ ...editing, arabicGender: v })}
              />
              <Input
                label="Urdu Gender"
                value={editing.urduGender}
                onValueChange={(v) => setEditing({ ...editing, urduGender: v })}
              />
              <Input
                label="Plural / Singular"
                value={editing.pluralForm}
                onValueChange={(v) => setEditing({ ...editing, pluralForm: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              <Input
                label="Synonyms CSV"
                value={editing.synonymsCsv}
                onValueChange={(v) => setEditing({ ...editing, synonymsCsv: v })}
              />
              <Input
                label="Antonyms CSV"
                value={editing.antonymsCsv}
                onValueChange={(v) => setEditing({ ...editing, antonymsCsv: v })}
              />
              <Input
                label="Audio Pronunciation URL"
                value={editing.audioUrl}
                onValueChange={(v) => setEditing({ ...editing, audioUrl: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <Textarea
                label="Etymology"
                value={editing.etymology}
                onValueChange={(v) => setEditing({ ...editing, etymology: v })}
              />
              <Textarea
                label="Grammar Usage Note"
                value={editing.grammarNote}
                onValueChange={(v) => setEditing({ ...editing, grammarNote: v })}
              />
            </div>

            <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
              <Input
                label="Category"
                value={editing.category}
                onValueChange={(v) => setEditing({ ...editing, category: v })}
              />
              <Select
                label="Difficulty"
                selectedKeys={[editing.difficulty]}
                onChange={(e) => setEditing({ ...editing, difficulty: e.target.value })}
              >
                <SelectItem key="Beginner">Beginner</SelectItem>
                <SelectItem key="Intermediate">Intermediate</SelectItem>
                <SelectItem key="Advanced">Advanced</SelectItem>
              </Select>
              <Select
                label="Offline Pack Target"
                selectedKeys={[editing.packId || "cloud_published"]}
                onChange={(e) => setEditing({ ...editing, packId: e.target.value })}
              >
                <SelectItem key="cloud_published">Cloud Published</SelectItem>
                <SelectItem key="en_bn">English-Bangla Pack</SelectItem>
                <SelectItem key="ar_bn">Arabic-Bangla Pack</SelectItem>
                <SelectItem key="ur_en">Urdu-English Pack</SelectItem>
                {offlinePacks.map((p) => (
                  <SelectItem key={p.packId || p.id}>
                    {p.title || p.packId}
                  </SelectItem>
                ))}
              </Select>
              <Select
                label="Publication Status"
                selectedKeys={[editing.status]}
                onChange={(e) => setEditing({ ...editing, status: e.target.value })}
              >
                <SelectItem key="draft">Draft</SelectItem>
                <SelectItem key="published">Published (Live in App)</SelectItem>
                <SelectItem key="ai_pending">AI Review Queue</SelectItem>
                <SelectItem key="archived">Archived</SelectItem>
              </Select>
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="flat" onPress={editorModal.onClose}>
              Cancel
            </Button>
            <Button
              color="success"
              className="text-white font-semibold"
              isLoading={saving}
              onPress={saveEntry}
            >
              Save Word
            </Button>
          </ModalFooter>
        </ModalContent>
      </Modal>

      {/* Bulk Import Modal */}
      <Modal isOpen={bulkModal.isOpen} onOpenChange={bulkModal.onOpenChange} size="3xl">
        <ModalContent>
          <ModalHeader>Bulk Import Dictionary Entries (CSV or JSON)</ModalHeader>
          <ModalBody className="space-y-3">
            <p className="text-xs text-slate-500">
              Paste JSON array or CSV with header columns:{" "}
              <code>
                englishWord,banglaWord,arabicWord,urduWord,partOfSpeech,englishDefinition,category,status
              </code>
            </p>
            <Textarea
              minRows={10}
              placeholder='[{"englishWord":"River","banglaWord":"নদী","arabicWord":"نهر","urduWord":"دریا","partOfSpeech":"Noun","englishDefinition":"A large natural stream of water.","status":"published"}]'
              value={bulkText}
              onValueChange={setBulkText}
            />
          </ModalBody>
          <ModalFooter>
            <Button variant="flat" onPress={bulkModal.onClose}>
              Cancel
            </Button>
            <Button color="primary" isLoading={saving} onPress={handleBulkImport}>
              Import Up to 250 Words
            </Button>
          </ModalFooter>
        </ModalContent>
      </Modal>
    </div>
  );
}
