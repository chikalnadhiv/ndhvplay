"use client";

import { useMemo, useState } from "react";
import Link from "next/link";
import { Download, Palette, Search, Sliders } from "lucide-react";
import type { ThemePresetSummary } from "@/lib/themes-data";

interface ThemesMarketplaceProps {
  themes: Omit<ThemePresetSummary, "raw">[];
}

function ThemeMiniMockup({
  theme,
}: {
  theme: Omit<ThemePresetSummary, "raw">;
}) {
  const accent =
    theme.accent && theme.accent !== "#000000" ? theme.accent : "#ef4444";

  return (
    <div
      className="relative flex h-full w-full flex-col justify-between overflow-hidden p-3.5"
      style={{
        background: `radial-gradient(circle at 20% 20%, ${accent}38, transparent 58%), radial-gradient(circle at 85% 85%, ${accent}22, transparent 55%), #09090b`,
      }}
    >
      {/* Top window bar */}
      <div className="flex items-center justify-end">
        <span className="rounded border border-white/10 bg-white/[0.05] px-2 py-0.5 font-mono text-[10px] text-[#d4d4d8]">
          {theme.name}
        </span>
      </div>

      {/* Mini player + synced lyrics */}
      <div className="my-auto flex items-center gap-3.5 px-1">
        <div
          className="flex h-14 w-14 shrink-0 items-center justify-center rounded-lg border border-white/15 shadow-lg"
          style={{
            background: `linear-gradient(135deg, ${accent}44, #18181b)`,
          }}
        >
          <img
            src="/icon-192.png"
            alt="ndhvplay"
            width={28}
            height={28}
            className="rounded-md"
          />
        </div>
        <div className="min-w-0 flex-1 space-y-1">
          <p className="truncate text-[11px] font-medium text-white/35">
            Feel the rhythm fade into the night
          </p>
          <p className="truncate text-xs font-semibold text-white">
            Every <span style={{ color: accent }}>syllable</span> glows in sync
          </p>
          <p className="truncate text-[11px] font-medium text-white/35">
            Native Rust · 0 fps idle
          </p>
        </div>
      </div>

      {/* Mini progress bar */}
      <div className="flex items-center gap-2">
        <div className="h-1 flex-1 overflow-hidden rounded-full bg-white/10">
          <div
            className="h-full w-2/5 rounded-full"
            style={{ backgroundColor: accent }}
          />
        </div>
        <span className="font-mono text-[9px] text-white/45">1:42</span>
      </div>
    </div>
  );
}

export function ThemesMarketplace({ themes }: ThemesMarketplaceProps) {
  const [query, setQuery] = useState("");

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return themes;
    return themes.filter(
      (t) =>
        t.name.toLowerCase().includes(q) ||
        t.id.toLowerCase().includes(q) ||
        t.blurb.toLowerCase().includes(q) ||
        t.creators.some((c) => c.toLowerCase().includes(q))
    );
  }, [query, themes]);

  return (
    <div className="mx-auto max-w-6xl px-5 pt-28 pb-24 sm:px-8">
      <div className="flex flex-col justify-between gap-6 border-b border-white/[0.08] pb-8 sm:flex-row sm:items-end">
        <div>
          <p className="font-mono text-xs tracking-widest text-[#ef4444] uppercase">
            Theme Marketplace
          </p>
          <h1 className="mt-2 font-display text-3xl font-bold tracking-tight text-white sm:text-4xl">
            {themes.length} themes for ndhvplay
          </h1>
          <p className="mt-2 max-w-xl text-sm text-[#a1a1aa]">
            Browse built-in and community themes, download their JSON preset, or
            customize any theme in the editor.
          </p>
        </div>

        <Link
          href="/themes/create"
          className="inline-flex items-center gap-2 self-start rounded-md bg-white px-4 py-2 text-xs font-semibold text-[#09090b] transition hover:bg-[#e4e4e7] sm:self-auto"
        >
          <Sliders className="h-3.5 w-3.5" />
          <span>Open theme editor</span>
        </Link>
      </div>

      <div className="mt-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="relative w-full sm:max-w-sm">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-[#71717a]" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search themes, creators..."
            className="w-full rounded-lg border border-white/10 bg-[#111113] py-2 pr-3 pl-9 text-sm text-white placeholder-[#71717a] outline-none transition focus:border-white/25"
          />
        </div>
        <p className="font-mono text-xs text-[#71717a]">
          Showing {filtered.length} of {themes.length}
        </p>
      </div>

      {filtered.length === 0 ? (
        <div className="mt-10 rounded-xl border border-white/[0.08] bg-[#111113] p-10 text-center">
          <Palette className="mx-auto h-6 w-6 text-[#71717a]" />
          <p className="mt-3 text-sm font-medium text-white">
            No themes match &ldquo;{query}&rdquo;
          </p>
          <button
            type="button"
            onClick={() => setQuery("")}
            className="mt-3 text-xs text-[#ef4444] hover:underline"
          >
            Clear search
          </button>
        </div>
      ) : (
        <div className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {filtered.map((theme) => (
            <div
              key={theme.id}
              className="flex flex-col justify-between overflow-hidden rounded-xl border border-white/[0.08] bg-[#111113] transition hover:border-white/20"
            >
              <div>
                <div className="relative aspect-[16/10] w-full overflow-hidden border-b border-white/[0.06] bg-[#09090b]">
                  {theme.previewImage ? (
                    <img
                      src={theme.previewImage}
                      alt={`${theme.name} theme preview`}
                      loading="lazy"
                      className="h-full w-full object-cover"
                    />
                  ) : (
                    <ThemeMiniMockup theme={theme} />
                  )}

                  {/* ndhvplay branding badge */}
                  <div className="pointer-events-none absolute top-2.5 left-2.5 inline-flex items-center gap-1.5 rounded-md border border-white/15 bg-[#09090b]/80 px-2 py-1 backdrop-blur-md">
                    <img
                      src="/icon-192.png"
                      alt=""
                      width={14}
                      height={14}
                      className="rounded-[3px]"
                    />
                    <span className="font-display text-[10px] font-semibold tracking-tight text-white">
                      ndhvplay
                    </span>
                  </div>
                </div>

                <div className="p-5">
                  <div className="flex items-center justify-between gap-2">
                    <h2 className="font-display text-base font-semibold text-white">
                      {theme.name}
                    </h2>
                    <span
                      className="h-3 w-3 shrink-0 rounded-full border border-white/20"
                      style={{
                        backgroundColor:
                          theme.accent && theme.accent !== "#000000"
                            ? theme.accent
                            : "#ef4444",
                      }}
                      title={`Accent ${theme.accent}`}
                    />
                  </div>

                  {theme.creators.length > 0 && (
                    <p className="mt-1 font-mono text-[11px] text-[#71717a]">
                      by {theme.creators.join(", ")}
                    </p>
                  )}

                  {theme.blurb && (
                    <p className="mt-2.5 line-clamp-3 text-xs leading-relaxed text-[#a1a1aa]">
                      {theme.blurb}
                    </p>
                  )}
                </div>
              </div>

              <div className="flex items-center gap-2 border-t border-white/[0.06] px-5 py-3">
                <a
                  href={`/api/themes/${encodeURIComponent(theme.id)}`}
                  download={`${theme.id}.json`}
                  className="inline-flex flex-1 items-center justify-center gap-1.5 rounded-md border border-white/10 bg-white/[0.04] px-3 py-1.5 text-xs font-medium text-[#d4d4d8] transition hover:border-white/20 hover:text-white"
                >
                  <Download className="h-3.5 w-3.5" />
                  <span>JSON</span>
                </a>
                <Link
                  href={`/themes/create?base=${encodeURIComponent(theme.id)}`}
                  className="inline-flex flex-1 items-center justify-center gap-1.5 rounded-md border border-white/10 bg-transparent px-3 py-1.5 text-xs font-medium text-[#a1a1aa] transition hover:border-white/20 hover:text-white"
                >
                  <Sliders className="h-3.5 w-3.5" />
                  <span>Customize</span>
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
