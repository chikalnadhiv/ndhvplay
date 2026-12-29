"use client";

import { useMemo, useState } from "react";
import Link from "next/link";
import { ArrowLeft, Check, Copy, Download, RotateCcw } from "lucide-react";
import type { ThemePresetSummary } from "@/lib/themes-data";

interface ThemeEditorProps {
  presets: ThemePresetSummary[];
  initialBaseId?: string;
}

interface EditorState {
  id: string;
  name: string;
  creators: string;
  blurb: string;
  accent: string;
  bgMode: string;
  bgSolid: string;
  intensity: number;
  saturation: number;
  speed: number;
  npDim: number;
  blurPasses: number;
  lyricsFont: string;
}

function stateFromPreset(preset?: ThemePresetSummary): EditorState {
  const raw = (preset?.raw ?? {}) as Record<string, unknown>;
  const bg = (raw.background ?? {}) as Record<string, unknown>;
  const lyrics = (raw.lyrics ?? {}) as Record<string, unknown>;

  return {
    id: preset ? `${preset.id}-custom` : "my-custom-theme",
    name: preset ? `${preset.name} (Custom)` : "My Custom Theme",
    creators: preset?.creators.join(", ") || "ndhvplay user",
    blurb:
      preset?.blurb ||
      "Custom theme created with the ndhvplay theme editor.",
    accent: preset?.accent || "#ef4444",
    bgMode: typeof bg.mode === "string" ? bg.mode : "kawarp",
    bgSolid: typeof bg.solid === "string" ? bg.solid : "#09090b",
    intensity: typeof bg.intensity === "number" ? bg.intensity : 1.0,
    saturation: typeof bg.saturation === "number" ? bg.saturation : 1.6,
    speed: typeof bg.speed === "number" ? bg.speed : 1.0,
    npDim: typeof bg.np_dim === "number" ? bg.np_dim : 0.55,
    blurPasses: typeof bg.blur_passes === "number" ? bg.blur_passes : 6,
    lyricsFont: typeof lyrics.font === "string" ? lyrics.font : "Inter",
  };
}

export function ThemeEditor({ presets, initialBaseId }: ThemeEditorProps) {
  const defaultPreset =
    presets.find((p) => p.id === initialBaseId) ||
    presets.find((p) => p.id === "apple-music") ||
    presets[0];

  const [baseId, setBaseId] = useState<string>(defaultPreset?.id ?? "");
  const [form, setForm] = useState<EditorState>(() =>
    stateFromPreset(defaultPreset)
  );
  const [copied, setCopied] = useState(false);

  const selectedPreset = presets.find((p) => p.id === baseId);

  const handleBaseChange = (nextId: string) => {
    setBaseId(nextId);
    const nextPreset = presets.find((p) => p.id === nextId);
    setForm(stateFromPreset(nextPreset));
  };

  const generatedJson = useMemo(() => {
    const baseRaw = structuredClone(
      (selectedPreset?.raw ?? {}) as Record<string, unknown>
    );
    const baseBg = (baseRaw.background ?? {}) as Record<string, unknown>;
    const baseLyrics = (baseRaw.lyrics ?? {}) as Record<string, unknown>;

    const slug =
      form.id
        .trim()
        .toLowerCase()
        .replace(/[^a-z0-9-_]+/g, "-")
        .replace(/^-+|-+$/g, "") || "custom-theme";

    const merged = {
      ...baseRaw,
      id: slug,
      name: form.name.trim() || "Custom Theme",
      creators: form.creators
        .split(",")
        .map((s) => s.trim())
        .filter(Boolean),
      blurb: form.blurb.trim(),
      accent: form.accent,
      background: {
        ...baseBg,
        mode: form.bgMode,
        solid: form.bgSolid,
        intensity: Number(form.intensity.toFixed(2)),
        saturation: Number(form.saturation.toFixed(2)),
        speed: Number(form.speed.toFixed(2)),
        np_dim: Number(form.npDim.toFixed(2)),
        blur_passes: form.blurPasses,
      },
      lyrics: {
        ...baseLyrics,
        font: form.lyricsFont.trim() || "Inter",
      },
    };

    return JSON.stringify(merged, null, 2);
  }, [form, selectedPreset]);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(generatedJson);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // Ignored
    }
  };

  const handleDownload = () => {
    const slug =
      form.id
        .trim()
        .toLowerCase()
        .replace(/[^a-z0-9-_]+/g, "-")
        .replace(/^-+|-+$/g, "") || "custom-theme";
    const blob = new Blob([generatedJson], {
      type: "application/json;charset=utf-8",
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `${slug}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="mx-auto max-w-6xl px-5 pt-28 pb-24 sm:px-8">
      <div className="flex flex-col justify-between gap-4 border-b border-white/[0.08] pb-8 sm:flex-row sm:items-end">
        <div>
          <Link
            href="/themes"
            className="inline-flex items-center gap-1.5 font-mono text-xs text-[#a1a1aa] transition hover:text-white"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            <span>Back to marketplace</span>
          </Link>
          <h1 className="mt-3 font-display text-3xl font-bold tracking-tight text-white sm:text-4xl">
            Theme Editor
          </h1>
          <p className="mt-2 max-w-xl text-sm text-[#a1a1aa]">
            Customize colors, backdrop warp, blur, and typography, then export
            the JSON preset for ndhvplay.
          </p>
        </div>

        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => handleBaseChange(baseId)}
            className="inline-flex items-center gap-1.5 rounded-md border border-white/15 px-3.5 py-2 text-xs font-medium text-[#d4d4d8] transition hover:border-white/30 hover:text-white"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            <span>Reset</span>
          </button>
          <button
            type="button"
            onClick={handleCopy}
            className="inline-flex items-center gap-1.5 rounded-md border border-white/15 px-3.5 py-2 text-xs font-medium text-[#d4d4d8] transition hover:border-white/30 hover:text-white"
          >
            {copied ? (
              <>
                <Check className="h-3.5 w-3.5 text-emerald-400" />
                <span>Copied</span>
              </>
            ) : (
              <>
                <Copy className="h-3.5 w-3.5" />
                <span>Copy JSON</span>
              </>
            )}
          </button>
          <button
            type="button"
            onClick={handleDownload}
            className="inline-flex items-center gap-1.5 rounded-md bg-white px-4 py-2 text-xs font-semibold text-[#09090b] transition hover:bg-[#e4e4e7]"
          >
            <Download className="h-3.5 w-3.5" />
            <span>Download JSON</span>
          </button>
        </div>
      </div>

      <div className="mt-8 grid gap-8 lg:grid-cols-[1fr_1.05fr]">
        {/* Controls */}
        <div className="space-y-6 rounded-xl border border-white/[0.08] bg-[#111113] p-6">
          <div>
            <label className="block font-mono text-xs text-[#a1a1aa]">
              Base preset
            </label>
            <select
              value={baseId}
              onChange={(e) => handleBaseChange(e.target.value)}
              className="mt-1.5 w-full rounded-lg border border-white/10 bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/25"
            >
              {presets.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.name}
                </option>
              ))}
            </select>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Theme name
              </label>
              <input
                type="text"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                className="mt-1.5 w-full rounded-lg border border-white/10 bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/25"
              />
            </div>
            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Theme ID
              </label>
              <input
                type="text"
                value={form.id}
                onChange={(e) => setForm({ ...form, id: e.target.value })}
                className="mt-1.5 w-full rounded-lg border border-white/10 bg-[#09090b] px-3 py-2 font-mono text-sm text-white outline-none focus:border-white/25"
              />
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Creators
              </label>
              <input
                type="text"
                value={form.creators}
                onChange={(e) => setForm({ ...form, creators: e.target.value })}
                className="mt-1.5 w-full rounded-lg border border-white/10 bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/25"
              />
            </div>
            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Lyrics font
              </label>
              <input
                type="text"
                value={form.lyricsFont}
                onChange={(e) =>
                  setForm({ ...form, lyricsFont: e.target.value })
                }
                className="mt-1.5 w-full rounded-lg border border-white/10 bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/25"
              />
            </div>
          </div>

          <div>
            <label className="block font-mono text-xs text-[#a1a1aa]">
              Description
            </label>
            <textarea
              rows={2}
              value={form.blurb}
              onChange={(e) => setForm({ ...form, blurb: e.target.value })}
              className="mt-1.5 w-full rounded-lg border border-white/10 bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/25"
            />
          </div>

          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Accent color
              </label>
              <div className="mt-1.5 flex items-center gap-2 rounded-lg border border-white/10 bg-[#09090b] px-2.5 py-1.5">
                <input
                  type="color"
                  value={form.accent}
                  onChange={(e) => setForm({ ...form, accent: e.target.value })}
                  className="h-6 w-8 cursor-pointer border-0 bg-transparent p-0"
                />
                <span className="font-mono text-xs text-[#d4d4d8]">
                  {form.accent}
                </span>
              </div>
            </div>

            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Backdrop solid
              </label>
              <div className="mt-1.5 flex items-center gap-2 rounded-lg border border-white/10 bg-[#09090b] px-2.5 py-1.5">
                <input
                  type="color"
                  value={form.bgSolid}
                  onChange={(e) =>
                    setForm({ ...form, bgSolid: e.target.value })
                  }
                  className="h-6 w-8 cursor-pointer border-0 bg-transparent p-0"
                />
                <span className="font-mono text-xs text-[#d4d4d8]">
                  {form.bgSolid}
                </span>
              </div>
            </div>

            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Background mode
              </label>
              <select
                value={form.bgMode}
                onChange={(e) => setForm({ ...form, bgMode: e.target.value })}
                className="mt-1.5 w-full rounded-lg border border-white/10 bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/25"
              >
                <option value="kawarp">kawarp</option>
                <option value="cover">cover</option>
                <option value="solid">solid</option>
              </select>
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <div className="flex justify-between font-mono text-xs text-[#a1a1aa]">
                <span>Warp intensity</span>
                <span>{form.intensity.toFixed(2)}</span>
              </div>
              <input
                type="range"
                min={0}
                max={2}
                step={0.05}
                value={form.intensity}
                onChange={(e) =>
                  setForm({ ...form, intensity: parseFloat(e.target.value) })
                }
                className="mt-2 w-full accent-[#ef4444]"
              />
            </div>

            <div>
              <div className="flex justify-between font-mono text-xs text-[#a1a1aa]">
                <span>Saturation</span>
                <span>{form.saturation.toFixed(2)}</span>
              </div>
              <input
                type="range"
                min={0.5}
                max={3}
                step={0.05}
                value={form.saturation}
                onChange={(e) =>
                  setForm({ ...form, saturation: parseFloat(e.target.value) })
                }
                className="mt-2 w-full accent-[#ef4444]"
              />
            </div>

            <div>
              <div className="flex justify-between font-mono text-xs text-[#a1a1aa]">
                <span>Backdrop dim</span>
                <span>{form.npDim.toFixed(2)}</span>
              </div>
              <input
                type="range"
                min={0}
                max={0.95}
                step={0.05}
                value={form.npDim}
                onChange={(e) =>
                  setForm({ ...form, npDim: parseFloat(e.target.value) })
                }
                className="mt-2 w-full accent-[#ef4444]"
              />
            </div>

            <div>
              <div className="flex justify-between font-mono text-xs text-[#a1a1aa]">
                <span>Blur passes</span>
                <span>{form.blurPasses}</span>
              </div>
              <input
                type="range"
                min={0}
                max={12}
                step={1}
                value={form.blurPasses}
                onChange={(e) =>
                  setForm({ ...form, blurPasses: parseInt(e.target.value, 10) })
                }
                className="mt-2 w-full accent-[#ef4444]"
              />
            </div>
          </div>
        </div>

        {/* Live Preview + JSON */}
        <div className="space-y-6">
          <div
            className="relative overflow-hidden rounded-xl border border-white/[0.1] p-7"
            style={{
              backgroundColor: form.bgSolid,
              backgroundImage:
                form.bgMode === "solid"
                  ? undefined
                  : `radial-gradient(circle at 22% 20%, ${form.accent}55, transparent 58%), radial-gradient(circle at 80% 78%, ${form.accent}33, transparent 52%)`,
            }}
          >
            <div
              className="pointer-events-none absolute inset-0"
              style={{
                backgroundColor: `rgba(0,0,0,${Math.min(0.85, form.npDim * 0.7)})`,
              }}
            />
            <div className="relative z-10">
              <div className="flex items-center justify-between">
                <div className="inline-flex items-center gap-2">
                  <img
                    src="/icon-192.png"
                    alt="ndhvplay"
                    width={20}
                    height={20}
                    className="rounded"
                  />
                  <span className="font-mono text-[11px] tracking-wider text-white/70 uppercase">
                    ndhvplay · {form.bgMode}
                  </span>
                </div>
                <span
                  className="rounded-full px-2.5 py-0.5 font-mono text-[11px] font-medium text-white"
                  style={{ backgroundColor: form.accent }}
                >
                  {form.name || "Untitled"}
                </span>
              </div>

              <div
                className="mt-8 space-y-3"
                style={{ fontFamily: form.lyricsFont || "inherit" }}
              >
                <p className="text-xl font-bold text-white/35">
                  Feel the rhythm fade into the night
                </p>
                <p className="text-2xl font-bold text-white">
                  Every{" "}
                  <span style={{ color: form.accent }}>syllable</span>{" "}
                  glows in real time
                </p>
                <p className="text-xl font-bold text-white/35">
                  Zero browser overhead, pure Rust
                </p>
              </div>

              <div className="mt-8 flex items-center gap-3">
                <div className="h-1 flex-1 overflow-hidden rounded-full bg-white/15">
                  <div
                    className="h-full w-2/5 rounded-full"
                    style={{ backgroundColor: form.accent }}
                  />
                </div>
                <span className="font-mono text-[11px] text-white/60">
                  1:42 / 3:58
                </span>
              </div>
            </div>
          </div>

          <div className="rounded-xl border border-white/[0.08] bg-[#111113] p-4">
            <div className="flex items-center justify-between border-b border-white/[0.06] pb-2.5 font-mono text-xs text-[#71717a]">
              <span>Preset JSON</span>
              <span>{form.id}.json</span>
            </div>
            <pre className="mt-3 max-h-72 overflow-auto font-mono text-xs leading-relaxed text-[#d4d4d8]">
              <code>{generatedJson}</code>
            </pre>
          </div>
        </div>
      </div>
    </div>
  );
}
