import { NextResponse } from "next/server";

const REPO = "chikalnadhiv/ndhvplay";
const RELEASES_PAGE = `https://github.com/${REPO}/releases`;
const CACHE_TTL_MS = 5 * 60 * 1000;

interface GitHubAsset {
  name: string;
  browser_download_url: string;
  size: number;
}

interface GitHubRelease {
  tag_name: string;
  draft: boolean;
  prerelease: boolean;
  published_at: string | null;
  assets: GitHubAsset[];
}

export interface GitHubApiPayload {
  stars: number | null;
  release: {
    tag: string | null;
    date: string | null;
    windowsUrl: string;
    windowsArmUrl: string | null;
    windowsSize: string;
    windowsArmSize: string;
    windowsTag: string | null;
    macosUrl: string;
    macosX86Url: string | null;
    macosSize: string;
    macosX86Size: string;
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
  };
}

let cachedPayload: { data: GitHubApiPayload; expiresAt: number } | null = null;

function formatSize(asset?: GitHubAsset, fallback = ""): string {
  return asset ? `${(asset.size / 1048576).toFixed(1)} MB` : fallback;
}

function formatDate(iso: string | null | undefined): string | null {
  if (!iso) return null;
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return null;
  return d.toLocaleDateString("en-US", {
    month: "long",
    day: "numeric",
    year: "numeric",
  });
}

function findAssetAcrossReleases(
  releases: GitHubRelease[],
  re: RegExp
): { asset: GitHubAsset; tag: string } | null {
  for (const rel of releases) {
    const hits = (rel.assets || []).filter((a) => re.test(a.name));
    if (hits.length > 0) {
      const preferred = hits.find((a) => a.name.startsWith("ndhvplay")) || hits[0];
      return { asset: preferred, tag: rel.tag_name };
    }
  }
  return null;
}

function buildHeaders(): HeadersInit {
  const headers: Record<string, string> = {
    Accept: "application/vnd.github+json",
    "User-Agent": "ndhvplay-site",
  };
  const token = process.env.GITHUB_TOKEN?.trim();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  return headers;
}

export async function GET() {
  if (cachedPayload && Date.now() < cachedPayload.expiresAt) {
    return NextResponse.json(cachedPayload.data);
  }

  const headers = buildHeaders();

  try {
    const [repoRes, releasesRes] = await Promise.all([
      fetch(`https://api.github.com/repos/${REPO}`, {
        headers,
        next: { revalidate: 300 },
      }),
      fetch(`https://api.github.com/repos/${REPO}/releases?per_page=20`, {
        headers,
        next: { revalidate: 300 },
      }),
    ]);

    let stars: number | null = null;
    if (repoRes.ok) {
      const repoData = (await repoRes.json()) as { stargazers_count?: number };
      if (typeof repoData.stargazers_count === "number") {
        stars = repoData.stargazers_count;
      }
    }

    let releases: GitHubRelease[] = [];
    if (releasesRes.ok) {
      const raw = (await releasesRes.json()) as GitHubRelease[];
      const stable = raw.filter((r) => !r.draft && !r.prerelease);
      releases = stable.length > 0 ? stable : raw.filter((r) => !r.draft);
    }

    const latest = releases[0] ?? null;

    const winX86 = findAssetAcrossReleases(releases, /setup-[\d.]+\.exe$/i);
    const winArm = findAssetAcrossReleases(releases, /setup-[\d.]+-arm64\.exe$/i);
    const macArm =
      findAssetAcrossReleases(releases, /setup-[\d.]+-macos-aarch64\.dmg$/i) ||
      findAssetAcrossReleases(releases, /\.dmg$/i);
    const macX86 = findAssetAcrossReleases(
      releases,
      /setup-[\d.]+-macos-x86_64\.dmg$/i
    );
    const linux = findAssetAcrossReleases(
      releases,
      /\.(AppImage|deb|rpm)$/i
    );
    const android = findAssetAcrossReleases(releases, /\.apk$/i);
    const ios = findAssetAcrossReleases(releases, /\.ipa$/i);

    const payload: GitHubApiPayload = {
      stars,
      release: {
        tag: latest?.tag_name ?? null,
        date: formatDate(latest?.published_at),
        windowsUrl: winX86?.asset.browser_download_url || RELEASES_PAGE,
        windowsArmUrl: winArm?.asset.browser_download_url || null,
        windowsSize: formatSize(winX86?.asset, "Installer"),
        windowsArmSize: formatSize(winArm?.asset, "Installer"),
        windowsTag: winX86?.tag ?? null,
        macosUrl: macArm?.asset.browser_download_url || RELEASES_PAGE,
        macosX86Url: macX86?.asset.browser_download_url || null,
        macosSize: formatSize(macArm?.asset, "Disk image"),
        macosX86Size: formatSize(macX86?.asset, "Disk image"),
        macosTag: macArm?.tag ?? null,
        linuxUrl: linux?.asset.browser_download_url || RELEASES_PAGE,
        linuxTag: linux?.tag ?? null,
        androidUrl: android?.asset.browser_download_url || RELEASES_PAGE,
        androidSize: formatSize(android?.asset, "APK"),
        androidTag: android?.tag ?? null,
        iosUrl: ios?.asset.browser_download_url || RELEASES_PAGE,
        iosSize: formatSize(ios?.asset, "IPA"),
        iosTag: ios?.tag ?? null,
        iosAvailable: Boolean(ios),
      },
    };

    if (repoRes.ok || releasesRes.ok) {
      cachedPayload = {
        data: payload,
        expiresAt: Date.now() + CACHE_TTL_MS,
      };
    }

    return NextResponse.json(payload);
  } catch {
    if (cachedPayload) {
      return NextResponse.json(cachedPayload.data);
    }

    return NextResponse.json<GitHubApiPayload>({
      stars: null,
      release: {
        tag: null,
        date: null,
        windowsUrl: RELEASES_PAGE,
        windowsArmUrl: null,
        windowsSize: "Installer",
        windowsArmSize: "Installer",
        windowsTag: null,
        macosUrl: RELEASES_PAGE,
        macosX86Url: null,
        macosSize: "Disk image",
        macosX86Size: "Disk image",
        macosTag: null,
        linuxUrl: RELEASES_PAGE,
        linuxTag: null,
        androidUrl: RELEASES_PAGE,
        androidSize: "APK",
        androidTag: null,
        iosUrl: RELEASES_PAGE,
        iosSize: "IPA",
        iosTag: null,
        iosAvailable: false,
      },
    });
  }
}
