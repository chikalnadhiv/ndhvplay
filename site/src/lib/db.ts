import fs from "node:fs";
import path from "node:path";
import { Pool } from "pg";

function resolveEnvVar(key: string): string | undefined {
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

const globalForPg = globalThis as unknown as { pgPool?: Pool };

export function getPool(): Pool {
  if (!globalForPg.pgPool) {
    const connectionString = resolveEnvVar("DATABASE_URL");
    if (!connectionString) {
      throw new Error("DATABASE_URL is not configured");
    }
    globalForPg.pgPool = new Pool({ connectionString });
  }
  return globalForPg.pgPool;
}

export function getNeonAuthBaseUrl(): string | undefined {
  return resolveEnvVar("NEON_AUTH_BASE_URL");
}
