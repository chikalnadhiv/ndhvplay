import fs from "node:fs";
import path from "node:path";

export interface ThemePresetSummary {
  id: string;
  name: string;
  creators: string[];
  blurb: string;
  source: string;
  accent: string;
  previewImage: string | null;
  raw: Record<string, unknown>;
}

function resolvePresetsDir(): string | null {
  const candidates = [
    path.resolve(process.cwd(), "..", "assets", "themes", "presets"),
    path.resolve(process.cwd(), "assets", "themes", "presets"),
  ];
  for (const dir of candidates) {
    if (fs.existsSync(dir)) return dir;
  }
  return null;
}

function resolveThemesImgDir(): string | null {
  const candidates = [
    path.resolve(process.cwd(), "public", "img", "themes"),
    path.resolve(process.cwd(), "site", "public", "img", "themes"),
  ];
  for (const dir of candidates) {
    if (fs.existsSync(dir)) return dir;
  }
  return null;
}

function resolveAppImgDir(): string | null {
  const candidates = [
    path.resolve(process.cwd(), "public", "img", "app"),
    path.resolve(process.cwd(), "site", "public", "img", "app"),
  ];
  for (const dir of candidates) {
    if (fs.existsSync(dir)) return dir;
  }
  return null;
}

export function getAllThemePresets(): ThemePresetSummary[] {
  const presetsDir = resolvePresetsDir();
  if (!presetsDir) return [];

  const imgDir = resolveThemesImgDir();
  const appImgDir = resolveAppImgDir();
  const files = fs
    .readdirSync(presetsDir)
    .filter((f) => f.endsWith(".json"))
    .sort((a, b) => a.localeCompare(b));

  const themes: ThemePresetSummary[] = [];

  for (const file of files) {
    try {
      const content = fs.readFileSync(path.join(presetsDir, file), "utf8");
      const data = JSON.parse(content) as Record<string, unknown>;
      const id =
        typeof data.id === "string" && data.id.trim()
          ? data.id.trim()
          : file.replace(/\.json$/, "");
      const name =
        typeof data.name === "string" && data.name.trim() ? data.name.trim() : id;
      const creators = Array.isArray(data.creators)
        ? data.creators.filter((c): c is string => typeof c === "string")
        : [];
      const blurb = typeof data.blurb === "string" ? data.blurb : "";
      const source = typeof data.source === "string" ? data.source : "";
      const accent =
        typeof data.accent === "string" && data.accent.trim()
          ? data.accent.trim()
          : "#ef4444";

      let previewImage: string | null = null;
      if (imgDir && fs.existsSync(path.join(imgDir, `${id}.webp`))) {
        previewImage = `/img/themes/${id}.webp`;
      } else if (appImgDir && fs.existsSync(path.join(appImgDir, `${id}-800.webp`))) {
        previewImage = `/img/app/${id}-800.webp`;
      }

      themes.push({
        id,
        name,
        creators,
        blurb,
        source,
        accent,
        previewImage,
        raw: data,
      });
    } catch {
      // Skip malformed preset
    }
  }

  return themes;
}

export function getThemePresetById(id: string): ThemePresetSummary | null {
  const safeId = id.replace(/[^a-zA-Z0-9_-]/g, "");
  if (!safeId) return null;
  return getAllThemePresets().find((t) => t.id === safeId) ?? null;
}
