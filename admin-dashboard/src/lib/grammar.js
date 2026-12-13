export const GRAMMATICAL_CATEGORIES = [
  { key: "Noun", en: "Noun", bn: "বিশেষ্য", ar: "اسم", ur: "اسم" },
  { key: "Pronoun", en: "Pronoun", bn: "সর্বনাম", ar: "ضمير", ur: "ضمیر" },
  { key: "Verb", en: "Verb", bn: "ক্রিয়া", ar: "فعل", ur: "فعل" },
  { key: "Adjective", en: "Adjective", bn: "বিশেষণ", ar: "صفة", ur: "صفت" },
  { key: "Adverb", en: "Adverb", bn: "ক্রিয়া বিশেষণ", ar: "ظرف / حال", ur: "متعلقِ فعل" },
  { key: "Preposition", en: "Preposition", bn: "পদান্বয়ী অব্যয়", ar: "حرف جر", ur: "حرفِ جار" },
  { key: "Conjunction", en: "Conjunction", bn: "সংযোজক অব্যয়", ar: "حرف عطف", ur: "حرفِ عطف" },
  { key: "Interjection", en: "Interjection", bn: "আবেগসূচক অব্যয়", ar: "أداة تعجب", ur: "حرفِ ندا" },
  { key: "Idiom", en: "Idiom / Phrase", bn: "বাগধারা", ar: "تعبير اصطلاحي", ur: "محاورہ" },
  { key: "Numeral", en: "Numeral", bn: "সংখ্যাবাচক শব্দ", ar: "عدد", ur: "عدد" },
];

export const ROLES = [
  { key: "super_admin", label: "Super Admin" },
  { key: "admin", label: "Admin" },
  { key: "dictionary_editor", label: "Dictionary Editor" },
  { key: "content_manager", label: "Content Manager" },
  { key: "analytics_viewer", label: "Analytics Viewer" },
];

export function mapPosToAllLanguages(posString) {
  const tokens = String(posString || "Noun")
    .split("/")
    .map((s) => s.trim().toLowerCase())
    .filter(Boolean);
  const matched = GRAMMATICAL_CATEGORIES.filter((cat) =>
    tokens.some((t) => cat.en.toLowerCase().includes(t) || cat.key.toLowerCase() === t)
  );
  const list = matched.length ? matched : [GRAMMATICAL_CATEGORIES[0]];
  return {
    partOfSpeech: list.map((c) => c.en).join(" / "),
    posBangla: list.map((c) => c.bn).join(" / "),
    posArabic: list.map((c) => c.ar).join(" / "),
    posUrdu: list.map((c) => c.ur).join(" / "),
  };
}

export function isMissingTranslation(entry) {
  return (
    !entry.englishWord?.trim() ||
    !entry.banglaWord?.trim() ||
    !entry.arabicWord?.trim() ||
    !entry.urduWord?.trim()
  );
}

export function isIncompleteDefinition(entry) {
  return (
    !entry.englishDefinition?.trim() ||
    !entry.banglaDefinition?.trim() ||
    !entry.arabicDefinition?.trim() ||
    !entry.urduDefinition?.trim()
  );
}

export function parseCsvRecords(csvText) {
  const lines = csvText
    .split(/\r?\n/)
    .map((l) => l.trim())
    .filter(Boolean);
  if (lines.length < 2) return [];
  const parseRow = (line) => {
    const out = [];
    let cur = "";
    let inQuotes = false;
    for (let i = 0; i < line.length; i++) {
      const ch = line[i];
      if (ch === '"' && line[i + 1] === '"') {
        cur += '"';
        i++;
      } else if (ch === '"') {
        inQuotes = !inQuotes;
      } else if (ch === "," && !inQuotes) {
        out.push(cur.trim());
        cur = "";
      } else {
        cur += ch;
      }
    }
    out.push(cur.trim());
    return out;
  };
  const headers = parseRow(lines[0]);
  return lines.slice(1).map((line) => {
    const vals = parseRow(line);
    const row = {};
    headers.forEach((h, idx) => {
      row[h] = vals[idx] || "";
    });
    return row;
  });
}

export function entriesToCsv(entries) {
  const cols = [
    "entryId",
    "englishWord",
    "banglaWord",
    "arabicWord",
    "urduWord",
    "englishIpa",
    "partOfSpeech",
    "posBangla",
    "posArabic",
    "posUrdu",
    "englishDefinition",
    "banglaDefinition",
    "arabicDefinition",
    "urduDefinition",
    "exampleEnglish",
    "exampleBangla",
    "exampleArabic",
    "exampleUrdu",
    "synonymsCsv",
    "antonymsCsv",
    "arabicRoot",
    "arabicGender",
    "urduGender",
    "pluralForm",
    "singularForm",
    "category",
    "difficulty",
    "packId",
    "status",
  ];
  const esc = (v) => `"${String(v ?? "").replace(/"/g, '""')}"`;
  const rows = entries.map((e) => cols.map((c) => esc(e[c] ?? e.id)).join(","));
  return [cols.join(","), ...rows].join("\n");
}
