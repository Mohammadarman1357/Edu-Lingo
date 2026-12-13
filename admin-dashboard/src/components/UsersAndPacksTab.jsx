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
  Tab,
  Table,
  TableBody,
  TableCell,
  TableColumn,
  TableHeader,
  TableRow,
  Tabs,
  useDisclosure,
} from "@heroui/react";
import {
  Magnifier,
  Plus,
  ShieldCheck,
  CircleCheck,
  Ban,
} from "@gravity-ui/icons";
import {
  doc,
  setDoc,
  updateDoc,
  collection,
  getDocs,
  serverTimestamp,
} from "firebase/firestore";
import { httpsCallable } from "firebase/functions";
import { db, functions, writeAuditLog } from "@/lib/firebase";
import { ROLES } from "@/lib/grammar";

const EMPTY_PACK = {
  packId: "",
  title: "",
  description: "",
  languageCode: "en",
  packType: "DICTIONARY",
  entryCount: 25,
  sizeMb: 1.5,
  version: 1,
  status: "published",
};

export function UsersAndPacksTab({
  users,
  adminRoles,
  wordReports,
  offlinePacks,
  auditLogs,
  currentUser,
  currentRole,
}) {
  const [subTab, setSubTab] = useState("users");
  const [userSearch, setUserSearch] = useState("");
  const [selectedUser, setSelectedUser] = useState(null);
  const [selectedUserSaved, setSelectedUserSaved] = useState([]);
  const [selectedUserLessons, setSelectedUserLessons] = useState([]);

  const [newAdmin, setNewAdmin] = useState({
    uid: "",
    email: "",
    displayName: "",
    role: "dictionary_editor",
  });
  const [editingPack, setEditingPack] = useState(EMPTY_PACK);
  const [msg, setMsg] = useState("");

  const userModal = useDisclosure();
  const packModal = useDisclosure();
  const roleModal = useDisclosure();

  const isSuperAdmin = currentRole === "super_admin";
  const canManageUsers = currentRole === "super_admin" || currentRole === "admin";
  const canManagePacks =
    currentRole === "super_admin" ||
    currentRole === "admin" ||
    currentRole === "content_manager";
  const canManageReports =
    currentRole === "super_admin" ||
    currentRole === "admin" ||
    currentRole === "dictionary_editor";

  const filteredUsers = useMemo(() => {
    const q = userSearch.trim().toLowerCase();
    return users.filter(
      (u) =>
        !q ||
        (u.displayName || "").toLowerCase().includes(q) ||
        (u.id || "").toLowerCase().includes(q)
    );
  }, [users, userSearch]);

  async function inspectUser(u) {
    setSelectedUser(u);
    userModal.onOpen();
    if (!db) return;
    try {
      const [savedSnap, progSnap] = await Promise.all([
        getDocs(collection(db, "users", u.id, "savedWords")),
        getDocs(collection(db, "users", u.id, "lessonProgress")),
      ]);
      setSelectedUserSaved(savedSnap.docs.map((d) => ({ id: d.id, ...d.data() })));
      setSelectedUserLessons(progSnap.docs.map((d) => ({ id: d.id, ...d.data() })));
    } catch {
      setSelectedUserSaved([]);
      setSelectedUserLessons([]);
    }
  }

  async function toggleSuspend(u) {
    if (!canManageUsers || !db) return;
    const nextSuspended = !u.suspended;
    try {
      if (functions) {
        try {
          const fn = httpsCallable(functions, "setUserSuspension");
          await fn({ targetUserId: u.id, suspended: nextSuspended });
          setMsg(`Updated ${u.displayName} suspension: ${nextSuspended}`);
          return;
        } catch {
          // Fallback to direct Firestore admin rule update
        }
      }
      await updateDoc(doc(db, "users", u.id), {
        suspended: nextSuspended,
        status: nextSuspended ? "suspended" : "active",
        updatedAt: serverTimestamp(),
      });
      await writeAuditLog(
        currentUser,
        nextSuspended ? "SUSPEND_USER" : "REACTIVATE_USER",
        "users",
        u.id,
        { displayName: u.displayName }
      );
      setMsg(`${u.displayName} is now ${nextSuspended ? "suspended" : "active"}.`);
    } catch (err) {
      setMsg(`Action failed: ${err?.message}`);
    }
  }

  async function assignRole() {
    if (!isSuperAdmin || !db || !newAdmin.uid.trim()) return;
    try {
      if (functions) {
        try {
          const fn = httpsCallable(functions, "setAdminRole");
          await fn({
            targetUid: newAdmin.uid.trim(),
            email: newAdmin.email.trim(),
            displayName: newAdmin.displayName.trim(),
            role: newAdmin.role,
            active: true,
          });
          setMsg(`Assigned ${newAdmin.role} via Cloud Functions.`);
          roleModal.onClose();
          return;
        } catch {
          // Fallback to Firestore admin_roles document
        }
      }
      await setDoc(doc(db, "admin_roles", newAdmin.uid.trim()), {
        uid: newAdmin.uid.trim(),
        email: newAdmin.email.trim(),
        displayName: newAdmin.displayName.trim() || "Team Admin",
        role: newAdmin.role,
        active: true,
        updatedAt: serverTimestamp(),
      });
      await writeAuditLog(
        currentUser,
        "ASSIGN_ADMIN_ROLE",
        "admin_roles",
        newAdmin.uid.trim(),
        { role: newAdmin.role }
      );
      setMsg(`Assigned ${newAdmin.role} role.`);
      roleModal.onClose();
    } catch (err) {
      setMsg(`Role update failed: ${err?.message}`);
    }
  }

  async function savePack() {
    if (!canManagePacks || !db || !editingPack.packId.trim()) return;
    const pid = editingPack.packId.trim();
    await setDoc(
      doc(db, "offline_packs", pid),
      {
        ...editingPack,
        packId: pid,
        entryCount: Number(editingPack.entryCount || 0),
        sizeMb: Number(editingPack.sizeMb || 1),
        version: Number(editingPack.version || 1),
        updatedBy: currentUser.uid,
        updatedAt: serverTimestamp(),
      },
      { merge: true }
    );
    await writeAuditLog(currentUser, "UPSERT_OFFLINE_PACK", "offline_packs", pid, {
      version: editingPack.version,
      status: editingPack.status,
    });
    setMsg(`Saved offline pack "${pid}" (v${editingPack.version}).`);
    packModal.onClose();
  }

  async function resolveReport(report, nextStatus) {
    if (!canManageReports || !db) return;
    await updateDoc(doc(db, "word_reports", report.id), {
      status: nextStatus,
      updatedAt: serverTimestamp(),
    });
    await writeAuditLog(currentUser, "RESOLVE_WORD_REPORT", "word_reports", report.id, {
      wordText: report.wordText,
      status: nextStatus,
    });
  }

  return (
    <div className="space-y-4">
      {msg && (
        <div className="px-3 py-2 rounded-lg bg-emerald-50 border border-emerald-200 text-xs text-emerald-800">
          {msg}
        </div>
      )}

      <Tabs
        selectedKey={subTab}
        onSelectionChange={(k) => setSubTab(String(k))}
        color="primary"
      >
        <Tab key="users" title={`Learners (${users.length})`} />
        <Tab key="reports" title={`Word Reports (${wordReports.length})`} />
        <Tab key="packs" title={`Offline Packs (${offlinePacks.length})`} />
        <Tab key="roles" title={`Admin Roles (${adminRoles.length})`} />
        <Tab key="logs" title={`Audit Logs (${auditLogs.length})`} />
      </Tabs>

      {subTab === "users" && (
        <div className="space-y-3">
          <Input
            size="sm"
            placeholder="Search learners by name or UID..."
            value={userSearch}
            onValueChange={setUserSearch}
            startContent={<Magnifier className="w-4 h-4 text-slate-400" />}
            className="max-w-md"
          />
          <Card className="border border-slate-200 shadow-xs">
            <CardBody className="p-0 overflow-x-auto">
              <Table aria-label="Users table" removeWrapper>
                <TableHeader>
                  <TableColumn>LEARNER</TableColumn>
                  <TableColumn>COURSE</TableColumn>
                  <TableColumn>XP / GEMS</TableColumn>
                  <TableColumn>STREAK</TableColumn>
                  <TableColumn>STATUS</TableColumn>
                  <TableColumn>ACTIONS</TableColumn>
                </TableHeader>
                <TableBody emptyContent="No signed-in learners found.">
                  {filteredUsers.map((u) => (
                    <TableRow key={u.id}>
                      <TableCell>
                        <div className="font-semibold">{u.displayName}</div>
                        <div className="text-xs text-slate-400">{u.id}</div>
                      </TableCell>
                      <TableCell>
                        {u.nativeLanguage} → {u.learningLanguage}
                      </TableCell>
                      <TableCell>
                        {u.totalXp || 0} XP • {u.gems || 0} Gems
                      </TableCell>
                      <TableCell>{u.currentStreak || 0} days</TableCell>
                      <TableCell>
                        <Chip
                          size="sm"
                          color={u.suspended ? "danger" : "success"}
                          variant="flat"
                        >
                          {u.suspended ? "Suspended" : "Active"}
                        </Chip>
                      </TableCell>
                      <TableCell>
                        <div className="flex gap-2">
                          <Button size="sm" variant="flat" onPress={() => inspectUser(u)}>
                            Inspect
                          </Button>
                          {canManageUsers && (
                            <Button
                              size="sm"
                              variant="flat"
                              color={u.suspended ? "success" : "danger"}
                              startContent={<Ban className="w-3.5 h-3.5" />}
                              onPress={() => toggleSuspend(u)}
                            >
                              {u.suspended ? "Reactivate" : "Suspend"}
                            </Button>
                          )}
                        </div>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardBody>
          </Card>
        </div>
      )}

      {subTab === "reports" && (
        <Card className="border border-slate-200 shadow-xs">
          <CardBody className="p-0 overflow-x-auto">
            <Table aria-label="Word reports" removeWrapper>
              <TableHeader>
                <TableColumn>WORD</TableColumn>
                <TableColumn>LANGUAGE</TableColumn>
                <TableColumn>ISSUE REASON</TableColumn>
                <TableColumn>STATUS</TableColumn>
                <TableColumn>ACTION</TableColumn>
              </TableHeader>
              <TableBody emptyContent="No missing-translation or correction reports yet.">
                {wordReports.map((r) => (
                  <TableRow key={r.id}>
                    <TableCell className="font-bold">{r.wordText}</TableCell>
                    <TableCell>{r.languageCode}</TableCell>
                    <TableCell className="text-sm">{r.reason}</TableCell>
                    <TableCell>
                      <Chip
                        size="sm"
                        color={r.status === "resolved" ? "success" : "warning"}
                        variant="flat"
                      >
                        {r.status}
                      </Chip>
                    </TableCell>
                    <TableCell>
                      {canManageReports && r.status !== "resolved" && (
                        <Button
                          size="sm"
                          color="success"
                          variant="flat"
                          startContent={<CircleCheck className="w-4 h-4" />}
                          onPress={() => resolveReport(r, "resolved")}
                        >
                          Mark Resolved
                        </Button>
                      )}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardBody>
        </Card>
      )}

      {subTab === "packs" && (
        <div className="space-y-3">
          {canManagePacks && (
            <Button
              size="sm"
              color="success"
              className="text-white"
              startContent={<Plus className="w-4 h-4" />}
              onPress={() => {
                setEditingPack({ ...EMPTY_PACK });
                packModal.onOpen();
              }}
            >
              Create / Publish Offline Pack
            </Button>
          )}
          <Card className="border border-slate-200 shadow-xs">
            <CardBody className="p-0 overflow-x-auto">
              <Table aria-label="Offline packs" removeWrapper>
                <TableHeader>
                  <TableColumn>PACK ID</TableColumn>
                  <TableColumn>TITLE</TableColumn>
                  <TableColumn>VERSION</TableColumn>
                  <TableColumn>SIZE / WORDS</TableColumn>
                  <TableColumn>STATUS</TableColumn>
                  <TableColumn>ACTION</TableColumn>
                </TableHeader>
                <TableBody emptyContent="No cloud offline pack manifests published yet.">
                  {offlinePacks.map((p) => (
                    <TableRow key={p.id}>
                      <TableCell className="font-mono text-xs">{p.packId || p.id}</TableCell>
                      <TableCell>
                        <div className="font-semibold">{p.title}</div>
                        <div className="text-xs text-slate-400">{p.description}</div>
                      </TableCell>
                      <TableCell>v{p.version || 1}</TableCell>
                      <TableCell>
                        {p.sizeMb || 1} MB • {p.entryCount || 0} entries
                      </TableCell>
                      <TableCell>
                        <Chip
                          size="sm"
                          color={p.status === "published" ? "success" : "default"}
                          variant="flat"
                        >
                          {p.status}
                        </Chip>
                      </TableCell>
                      <TableCell>
                        {canManagePacks && (
                          <Button
                            size="sm"
                            variant="flat"
                            onPress={() => {
                              setEditingPack({ ...EMPTY_PACK, ...p, packId: p.packId || p.id });
                              packModal.onOpen();
                            }}
                          >
                            Edit / Bump Version
                          </Button>
                        )}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardBody>
          </Card>
        </div>
      )}

      {subTab === "roles" && (
        <div className="space-y-3">
          {isSuperAdmin && (
            <Button
              size="sm"
              color="primary"
              startContent={<ShieldCheck className="w-4 h-4" />}
              onPress={roleModal.onOpen}
            >
              Assign Admin Role
            </Button>
          )}
          <Card className="border border-slate-200 shadow-xs">
            <CardBody className="p-0 overflow-x-auto">
              <Table aria-label="Admin RBAC roles" removeWrapper>
                <TableHeader>
                  <TableColumn>ADMIN</TableColumn>
                  <TableColumn>EMAIL</TableColumn>
                  <TableColumn>ROLE</TableColumn>
                  <TableColumn>STATE</TableColumn>
                </TableHeader>
                <TableBody emptyContent="No admin roles found.">
                  {adminRoles.map((r) => (
                    <TableRow key={r.id}>
                      <TableCell className="font-semibold">
                        {r.displayName || r.uid}
                      </TableCell>
                      <TableCell>{r.email}</TableCell>
                      <TableCell>
                        <Chip size="sm" color="secondary" variant="flat">
                          {r.role}
                        </Chip>
                      </TableCell>
                      <TableCell>
                        <Chip size="sm" color={r.active ? "success" : "danger"} variant="flat">
                          {r.active ? "Active" : "Inactive"}
                        </Chip>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardBody>
          </Card>
        </div>
      )}

      {subTab === "logs" && (
        <Card className="border border-slate-200 shadow-xs">
          <CardBody className="p-0 overflow-x-auto">
            <Table aria-label="Immutable audit logs" removeWrapper>
              <TableHeader>
                <TableColumn>ACTION</TableColumn>
                <TableColumn>ACTOR</TableColumn>
                <TableColumn>TARGET</TableColumn>
                <TableColumn>DETAILS</TableColumn>
              </TableHeader>
              <TableBody emptyContent="No audit log events recorded yet.">
                {auditLogs.map((log) => (
                  <TableRow key={log.id}>
                    <TableCell className="font-mono text-xs font-bold text-slate-800">
                      {log.action}
                    </TableCell>
                    <TableCell className="text-xs">{log.actorEmail || log.actorUid}</TableCell>
                    <TableCell className="text-xs font-mono">
                      {log.targetCollection}/{log.targetId}
                    </TableCell>
                    <TableCell className="text-xs text-slate-500">
                      {JSON.stringify(log.details || {})}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardBody>
        </Card>
      )}

      {/* User Inspector Modal */}
      <Modal isOpen={userModal.isOpen} onOpenChange={userModal.onOpenChange} size="2xl">
        <ModalContent>
          <ModalHeader>Learner Details: {selectedUser?.displayName}</ModalHeader>
          <ModalBody className="space-y-3 text-sm">
            <div className="grid grid-cols-2 gap-2 p-3 bg-slate-50 rounded-lg">
              <div>Course: {selectedUser?.nativeLanguage} → {selectedUser?.learningLanguage}</div>
              <div>Total XP: {selectedUser?.totalXp || 0}</div>
              <div>Saved Words: {selectedUserSaved.length}</div>
              <div>Synced Lessons: {selectedUserLessons.length}</div>
            </div>
            <p className="font-semibold">Recent Saved Words</p>
            <div className="max-h-40 overflow-y-auto space-y-1">
              {selectedUserSaved.length === 0 ? (
                <p className="text-xs text-slate-400">No saved words synced.</p>
              ) : (
                selectedUserSaved.map((w) => (
                  <div key={w.id} className="flex justify-between text-xs border-b py-1">
                    <span className="font-semibold">{w.englishWord}</span>
                    <span className="text-slate-500">{w.collectionName}</span>
                  </div>
                ))
              )}
            </div>
          </ModalBody>
          <ModalFooter>
            <Button onPress={userModal.onClose}>Close</Button>
          </ModalFooter>
        </ModalContent>
      </Modal>

      {/* Pack Editor Modal */}
      <Modal isOpen={packModal.isOpen} onOpenChange={packModal.onOpenChange}>
        <ModalContent>
          <ModalHeader>Manage Offline Dictionary / Lesson Pack</ModalHeader>
          <ModalBody className="space-y-3">
            <Input
              label="Pack ID (e.g. ar_bn)"
              value={editingPack.packId}
              onValueChange={(v) => setEditingPack({ ...editingPack, packId: v })}
            />
            <Input
              label="Title"
              value={editingPack.title}
              onValueChange={(v) => setEditingPack({ ...editingPack, title: v })}
            />
            <Input
              label="Description"
              value={editingPack.description}
              onValueChange={(v) => setEditingPack({ ...editingPack, description: v })}
            />
            <div className="grid grid-cols-3 gap-2">
              <Input
                label="Version"
                type="number"
                value={String(editingPack.version)}
                onValueChange={(v) => setEditingPack({ ...editingPack, version: Number(v || 1) })}
              />
              <Input
                label="Entry Count"
                type="number"
                value={String(editingPack.entryCount)}
                onValueChange={(v) => setEditingPack({ ...editingPack, entryCount: Number(v || 0) })}
              />
              <Input
                label="Size (MB)"
                type="number"
                value={String(editingPack.sizeMb)}
                onValueChange={(v) => setEditingPack({ ...editingPack, sizeMb: Number(v || 1) })}
              />
            </div>
            <Select
              label="Status"
              selectedKeys={[editingPack.status]}
              onChange={(e) => setEditingPack({ ...editingPack, status: e.target.value })}
            >
              <SelectItem key="draft">Draft</SelectItem>
              <SelectItem key="published">Published</SelectItem>
              <SelectItem key="retired">Retired</SelectItem>
            </Select>
          </ModalBody>
          <ModalFooter>
            <Button variant="flat" onPress={packModal.onClose}>Cancel</Button>
            <Button color="success" className="text-white" onPress={savePack}>Save Pack</Button>
          </ModalFooter>
        </ModalContent>
      </Modal>

      {/* Role Modal */}
      <Modal isOpen={roleModal.isOpen} onOpenChange={roleModal.onOpenChange}>
        <ModalContent>
          <ModalHeader>Assign Admin RBAC Role (Super Admin Only)</ModalHeader>
          <ModalBody className="space-y-3">
            <Input
              label="Firebase User UID *"
              value={newAdmin.uid}
              onValueChange={(v) => setNewAdmin({ ...newAdmin, uid: v })}
            />
            <Input
              label="Email"
              value={newAdmin.email}
              onValueChange={(v) => setNewAdmin({ ...newAdmin, email: v })}
            />
            <Input
              label="Display Name"
              value={newAdmin.displayName}
              onValueChange={(v) => setNewAdmin({ ...newAdmin, displayName: v })}
            />
            <Select
              label="Role"
              selectedKeys={[newAdmin.role]}
              onChange={(e) => setNewAdmin({ ...newAdmin, role: e.target.value })}
            >
              {ROLES.map((r) => (
                <SelectItem key={r.key}>{r.label}</SelectItem>
              ))}
            </Select>
          </ModalBody>
          <ModalFooter>
            <Button variant="flat" onPress={roleModal.onClose}>Cancel</Button>
            <Button color="primary" onPress={assignRole}>Assign Role</Button>
          </ModalFooter>
        </ModalContent>
      </Modal>
    </div>
  );
}
