"use client";

import { useState } from "react";
import {
  Check,
  Copy,
  Monitor,
  Laptop,
  Terminal,
  Smartphone,
  ArrowUpRight,
} from "lucide-react";
import type { DesktopOS, ReleaseInfo } from "@/lib/github";

interface DownloadSectionProps {
  os: DesktopOS;
  release: ReleaseInfo;
}

const LINUX_CMD =
  "curl -fsSL https://raw.githubusercontent.com/chikalnadhiv/ndhvplay/main/linux/install.sh | sh";

export function DownloadSection({ os, release }: DownloadSectionProps) {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(LINUX_CMD);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // Fallback ignored
    }
  };

  const desktopPlatforms = [
    {
      id: "windows" as const,
      name: "Windows",
      href: release.windowsUrl,
      meta: [
        release.windowsTag,
        release.windowsSize,
        "x64 and ARM64",
      ]
        .filter(Boolean)
        .join(" · "),
      icon: Monitor,
    },
    {
      id: "macos" as const,
      name: "macOS",
      href: release.macosUrl,
      meta: [
        release.macosTag,
        release.macosSize,
        "Apple Silicon & Intel",
      ]
        .filter(Boolean)
        .join(" · "),
      icon: Laptop,
    },
    {
      id: "linux" as const,
      name: "Linux",
      href: release.linuxUrl,
      meta: [
        release.linuxTag,
        "x86_64 · .deb, .rpm, Arch, AppImage",
      ]
        .filter(Boolean)
        .join(" · "),
      icon: Terminal,
    },
  ];

  const mobilePlatforms = [
    {
      id: "android" as const,
      name: "Android",
      href: release.androidUrl,
      meta: [release.androidTag, release.androidSize, "APK · Android 8.0+"]
        .filter(Boolean)
        .join(" · "),
      icon: Smartphone,
      available: true,
    },
    {
      id: "ios" as const,
      name: "iOS",
      href: release.iosUrl,
      meta: release.iosAvailable
        ? [release.iosTag, release.iosSize, "IPA · iPhone & iPad"]
            .filter(Boolean)
            .join(" · ")
        : "IPA · iPhone & iPad · Coming soon",
      icon: Smartphone,
      available: release.iosAvailable,
    },
  ];

  return (
    <section id="download" className="border-b border-white/[0.08] py-20 sm:py-24">
      <div className="mx-auto max-w-5xl px-5 sm:px-8">
        <div className="rounded-xl border border-white/[0.1] bg-[#111113] p-7 sm:p-10">
          <div className="flex flex-col justify-between gap-6 border-b border-white/[0.08] pb-8 sm:flex-row sm:items-end">
            <div className="flex items-center gap-4">
              <img
                src="/icon-512.png"
                alt="ndhvplay"
                width={56}
                height={56}
                className="rounded-xl border border-white/10"
              />
              <div>
                <h2 className="font-display text-2xl font-bold tracking-tight text-white sm:text-3xl">
                  Download ndhvplay
                </h2>
                <p className="mt-1 font-mono text-xs text-[#a1a1aa]">
                  {release.tag ? `${release.tag}` : "Latest release"}
                  {release.date ? ` · ${release.date}` : ""} · GPL-3.0
                </p>
              </div>
            </div>

            <a
              href="https://github.com/chikalnadhiv/ndhvplay/releases"
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center gap-1.5 text-xs font-medium text-[#d4d4d8] hover:text-white"
            >
              <span>All release artifacts</span>
              <ArrowUpRight className="h-3.5 w-3.5 text-[#71717a]" />
            </a>
          </div>

          <div className="mt-8 grid gap-3 sm:grid-cols-3">
            {desktopPlatforms.map((p) => {
              const Icon = p.icon;
              const isYours = os === p.id;
              return (
                <a
                  key={p.id}
                  href={p.href}
                  target="_blank"
                  rel="noopener noreferrer"
                  className={`flex flex-col justify-between rounded-lg border p-5 transition ${
                    isYours
                      ? "border-[#ef4444] bg-[#ef4444]/10"
                      : "border-white/[0.08] bg-[#09090b] hover:border-white/25"
                  }`}
                >
                  <div className="flex items-center justify-between">
                    <Icon
                      className={`h-5 w-5 ${
                        isYours ? "text-[#ef4444]" : "text-[#a1a1aa]"
                      }`}
                    />
                    {isYours && (
                      <span className="font-mono text-[10px] font-semibold tracking-wider text-[#ef4444] uppercase">
                        Detected
                      </span>
                    )}
                  </div>
                  <div className="mt-6">
                    <div className="font-display text-base font-semibold text-white">
                      {p.name}
                    </div>
                    <div className="mt-0.5 font-mono text-xs text-[#71717a]">
                      {p.meta}
                    </div>
                  </div>
                </a>
              );
            })}
          </div>

          {/* Mobile platforms */}
          <div className="mt-3 grid gap-3 sm:grid-cols-2">
            {mobilePlatforms.map((p) => {
              const Icon = p.icon;
              const isYours = os === p.id;
              return (
                <a
                  key={p.id}
                  href={p.href}
                  target="_blank"
                  rel="noopener noreferrer"
                  className={`flex flex-col justify-between rounded-lg border p-5 transition ${
                    isYours
                      ? "border-[#ef4444] bg-[#ef4444]/10"
                      : "border-white/[0.08] bg-[#09090b] hover:border-white/25"
                  }`}
                >
                  <div className="flex items-center justify-between">
                    <Icon
                      className={`h-5 w-5 ${
                        isYours ? "text-[#ef4444]" : "text-[#a1a1aa]"
                      }`}
                    />
                    {isYours ? (
                      <span className="font-mono text-[10px] font-semibold tracking-wider text-[#ef4444] uppercase">
                        Detected
                      </span>
                    ) : !p.available ? (
                      <span className="font-mono text-[10px] font-semibold tracking-wider text-[#71717a] uppercase">
                        Soon
                      </span>
                    ) : null}
                  </div>
                  <div className="mt-6">
                    <div className="font-display text-base font-semibold text-white">
                      {p.name}
                    </div>
                    <div className="mt-0.5 font-mono text-xs text-[#71717a]">
                      {p.meta}
                    </div>
                  </div>
                </a>
              );
            })}
          </div>

          {/* Linux 1-line install */}
          <div className="mt-6 rounded-lg border border-white/[0.08] bg-[#09090b] p-4">
            <div className="flex items-center justify-between font-mono text-xs text-[#71717a]">
              <span>Linux quick install</span>
              <button
                type="button"
                onClick={handleCopy}
                className="inline-flex items-center gap-1.5 rounded border border-white/10 bg-white/[0.04] px-2.5 py-1 text-xs text-[#d4d4d8] transition hover:text-white"
              >
                {copied ? (
                  <>
                    <Check className="h-3 w-3 text-emerald-400" />
                    <span>Copied</span>
                  </>
                ) : (
                  <>
                    <Copy className="h-3 w-3" />
                    <span>Copy</span>
                  </>
                )}
              </button>
            </div>
            <pre className="mt-2 overflow-x-auto font-mono text-xs text-[#ededed]">
              <code>
                <span className="text-[#ef4444]">$</span> {LINUX_CMD}
              </code>
            </pre>
          </div>
        </div>
      </div>
    </section>
  );
}
