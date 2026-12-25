import crypto from "node:crypto";
import fs from "node:fs";
import path from "node:path";
import { cookies } from "next/headers";
import { getPool } from "@/lib/db";

export const ADMIN_COOKIE_NAME = "ndhvplay_admin_session";

function resolveEnv(key: string): string | undefined {
  if (process.env[key]) return process.env[key];
  const candidates = [
    path.resolve(process.cwd(), ".env.local"),
    path.resolve(process.cwd(), ".env"),
    path.resolve(process.cwd(), "..", ".env"),
  ];
  for (const file of candidates) {
    if (!fs.existsSync(file)) continue;
    const content = fs.readFileSync(file, "utf8");
    const match = content.match(new RegExp(`^${key}="?([^\\r\\n"]+)"?`, "m"));
    if (match?.[1]) return match[1];
  }
  return undefined;
}

function getSigningSecret(): string {
  return resolveEnv("DATABASE_URL") || "ndhvplay-admin-signing-key";
}

export function hashPassword(password: string): string {
  const salt = crypto.randomBytes(16).toString("hex");
  const derived = crypto.scryptSync(password, salt, 64).toString("hex");
  return `${salt}:${derived}`;
}

export function verifyPasswordHash(password: string, stored: string): boolean {
  const [salt, keyHex] = stored.split(":");
  if (!salt || !keyHex) return false;
  const derived = crypto.scryptSync(password, salt, 64);
  const keyBuf = Buffer.from(keyHex, "hex");
  if (derived.length !== keyBuf.length) return false;
  return crypto.timingSafeEqual(derived, keyBuf);
}

async function ensureAdminTable(): Promise<void> {
  const pool = getPool();
  await pool.query(`
    CREATE TABLE IF NOT EXISTS public.admin_settings (
      id TEXT PRIMARY KEY,
      password_hash TEXT NOT NULL,
      updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    )
  `);
}

export async function getStoredAdminPasswordHash(): Promise<string | null> {
  await ensureAdminTable();
  const pool = getPool();
  const { rows } = await pool.query<{ password_hash: string }>(
    `SELECT password_hash FROM public.admin_settings WHERE id = 'default' LIMIT 1`
  );
  return rows[0]?.password_hash ?? null;
}

export async function setStoredAdminPassword(password: string): Promise<void> {
  await ensureAdminTable();
  const pool = getPool();
  const hash = hashPassword(password);
  await pool.query(
    `
    INSERT INTO public.admin_settings (id, password_hash, updated_at)
    VALUES ('default', $1, NOW())
    ON CONFLICT (id) DO UPDATE
    SET password_hash = EXCLUDED.password_hash,
        updated_at = NOW()
    `,
    [hash]
  );
}

export function createAdminSessionToken(): string {
  const exp = Date.now() + 1000 * 60 * 60 * 12; // 12 hours
  const payload = String(exp);
  const sig = crypto
    .createHmac("sha256", getSigningSecret())
    .update(payload)
    .digest("hex");
  return `${payload}.${sig}`;
}

export function verifyAdminSessionToken(token: string | undefined): boolean {
  if (!token) return false;
  const parts = token.split(".");
  if (parts.length !== 2) return false;
  const [payload, sig] = parts;
  const exp = Number(payload);
  if (!Number.isFinite(exp) || Date.now() > exp) return false;
  const expected = crypto
    .createHmac("sha256", getSigningSecret())
    .update(payload)
    .digest("hex");
  const sigBuf = Buffer.from(sig);
  const expBuf = Buffer.from(expected);
  if (sigBuf.length !== expBuf.length) return false;
  return crypto.timingSafeEqual(sigBuf, expBuf);
}

export async function isAdminAuthenticated(): Promise<boolean> {
  const cookieStore = await cookies();
  const token = cookieStore.get(ADMIN_COOKIE_NAME)?.value;
  return verifyAdminSessionToken(token);
}
