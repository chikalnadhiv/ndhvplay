"use client";

import { Download, ArrowUpRight } from "lucide-react";
import type { DesktopOS, ReleaseInfo } from "@/lib/github";

interface HeroProps {
  os: DesktopOS;
  release: ReleaseInfo;
}

export function Hero({ os, release }: HeroProps) {
  const osLabel =
    os === "windows"
      ? "Download for Windows"
      : os === "macos"
        ? "Download for macOS"
        : os === "linux"
          ? "Download for Linux"
          : os === "android"
            ? "Download for Android"
            : os === "ios"
              ? "Download for iOS"
              : "Download";

  return (
    <section id="top" className="border-b border-white/[0.08] pt-28 pb-16 sm:pt-36 sm:pb-24">
      <div className="mx-auto max-w-6xl px-5 sm:px-8">
        <div className="grid items-end gap-8 lg:grid-cols-[1.2fr_0.8fr]">
          <div>
            <div className="mb-5 flex flex-wrap items-center gap-3 font-mono text-xs text-[#a1a1aa]">
              <span className="inline-flex items-center gap-1.5 rounded border border-white/10 bg-white/[0.03] px-2 py-0.5 text-[#ededed]">
                <span className="h-1.5 w-1.5 rounded-full bg-[#ef4444]" />
                {release.tag ? release.tag : "v0.5.0"}
              </span>
              <span>WINDOWS · MACOS · LINUX</span>
              <span>·</span>
              <span>RUST + EGUI + RODIO</span>
            </div>

            <h1 className="font-display text-4xl font-bold tracking-tight text-white sm:text-6xl lg:text-[4rem] lg:leading-[1.04]">
              YouTube Music,
              <br />
              without the browser.
            </h1>
          </div>

          <div className="lg:pb-1">
            <p className="text-sm leading-relaxed text-[#a1a1aa] sm:text-base">
              ndhvplay is a native desktop client for YouTube Music. Written in
              Rust with word-by-word synced lyrics, romanization, and 30
              built-in themes—in a 14&nbsp;MB binary that draws 0&nbsp;fps when
              idle.
            </p>

            <div className="mt-6 flex flex-wrap items-center gap-3">
              <a
                href="#download"
                className="inline-flex items-center gap-2 rounded-md bg-white px-5 py-2.5 text-sm font-semibold text-[#09090b] transition hover:bg-[#e4e4e7]"
              >
                <Download className="h-4 w-4" />
                <span>{osLabel}</span>
              </a>
              <a
                href="https://github.com/chikalnadhiv/ndhvplay"
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1.5 rounded-md border border-white/15 bg-transparent px-4 py-2.5 text-sm font-medium text-[#d4d4d8] transition hover:border-white/30 hover:text-white"
              >
                <span>Source code</span>
                <ArrowUpRight className="h-3.5 w-3.5 text-[#71717a]" />
              </a>
            </div>
            <p className="mt-3 font-mono text-[11px] text-[#71717a]">
              GPL-3.0 · Free &amp; open source · No account required to listen
            </p>
          </div>
        </div>

        {/* Direct Screenshot Frame (no fake macOS dots) */}
        <div className="mt-12 overflow-hidden rounded-xl border border-white/[0.12] bg-[#111113]">
          <img
            src="/img/app/apple-music-1600.webp"
            alt="ndhvplay desktop interface with synced lyrics"
            width={1600}
            height={900}
            className="w-full object-cover"
          />
        </div>
      </div>
    </section>
  );
}
