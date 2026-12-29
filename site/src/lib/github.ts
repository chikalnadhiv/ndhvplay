"use client";

import { useEffect, useState } from "react";
import type { GitHubApiPayload } from "@/app/api/github/route";

export type DesktopOS = "windows" | "macos" | "linux" | "android" | "ios" | null;

export interface ReleaseInfo {
  tag: string | null;
  date: string | null;
  windowsUrl: string;
  windowsSize: string;
  windowsTag: string | null;
  macosUrl: string;
  macosSize: string;
  macosTag: string | null;
  linuxUrl: string;
  linuxTag: string | null;
  androidUrl: string;
  androidSize: string;
  androidTag: string | null;
  iosUrl: string;
  iosSize: string;
  iosTag: string | null;
  iosAvailable: boolean;
}

const REPO = "chikalnadhiv/ndhvplay";
const RELEASES_FALLBACK = `https://github.com/${REPO}/releases`;

export function useDesktopOS(): DesktopOS {
  const [os, setOs] = useState<DesktopOS>(null);

  useEffect(() => {
    const rawUA = navigator.userAgent || "";
    const ua =
      (navigator as Navigator & { userAgentData?: { platform?: string } })
        .userAgentData?.platform ||
      navigator.platform ||
      rawUA;

    if (/Android/i.test(rawUA)) {
      setOs("android");
    } else if (
      /iPhone|iPad|iPod/i.test(rawUA) ||
      (/Macintosh/i.test(rawUA) && navigator.maxTouchPoints > 1)
    ) {
      setOs("ios");
    } else if (/mac/i.test(ua)) {
      setOs("macos");
    } else if (/win/i.test(ua)) {
      setOs("windows");
    } else if (/linux|x11/i.test(ua)) {
      setOs("linux");
    }
  }, []);

  return os;
}

export function useGitHubData(os: DesktopOS) {
  const [stars, setStars] = useState<number | null>(null);
  const [release, setRelease] = useState<ReleaseInfo>({
    tag: null,
    date: null,
    windowsUrl: RELEASES_FALLBACK,
    windowsSize: "Installer",
    windowsTag: null,
    macosUrl: RELEASES_FALLBACK,
    macosSize: "Disk image",
    macosTag: null,
    linuxUrl: RELEASES_FALLBACK,
    linuxTag: null,
    androidUrl: RELEASES_FALLBACK,
    androidSize: "APK",
    androidTag: null,
    iosUrl: RELEASES_FALLBACK,
    iosSize: "IPA",
    iosTag: null,
    iosAvailable: false,
  });

  useEffect(() => {
    let active = true;

    fetch("/api/github")
      .then((r) => (r.ok ? r.json() : Promise.reject(r.status)))
      .then((data: GitHubApiPayload) => {
        if (!active) return;

        if (typeof data.stars === "number") {
          setStars(data.stars);
        }

        const rel = data.release;
        if (!rel) return;

        setRelease({
          tag: rel.tag,
          date: rel.date,
          windowsUrl: rel.windowsUrl,
          windowsSize: rel.windowsSize,
          windowsTag: rel.windowsTag,
          macosUrl: rel.macosUrl,
          macosSize: rel.macosSize,
          macosTag: rel.macosTag,
          linuxUrl: rel.linuxUrl,
          linuxTag: rel.linuxTag,
          androidUrl: rel.androidUrl,
          androidSize: rel.androidSize,
          androidTag: rel.androidTag,
          iosUrl: rel.iosUrl,
          iosSize: rel.iosSize,
          iosTag: rel.iosTag,
          iosAvailable: rel.iosAvailable,
        });

        const navWithUAD = navigator as Navigator & {
          userAgentData?: {
            getHighEntropyValues?: (
              hints: string[]
            ) => Promise<{ architecture?: string }>;
          };
        };
        navWithUAD.userAgentData
          ?.getHighEntropyValues?.(["architecture"])
          .then((h) => {
            if (!active) return;
            if (os === "windows" && h.architecture === "arm" && rel.windowsArmUrl) {
              setRelease((prev) => ({
                ...prev,
                windowsUrl: rel.windowsArmUrl!,
                windowsSize: rel.windowsArmSize,
              }));
            }
            if (os === "macos" && h.architecture === "x86" && rel.macosX86Url) {
              setRelease((prev) => ({
                ...prev,
                macosUrl: rel.macosX86Url!,
                macosSize: rel.macosX86Size,
              }));
            }
          })
          .catch(() => {});
      })
      .catch(() => {});

    return () => {
      active = false;
    };
  }, [os]);

  return { stars, release };
}
