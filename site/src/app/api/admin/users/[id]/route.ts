import { NextResponse } from "next/server";
import { isAdminAuthenticated } from "@/lib/admin-auth";
import { getPool } from "@/lib/db";
import { setDevicesBannedForUser } from "@/lib/device-ban";

export async function GET(
  _request: Request,
  context: { params: Promise<{ id: string }> }
) {
  try {
    if (!(await isAdminAuthenticated())) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }
    const { id } = await context.params;
    const pool = getPool();

    const userRes = await pool.query(
      `SELECT id, name, email, role, COALESCE(banned, false) AS banned, "banReason", "createdAt"
       FROM neon_auth."user" WHERE id = $1 LIMIT 1`,
      [id]
    );
    if (userRes.rows.length === 0) {
      return NextResponse.json({ error: "User not found" }, { status: 404 });
    }

    await pool.query(`
      CREATE TABLE IF NOT EXISTS ndhvplay_user_sync (
        user_id TEXT PRIMARY KEY,
        data JSONB NOT NULL DEFAULT '{}'::jsonb,
        updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
      )
    `);

    const syncRes = await pool.query(
      `SELECT data, updated_at FROM ndhvplay_user_sync WHERE user_id = $1 LIMIT 1`,
      [id]
    );

    return NextResponse.json({
      user: userRes.rows[0],
      syncData: syncRes.rows[0]?.data ?? null,
      syncUpdatedAt: syncRes.rows[0]?.updated_at ?? null,
    });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Database error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function PATCH(
  request: Request,
  context: { params: Promise<{ id: string }> }
) {
  try {
    if (!(await isAdminAuthenticated())) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }
    const { id } = await context.params;
    const body = (await request.json()) as {
      active?: boolean;
      reason?: string;
    };

    if (typeof body.active !== "boolean") {
      return NextResponse.json(
        { error: "Missing boolean field 'active'" },
        { status: 400 }
      );
    }

    const banned = !body.active;
    const banReason = banned
      ? body.reason?.trim() || "Deactivated by administrator"
      : null;

    const pool = getPool();
    const { rows } = await pool.query(
      `
      UPDATE neon_auth."user"
      SET banned = $1,
          "banReason" = $2,
          "updatedAt" = NOW()
      WHERE id = $3
      RETURNING id, name, email, COALESCE(banned, false) AS banned, "banReason", "updatedAt"
      `,
      [banned, banReason, id]
    );

    if (rows.length === 0) {
      return NextResponse.json({ error: "User not found" }, { status: 404 });
    }

    if (banned) {
      await pool.query(
        `DELETE FROM neon_auth."session" WHERE "userId" = $1`,
        [id]
      );
    }
    await setDevicesBannedForUser(id, banned, banReason);

    return NextResponse.json({ user: rows[0] });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Database error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
