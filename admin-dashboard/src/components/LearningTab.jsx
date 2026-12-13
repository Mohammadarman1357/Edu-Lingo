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
import { Plus, Pencil, TrashBin, CircleCheck, Archive } from "@gravity-ui/icons";
import { doc, setDoc, deleteDoc, updateDoc, serverTimestamp } from "firebase/firestore";
import { db, writeAuditLog } from "@/lib/firebase";

const EMPTY_CONTENT = {
  id: "",
  contentType: "lesson",
  worldId: "world_1",
  unitId: "unit_1",
  orderIndex: 1,
  title: "",
  subtitle: "",
  categoriesCsv: "Greetings",
  difficulty: "Beginner",
  xpReward: 15,
  exerciseTypesCsv: "TRANSLATION,MULTIPLE_CHOICE,WORD_MATCHING,LISTENING",
  status: "draft",
};

export function LearningTab({ items, user, canEdit }) {
  const [filterType, setFilterType] = useState("all");
  const [editing, setEditing] = useState(EMPTY_CONTENT);
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState("");
  const modal = useDisclosure();

  const filtered = useMemo(() => {
    return [...items]
      .filter((i) => filterType === "all" || i.contentType === filterType)
      .sort((a, b) => Number(a.orderIndex || 0) - Number(b.orderIndex || 0));
  }, [items, filterType]);

  async function handleSave() {
    if (!canEdit || !db || !editing.title.trim()) return;
    setSaving(true);
    setMsg("");
    try {
      const id =
        editing.id ||
        `${editing.contentType}_${editing.title
          .toLowerCase()
          .replace(/[^a-z0-9]+/g, "_")}_${Date.now().toString().slice(-4)}`.slice(0, 96);
      await setDoc(
        doc(db, "learning_content", id),
        {
          contentId: id,
          contentType: editing.contentType,
          worldId: editing.worldId.trim() || "world_1",
          unitId: editing.unitId.trim() || "unit_1",
          orderIndex: Number(editing.orderIndex || 1),
          title: editing.title.trim(),
          subtitle: editing.subtitle.trim(),
          categoriesCsv: editing.categoriesCsv.trim(),
          difficulty: editing.difficulty,
          xpReward: Number(editing.xpReward || 15),
          exerciseTypesCsv: editing.exerciseTypesCsv.trim(),
          status: editing.status,
          updatedBy: user.uid,
          updatedAt: serverTimestamp(),
        },
        { merge: true }
      );
      await writeAuditLog(
        user,
        editing.id ? "UPDATE_LEARNING_CONTENT" : "CREATE_LEARNING_CONTENT",
        "learning_content",
        id,
        { title: editing.title, status: editing.status }
      );
      setMsg(`Saved "${editing.title}" (${editing.status}).`);
      modal.onClose();
    } catch (err) {
      setMsg(`Error: ${err?.message}`);
    } finally {
      setSaving(false);
    }
  }

  async function toggleStatus(item, status) {
    if (!canEdit || !db) return;
    await updateDoc(doc(db, "learning_content", item.id), {
      status,
      updatedAt: serverTimestamp(),
    });
    await writeAuditLog(user, `SET_CONTENT_${status.toUpperCase()}`, "learning_content", item.id, {
      title: item.title,
    });
  }

  async function removeItem(item) {
    if (!canEdit || !db) return;
    await deleteDoc(doc(db, "learning_content", item.id));
    await writeAuditLog(user, "DELETE_LEARNING_CONTENT", "learning_content", item.id, {
      title: item.title,
    });
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">
            Learning Path & Curriculum Manager
          </h2>
          <p className="text-sm text-slate-500">
            Configure Worlds, Units, Lessons, Exercises, XP weights, ordering, and publication status.
          </p>
        </div>
        <div className="flex gap-2">
          <Select
            size="sm"
            selectedKeys={[filterType]}
            onChange={(e) => setFilterType(e.target.value || "all")}
            className="w-40"
            aria-label="Filter content type"
          >
            <SelectItem key="all">All Types</SelectItem>
            <SelectItem key="world">Worlds</SelectItem>
            <SelectItem key="unit">Units</SelectItem>
            <SelectItem key="lesson">Lessons</SelectItem>
            <SelectItem key="exercise">Exercises</SelectItem>
          </Select>
          {canEdit && (
            <Button
              size="sm"
              color="success"
              className="text-white font-semibold"
              startContent={<Plus className="w-4 h-4" />}
              onPress={() => {
                setEditing({ ...EMPTY_CONTENT });
                modal.onOpen();
              }}
            >
              Add Content
            </Button>
          )}
        </div>
      </div>

      {msg && (
        <div className="px-3 py-2 rounded-lg bg-emerald-50 border border-emerald-200 text-xs text-emerald-800">
          {msg}
        </div>
      )}

      <Card className="border border-slate-200 shadow-xs">
        <CardBody className="p-0 overflow-x-auto">
          <Table aria-label="Curriculum items" removeWrapper>
            <TableHeader>
              <TableColumn>ORDER</TableColumn>
              <TableColumn>TYPE</TableColumn>
              <TableColumn>TITLE & SUBTITLE</TableColumn>
              <TableColumn>WORLD / UNIT</TableColumn>
              <TableColumn>XP / LEVEL</TableColumn>
              <TableColumn>STATUS</TableColumn>
              <TableColumn>ACTIONS</TableColumn>
            </TableHeader>
            <TableBody emptyContent="No cloud curriculum modules yet. Click 'Add Content' to publish custom worlds/lessons.">
              {filtered.map((item) => (
                <TableRow key={item.id}>
                  <TableCell>#{item.orderIndex || 1}</TableCell>
                  <TableCell>
                    <Chip size="sm" variant="flat" color="secondary">
                      {item.contentType}
                    </Chip>
                  </TableCell>
                  <TableCell>
                    <div className="font-bold text-slate-900">{item.title}</div>
                    <div className="text-xs text-slate-400">{item.subtitle}</div>
                  </TableCell>
                  <TableCell className="text-xs text-slate-600">
                    {item.worldId} / {item.unitId}
                  </TableCell>
                  <TableCell className="text-xs">
                    +{item.xpReward || 15} XP • {item.difficulty}
                  </TableCell>
                  <TableCell>
                    <Chip
                      size="sm"
                      variant="flat"
                      color={item.status === "published" ? "success" : "primary"}
                    >
                      {item.status}
                    </Chip>
                  </TableCell>
                  <TableCell>
                    {canEdit && (
                      <div className="flex gap-1">
                        <Button
                          isIconOnly
                          size="sm"
                          variant="light"
                          aria-label="Edit content"
                          onPress={() => {
                            setEditing({ ...EMPTY_CONTENT, ...item, id: item.id });
                            modal.onOpen();
                          }}
                        >
                          <Pencil className="w-4 h-4" />
                        </Button>
                        <Button
                          isIconOnly
                          size="sm"
                          variant="light"
                          color="success"
                          aria-label="Publish content"
                          onPress={() =>
                            toggleStatus(
                              item,
                              item.status === "published" ? "archived" : "published"
                            )
                          }
                        >
                          {item.status === "published" ? (
                            <Archive className="w-4 h-4 text-amber-600" />
                          ) : (
                            <CircleCheck className="w-4 h-4" />
                          )}
                        </Button>
                        <Button
                          isIconOnly
                          size="sm"
                          variant="light"
                          color="danger"
                          aria-label="Delete content"
                          onPress={() => removeItem(item)}
                        >
                          <TrashBin className="w-4 h-4" />
                        </Button>
                      </div>
                    )}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardBody>
      </Card>

      <Modal isOpen={modal.isOpen} onOpenChange={modal.onOpenChange} size="2xl">
        <ModalContent>
          <ModalHeader>
            {editing.id ? `Edit ${editing.title}` : "Create Learning Content"}
          </ModalHeader>
          <ModalBody className="space-y-3">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              <Select
                label="Content Type"
                selectedKeys={[editing.contentType]}
                onChange={(e) => setEditing({ ...editing, contentType: e.target.value })}
              >
                <SelectItem key="world">World</SelectItem>
                <SelectItem key="unit">Unit</SelectItem>
                <SelectItem key="lesson">Lesson</SelectItem>
                <SelectItem key="exercise">Exercise</SelectItem>
              </Select>
              <Input
                label="World ID"
                value={editing.worldId}
                onValueChange={(v) => setEditing({ ...editing, worldId: v })}
              />
              <Input
                label="Unit ID"
                value={editing.unitId}
                onValueChange={(v) => setEditing({ ...editing, unitId: v })}
              />
            </div>
            <Input
              label="Title *"
              value={editing.title}
              onValueChange={(v) => setEditing({ ...editing, title: v })}
            />
            <Input
              label="Subtitle / Learning Objective"
              value={editing.subtitle}
              onValueChange={(v) => setEditing({ ...editing, subtitle: v })}
            />
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              <Input
                label="Order Index"
                type="number"
                value={String(editing.orderIndex)}
                onValueChange={(v) => setEditing({ ...editing, orderIndex: Number(v || 1) })}
              />
              <Input
                label="XP Reward"
                type="number"
                value={String(editing.xpReward)}
                onValueChange={(v) => setEditing({ ...editing, xpReward: Number(v || 15) })}
              />
              <Select
                label="Status"
                selectedKeys={[editing.status]}
                onChange={(e) => setEditing({ ...editing, status: e.target.value })}
              >
                <SelectItem key="draft">Draft</SelectItem>
                <SelectItem key="published">Published</SelectItem>
                <SelectItem key="archived">Archived</SelectItem>
              </Select>
            </div>
            <Textarea
              label="Exercise Types CSV"
              value={editing.exerciseTypesCsv}
              onValueChange={(v) => setEditing({ ...editing, exerciseTypesCsv: v })}
            />
          </ModalBody>
          <ModalFooter>
            <Button variant="flat" onPress={modal.onClose}>
              Cancel
            </Button>
            <Button color="success" className="text-white" isLoading={saving} onPress={handleSave}>
              Save Module
            </Button>
          </ModalFooter>
        </ModalContent>
      </Modal>
    </div>
  );
}
