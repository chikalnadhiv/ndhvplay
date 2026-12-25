"use client";

import { useEffect, useState } from "react";
import { Play, Pause } from "lucide-react";

const LYRIC_LINES = [
  {
    start: 0,
    end: 7,
    jp: "さくら さくら",
    romaji: "Sakura sakura",
    en: "Cherry blossoms, cherry blossoms",
  },
  {
    start: 7,
    end: 15,
    jp: "のやまも さとみも",
    romaji: "Noyama mo sato mo",
    en: "In the fields, mountains, and villages",
  },
  {
    start: 15,
    end: 23,
    jp: "みわたす かぎり",
    romaji: "Miwatasu kagiri",
    en: "As far as the eye can see",
  },
  {
    start: 23,
    end: 30,
    jp: "かすみか くもか",
    romaji: "Kasumi ka kumo ka",
    en: "Is it mist, or is it clouds?",
  },
];

const STYLES = [
  { id: "classic", name: "Classic", author: "ndhvplay" },
  { id: "apple", name: "Apple Music", author: "tposejank" },
  { id: "glow", name: "Lyric Glow", author: "MatiuxXcd" },
  { id: "burn", name: "Burn", author: "semicolonhope" },
  { id: "karaoke", name: "Opacity Karaoke", author: "semicolonhope" },
  { id: "spotlight", name: "Spotlight", author: "boidushya" },
] as const;

type StyleId = (typeof STYLES)[number]["id"];

export function LyricsDemo() {
  const [playing, setPlaying] = useState(true);
  const [time, setTime] = useState(2.5);
  const [showRomaji, setShowRomaji] = useState(true);
  const [showTrans, setShowTrans] = useState(true);
  const [styleId, setStyleId] = useState<StyleId>("classic");
  const duration = 30;

  useEffect(() => {
    if (!playing) return;
    const id = setInterval(() => {
      setTime((t) => (t + 0.1 >= duration ? 0 : +(t + 0.1).toFixed(1)));
    }, 100);
    return () => clearInterval(id);
  }, [playing]);

  const fmt = (sec: number) => {
    const s = Math.floor(sec);
    return `0:${s < 10 ? "0" : ""}${s}`;
  };

  return (
    <section id="lyrics" className="border-b border-white/[0.08] py-20 sm:py-24">
      <div className="mx-auto max-w-6xl px-5 sm:px-8">
        <div className="max-w-2xl">
          <p className="font-mono text-xs tracking-widest text-[#ef4444] uppercase">
            Synced lyrics
          </p>
          <h2 className="mt-2 font-display text-3xl font-bold tracking-tight text-white sm:text-4xl">
            Lyrics that keep up with you.
          </h2>
          <p className="mt-3 text-sm leading-relaxed text-[#a1a1aa] sm:text-base">
            Word-by-word timing, romanization, and translations. Test six of
            the built-in lyric presets below.
          </p>
        </div>

        <div className="mt-10 overflow-hidden rounded-xl border border-white/[0.1] bg-[#111113] p-6 sm:p-8">
          <div className="flex flex-wrap items-center justify-between gap-3 border-b border-white/[0.08] pb-4">
            <span className="font-mono text-xs text-[#71717a] uppercase">
              Interactive preview · {STYLES.find((s) => s.id === styleId)?.name}
            </span>
            <div className="flex gap-2">
              <button
                type="button"
                onClick={() => setShowRomaji((v) => !v)}
                className={`rounded-md border px-3 py-1 font-mono text-xs transition ${
                  showRomaji
                    ? "border-white/25 bg-white/10 text-white"
                    : "border-white/10 bg-transparent text-[#71717a]"
                }`}
              >
                Romaji
              </button>
              <button
                type="button"
                onClick={() => setShowTrans((v) => !v)}
                className={`rounded-md border px-3 py-1 font-mono text-xs transition ${
                  showTrans
                    ? "border-white/25 bg-white/10 text-white"
                    : "border-white/10 bg-transparent text-[#71717a]"
                }`}
              >
                Translation
              </button>
            </div>
          </div>

          <div className="mt-8 grid items-center gap-8 md:grid-cols-[200px_1fr]">
            <div>
              <div className="flex h-44 w-44 items-center justify-center rounded-lg border border-white/10 bg-[#1a1012]">
                <span className="font-display text-4xl font-bold text-[#ef4444]">
                  桜
                </span>
              </div>
              <div className="mt-3">
                <div className="font-display text-base font-semibold text-white">
                  さくら さくら · Sakura
                </div>
                <div className="text-xs text-[#71717a]">
                  Traditional Japanese folk song
                </div>
              </div>
            </div>

            <div className="space-y-4">
              {LYRIC_LINES.map((line) => {
                const active = time >= line.start && time < line.end;
                const past = time >= line.end;
                return (
                  <button
                    key={line.start}
                    type="button"
                    onClick={() => setTime(line.start)}
                    className={`block w-full text-left transition-all duration-200 ${
                      active
                        ? "opacity-100"
                        : past
                          ? styleId === "spotlight"
                            ? "opacity-25 blur-[1px]"
                            : "opacity-40"
                          : "opacity-35 hover:opacity-70"
                    }`}
                  >
                    <div
                      className={`font-display text-xl font-bold sm:text-2xl ${
                        active && styleId === "glow"
                          ? "text-white drop-shadow-[0_0_10px_rgba(239,68,68,0.65)]"
                          : active
                            ? "text-white"
                            : "text-[#d4d4d8]"
                      }`}
                    >
                      {line.jp}
                    </div>
                    {showRomaji && (
                      <div className="mt-0.5 font-mono text-xs text-[#ef4444]">
                        {line.romaji}
                      </div>
                    )}
                    {showTrans && (
                      <div className="mt-0.5 text-xs text-[#a1a1aa]">
                        {line.en}
                      </div>
                    )}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="mt-8 flex items-center gap-4 border-t border-white/[0.08] pt-5">
            <button
              type="button"
              onClick={() => setPlaying((p) => !p)}
              aria-label={playing ? "Pause" : "Play"}
              className="flex h-8 w-8 shrink-0 items-center justify-center rounded-md bg-white text-[#09090b] transition hover:bg-[#e4e4e7]"
            >
              {playing ? (
                <Pause className="h-3.5 w-3.5 fill-current" />
              ) : (
                <Play className="h-3.5 w-3.5 translate-x-0.5 fill-current" />
              )}
            </button>
            <span className="w-9 font-mono text-xs tabular-nums text-[#a1a1aa]">
              {fmt(time)}
            </span>
            <input
              type="range"
              min={0}
              max={duration}
              step={0.1}
              value={time}
              onChange={(e) => setTime(parseFloat(e.target.value))}
              aria-label="Seek"
              className="h-1 w-full cursor-pointer appearance-none rounded-full bg-white/15 accent-[#ef4444]"
            />
            <span className="w-9 text-right font-mono text-xs tabular-nums text-[#71717a]">
              0:30
            </span>
          </div>
        </div>

        <div className="mt-3 grid grid-cols-2 gap-2 sm:grid-cols-3 lg:grid-cols-6">
          {STYLES.map((s) => (
            <button
              key={s.id}
              type="button"
              onClick={() => setStyleId(s.id)}
              className={`rounded-lg border px-3 py-2 text-left transition ${
                styleId === s.id
                  ? "border-[#ef4444] bg-[#ef4444]/10 text-white"
                  : "border-white/[0.08] bg-[#111113] text-[#a1a1aa] hover:border-white/20 hover:text-white"
              }`}
            >
              <div className="text-xs font-semibold">{s.name}</div>
              <div className="font-mono text-[11px] text-[#71717a]">
                {s.author}
              </div>
            </button>
          ))}
        </div>
      </div>
    </section>
  );
}
