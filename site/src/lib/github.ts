"use client";

import { useEffect, useState } from "react";

export type DesktopOS = "windows" | "macos" | "linux" | null;

export interface ReleaseInfo {
  tag: string | null;
  date: string | null;
  windowsUrl: string;
  windowsSize: string;
  macosUrl: string;
  macosSize: string;
  linuxUrl: string;
}

const REPO = "chikalnadhiv/ndhvplay";
const LATEST_FALLBACK = `https://github.com/${REPO}/releases/latest`;

interface GitHubAsset {
  name: string;
  browser_download_url: string;
  size: number;
}

export function useDesktopOS(): DesktopOS {
  const [os, setOs] = useState<DesktopOS>(null);

  useEffect(() => {
    const ua =
      (navigator as Navigator & { userAgentData?: { platform?: string } })
        .userAgentData?.platform ||
      navigator.platform ||
      navigator.userAgent;
    if (/iPhone|iPad|Android/i.test(navigator.userAgent)) {
      setOs(null);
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
    windowsUrl: LATEST_FALLBACK,
    windowsSize: "Installer",
    macosUrl: LATEST_FALLBACK,
    macosSize: "Disk image",
    linuxUrl: LATEST_FALLBACK,
  });

  useEffect(() => {
    let active = true;

    fetch(`https://api.github.com/repos/${REPO}`, {
      headers: { Accept: "application/vnd.github+json" },
    })
      .then((r) => (r.ok ? r.json() : Promise.reject(r.status)))
      .then((data) => {
        if (active && typeof data.stargazers_count === "number") {
          setStars(data.stargazers_count);
        }
      })
      .catch(() => {});

    fetch(`https://api.github.com/repos/${REPO}/releases/latest`, {
      headers: { Accept: "application/vnd.github+json" },
    })
      .then((r) => (r.ok ? r.json() : Promise.reject(r.status)))
      .then((rel) => {
        if (!active || !rel?.tag_name) return;
        const assets: GitHubAsset[] = rel.assets || [];
        const find = (re: RegExp) => {
          const hits = assets.filter((a) => re.test(a.name));
          return hits.find((a) => a.name.startsWith("ndhvplay")) || hits[0];
        };

        const winX86 = find(/setup-[\d.]+\.exe$/i);
        const winArm = find(/setup-[\d.]+-arm64\.exe$/i);
        const macArm = find(/setup-[\d.]+-macos-aarch64\.dmg$/i);
        const macX86 = find(/setup-[\d.]+-macos-x86_64\.dmg$/i);

        const d = rel.published_at ? new Date(rel.published_at) : null;
        const formattedDate =
          d && !isNaN(d.getTime())
            ? d.toLocaleDateString("en-US", {
                month: "long",
                day: "numeric",
                year: "numeric",
              })
            : null;

        const fmtSize = (file?: GitHubAsset, fallback?: string) =>
          file ? `${(file.size / 1048576).toFixed(1)} MB` : fallback || "";

        setRelease({
          tag: rel.tag_name,
          date: formattedDate,
          windowsUrl: winX86?.browser_download_url || LATEST_FALLBACK,
          windowsSize: fmtSize(winX86, "Installer"),
          macosUrl: macArm?.browser_download_url || LATEST_FALLBACK,
          macosSize: fmtSize(macArm, "Disk image"),
          linuxUrl: LATEST_FALLBACK,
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
            if (os === "windows" && h.architecture === "arm" && winArm) {
              setRelease((prev) => ({
                ...prev,
                windowsUrl: winArm.browser_download_url,
                windowsSize: fmtSize(winArm, "Installer"),
              }));
            }
            if (os === "macos" && h.architecture === "x86" && macX86) {
              setRelease((prev) => ({
                ...prev,
                macosUrl: macX86.browser_download_url,
                macosSize: fmtSize(macX86, "Disk image"),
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
