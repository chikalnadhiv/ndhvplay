import { NextResponse } from "next/server";
import { getNeonAuthBaseUrl, getPool } from "@/lib/db";

interface AuthenticatedUser {
  id: string;
  email?: string;
}

async function resolveSessionUser(request: Request): Promise<AuthenticatedUser | null> {
  const baseUrl = getNeonAuthBaseUrl();
  if (!baseUrl) return null;

  const headers: Record<string, string> = {};
  const auth = request.headers.get("authorization");
  const cookie = request.headers.get("cookie");
  if (auth) headers["Authorization"] = auth;
  if (cookie) headers["Cookie"] = cookie;
  if (!auth && !cookie) return null;

  const res = await fetch(`${baseUrl}/get-session`, { headers });
  if (!res.ok) return null;
  const data = (await res.json().catch(() => null)) as { user?: AuthenticatedUser } | null;
  return data?.user?.id ? data.user : null;
}

async function ensureSyncTable() {
  const pool = getPool();
  await pool.query(`
    CREATE TABLE IF NOT EXISTS ndhvplay_user_sync (
      user_id TEXT PRIMARY KEY,
      data JSONB NOT NULL DEFAULT '{}'::jsonb,
      updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    )
  `);
}

export async function GET(request: Request) {
  try {
    const user = await resolveSessionUser(request);
    if (!user) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }
    await ensureSyncTable();
    const pool = getPool();
    const { rows } = await pool.query(
      `SELECT data, updated_at FROM ndhvplay_user_sync WHERE user_id = $1 LIMIT 1`,
      [user.id]
    );
    return NextResponse.json({
      ok: true,
      data: rows[0]?.data ?? null,
      updatedAt: rows[0]?.updated_at ?? null,
    });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Sync fetch failed";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function POST(request: Request) {
  try {
    const user = await resolveSessionUser(request);
    if (!user) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }
    const payload = (await request.json().catch(() => null)) as Record<string, unknown> | null;
    if (!payload) {
      return NextResponse.json({ error: "Invalid JSON body" }, { status: 400 });
    }

    const sanitized = {
      searchHistory: Array.isArray(payload.searchHistory) ? payload.searchHistory.slice(0, 15) : [],
      recentTracks: Array.isArray(payload.recentTracks) ? payload.recentTracks.slice(0, 25) : [],
      playlists: Array.isArray(payload.playlists) ? payload.playlists.slice(0, 50) : [],
      listeningStats: payload.listeningStats && typeof payload.listeningStats === "object" ? payload.listeningStats : {},
      songsPlayedCount: typeof payload.songsPlayedCount === "number" ? payload.songsPlayedCount : 0,
    };

    await ensureSyncTable();
    const pool = getPool();
    await pool.query(
      `
      INSERT INTO ndhvplay_user_sync (user_id, data, updated_at)
      VALUES ($1, $2::jsonb, NOW())
      ON CONFLICT (user_id)
      DO UPDATE SET data = EXCLUDED.data, updated_at = NOW()
      `,
      [user.id, JSON.stringify(sanitized)]
    );

    return NextResponse.json({ ok: true });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Sync save failed";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
