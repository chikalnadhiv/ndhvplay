"use client";

import { useState } from "react";

const SHOWCASE_TABS = [
  { id: "spinning-record", label: "Spinning Record", img: "/img/app/spinning-record-1600.webp" },
  { id: "recover", label: "reCover", img: "/img/app/recover-1600.webp" },
  { id: "apple-music-v3", label: "Apple Music Refine", img: "/img/app/apple-music-v3-1600.webp" },
  { id: "burn", label: "Burn", img: "/img/app/burn-1600.webp" },
  { id: "expressive", label: "Expressive", img: "/img/app/expressive-1600.webp" },
  { id: "spotlight", label: "Spotlight", img: "/img/app/spotlight-1600.webp" },
  { id: "colorful-vocals", label: "Colorful Vocals", img: "/img/app/colorful-vocals-1600.webp" },
  { id: "apple-music", label: "Apple Music", img: "/img/app/apple-music-1600.webp" },
  { id: "material3", label: "Material 3", img: "/img/app/material3-1600.webp" },
];

const MARQUEE_IMAGES = [
  "/img/themes/apple-music.webp",
  "/img/themes/clarity-theme.webp",
  "/img/themes/eblp.webp",
  "/img/themes/minimal.webp",
  "/img/themes/spicy-for-ytm.webp",
  "/img/themes/spinning-record.webp",
  "/img/themes/glassy-blur.webp",
  "/img/themes/modern-player.webp",
  "/img/themes/spotifont.webp",
  "/img/themes/spotlight.webp",
  "/img/themes/sustain.webp",
  "/img/themes/lyric-glow.webp",
];

export function ThemesShowcase() {
  const [active, setActive] = useState(SHOWCASE_TABS[0].id);
  const current = SHOWCASE_TABS.find((t) => t.id === active) || SHOWCASE_TABS[0];

  return (
    <section id="themes" className="border-b border-white/[0.08] py-20 sm:py-24">
      <div className="mx-auto max-w-6xl px-5 sm:px-8">
        <div className="grid items-center gap-10 lg:grid-cols-2">
          <div>
            <p className="font-mono text-xs tracking-widest text-[#ef4444] uppercase">
              Themes
            </p>
            <h2 className="mt-2 font-display text-3xl font-bold tracking-tight text-white sm:text-4xl">
              27 community themes, rebuilt natively.
            </h2>
            <p className="mt-3 text-sm leading-relaxed text-[#a1a1aa] sm:text-base">
              Better Lyrics community themes translated directly into native
              rendering—warped backdrops, cover treatments, fonts, and player
              bars, with zero browser overhead.
            </p>
            <div className="mt-6 flex flex-wrap gap-3">
              <a
                href="https://themes.aerimusic.app/"
                target="_blank"
                rel="noopener noreferrer"
                className="rounded-md bg-white px-4 py-2 text-xs font-semibold text-[#09090b] transition hover:bg-[#e4e4e7]"
              >
                Browse marketplace
              </a>
              <a
                href="https://themes.aerimusic.app/create"
                target="_blank"
                rel="noopener noreferrer"
                className="rounded-md border border-white/15 px-4 py-2 text-xs font-medium text-[#d4d4d8] transition hover:border-white/30 hover:text-white"
              >
                Open theme editor
              </a>
            </div>
          </div>

          <div className="relative h-64 overflow-hidden rounded-xl border border-white/[0.08] bg-[#111113] p-2.5">
            <div className="grid grid-cols-3 gap-2 animate-marquee-up">
              {[...MARQUEE_IMAGES, ...MARQUEE_IMAGES].map((src, idx) => (
                <img
                  key={`${src}-${idx}`}
                  src={src}
                  alt=""
                  loading="lazy"
                  className="aspect-[16/10] w-full rounded object-cover opacity-80"
                />
              ))}
            </div>
            <div className="pointer-events-none absolute inset-0 bg-gradient-to-b from-[#111113] via-transparent to-[#111113]" />
          </div>
        </div>

        <div className="mt-14">
          <div className="flex flex-wrap gap-1.5">
            {SHOWCASE_TABS.map((tab) => (
              <button
                key={tab.id}
                type="button"
                onClick={() => setActive(tab.id)}
                className={`rounded-md border px-3 py-1.5 text-xs font-medium transition ${
                  active === tab.id
                    ? "border-white bg-white text-[#09090b]"
                    : "border-white/[0.08] bg-[#111113] text-[#a1a1aa] hover:text-white"
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>

          <div className="mt-4 overflow-hidden rounded-xl border border-white/[0.1] bg-[#111113]">
            <img
              src={current.img}
              alt={`${current.label} theme in ndhvplay`}
              className="w-full object-cover"
            />
          </div>
        </div>
      </div>
    </section>
  );
}
