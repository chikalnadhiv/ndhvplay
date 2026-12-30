import crypto from "node:crypto";
import { getNeonAuthBaseUrl, getPool } from "@/lib/db";
import { buildAuthHeaders } from "@/lib/neon-auth";

export interface ResolvedUser {
  id: string;
  name: string;
  email: string;
  image?: string | null;
}

export interface ResolvedSession {
  user: ResolvedUser;
  token?: string;
}

export async function ensureOAuthSessionTable() {
  const pool = getPool();
  await pool.query(`
    CREATE TABLE IF NOT EXISTS ndhvplay_oauth_sessions (
      token TEXT PRIMARY KEY,
      user_id TEXT NOT NULL,
      provider TEXT NOT NULL,
      created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
      expires_at TIMESTAMPTZ NOT NULL
    )
  `);
}

export async function createOAuthSession(
  userId: string,
  provider: string
): Promise<string> {
  await ensureOAuthSessionTable();
  const token = crypto.randomBytes(32).toString("hex");
  const pool = getPool();
  await pool.query(
    `INSERT INTO ndhvplay_oauth_sessions (token, user_id, provider, expires_at)
     VALUES ($1, $2, $3, NOW() + INTERVAL '30 days')`,
    [token, userId, provider]
  );
  return token;
}

export async function deleteOAuthSession(token: string) {
  await ensureOAuthSessionTable();
  const pool = getPool();
  await pool.query(`DELETE FROM ndhvplay_oauth_sessions WHERE token = $1`, [
    token,
  ]);
}

export function extractBearerToken(request: Request): string | null {
  const auth = request.headers.get("authorization");
  if (!auth) return null;
  const match = auth.match(/^Bearer\s+(.+)$/i);
  return match ? match[1].trim() : null;
}

export async function resolveSessionFromRequest(
  request: Request
): Promise<
  | { ok: true; session: ResolvedSession }
  | { ok: false; status: number; error: string }
  | null
> {
  const bearer = extractBearerToken(request);
  if (bearer) {
    await ensureOAuthSessionTable();
    const pool = getPool();
    const { rows } = await pool.query(
      `SELECT u.id, u.name, u.email, u.image, COALESCE(u.banned, false) AS banned, u."banReason"
       FROM ndhvplay_oauth_sessions s
       JOIN neon_auth."user" u ON u.id = s.user_id
       WHERE s.token = $1 AND s.expires_at > NOW()
       LIMIT 1`,
      [bearer]
    );
    if (rows[0]) {
      if (rows[0].banned) {
        return {
          ok: false,
          status: 403,
          error:
            rows[0].banReason ||
            "Account has been deactivated by an administrator.",
        };
      }
      return {
        ok: true,
        session: {
          token: bearer,
          user: {
            id: rows[0].id,
            name: rows[0].name || "",
            email: rows[0].email || "",
            image: rows[0].image ?? null,
          },
        },
      };
    }
  }

  const baseUrl = getNeonAuthBaseUrl();
  if (!baseUrl) return null;

  const headers: Record<string, string> = {};
  const auth = request.headers.get("authorization");
  const cookie = request.headers.get("cookie");
  if (auth) headers.Authorization = auth;
  if (cookie) headers.Cookie = cookie;
  if (!auth && !cookie) return null;

  const res = await fetch(`${baseUrl}/get-session`, {
    method: "GET",
    headers: buildAuthHeaders(baseUrl, headers),
  });
  if (res.status === 401 || res.status === 403) {
    return { ok: false, status: res.status, error: "Unauthorized" };
  }
  if (!res.ok) {
    return { ok: false, status: res.status, error: "Session verification failed" };
  }
  const data = (await res.json().catch(() => null)) as {
    user?: ResolvedUser;
  } | null;
  if (!data?.user?.id) return null;

  const pool = getPool();
  const { rows } = await pool.query(
    `SELECT COALESCE(banned, false) AS banned, "banReason" FROM neon_auth."user" WHERE id = $1 LIMIT 1`,
    [data.user.id]
  );
  if (rows[0]?.banned) {
    return {
      ok: false,
      status: 403,
      error:
        rows[0].banReason ||
        "Account has been deactivated by an administrator.",
    };
  }
  return { ok: true, session: { user: data.user } };
}

export function signOAuthState(payload: Record<string, unknown>): string {
  const secret =
    process.env.OAUTH_STATE_SECRET ||
    process.env.ADMIN_PASSWORD ||
    "ndhvplay-oauth-state";
  const json = Buffer.from(JSON.stringify(payload)).toString("base64url");
  const sig = crypto
    .createHmac("sha256", secret)
    .update(json)
    .digest("base64url");
  return `${json}.${sig}`;
}

export function verifyOAuthState(
  state: string
): Record<string, unknown> | null {
  const [json, sig] = state.split(".");
  if (!json || !sig) return null;
  const secret =
    process.env.OAUTH_STATE_SECRET ||
    process.env.ADMIN_PASSWORD ||
    "ndhvplay-oauth-state";
  const expected = crypto
    .createHmac("sha256", secret)
    .update(json)
    .digest("base64url");
  if (sig !== expected) return null;
  try {
    return JSON.parse(Buffer.from(json, "base64url").toString("utf8"));
  } catch {
    return null;
  }
}
