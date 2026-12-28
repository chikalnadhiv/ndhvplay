import { getPool } from "@/lib/db";

export async function ensureDeviceTables() {
  const pool = getPool();
  await pool.query(`
    CREATE TABLE IF NOT EXISTS ndhvplay_user_devices (
      user_id TEXT NOT NULL,
      device_id TEXT NOT NULL,
      last_seen TIMESTAMPTZ NOT NULL DEFAULT NOW(),
      PRIMARY KEY (user_id, device_id)
    )
  `);
  await pool.query(`
    CREATE TABLE IF NOT EXISTS ndhvplay_banned_devices (
      device_id TEXT PRIMARY KEY,
      reason TEXT,
      banned_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    )
  `);
}

export async function getBannedDeviceReason(deviceId?: string | null): Promise<string | null> {
  const clean = deviceId?.trim();
  if (!clean) return null;
  await ensureDeviceTables();
  const pool = getPool();
  const { rows } = await pool.query(
    `SELECT reason FROM ndhvplay_banned_devices WHERE device_id = $1 LIMIT 1`,
    [clean]
  );
  if (rows.length === 0) return null;
  return rows[0].reason || "Perangkat ini telah diblokir oleh administrator.";
}

export async function recordUserDevice(userId?: string | null, deviceId?: string | null) {
  const uid = userId?.trim();
  const did = deviceId?.trim();
  if (!uid || !did) return;
  await ensureDeviceTables();
  const pool = getPool();
  await pool.query(
    `
    INSERT INTO ndhvplay_user_devices (user_id, device_id, last_seen)
    VALUES ($1, $2, NOW())
    ON CONFLICT (user_id, device_id)
    DO UPDATE SET last_seen = NOW()
    `,
    [uid, did]
  );
}

export async function setDevicesBannedForUser(userId: string, banned: boolean, reason: string | null) {
  await ensureDeviceTables();
  const pool = getPool();
  if (banned) {
    await pool.query(
      `
      INSERT INTO ndhvplay_banned_devices (device_id, reason, banned_at)
      SELECT device_id, $2, NOW()
      FROM ndhvplay_user_devices
      WHERE user_id = $1
      ON CONFLICT (device_id)
      DO UPDATE SET reason = EXCLUDED.reason, banned_at = NOW()
      `,
      [userId, reason || "Perangkat ini telah diblokir oleh administrator."]
    );
  } else {
    await pool.query(
      `
      DELETE FROM ndhvplay_banned_devices
      WHERE device_id IN (
        SELECT device_id FROM ndhvplay_user_devices WHERE user_id = $1
      )
      `,
      [userId]
    );
  }
}
