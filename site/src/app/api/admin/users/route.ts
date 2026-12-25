import { NextResponse } from "next/server";
import { isAdminAuthenticated } from "@/lib/admin-auth";
import { getPool } from "@/lib/db";

export async function GET(request: Request) {
  try {
    if (!(await isAdminAuthenticated())) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }
    const { searchParams } = new URL(request.url);
    const q = (searchParams.get("q") || "").trim().toLowerCase();
    const status = searchParams.get("status") || "all";

    const pool = getPool();
    const { rows } = await pool.query(`
      SELECT
        u.id,
        u.name,
        u.email,
        u.role,
        COALESCE(u.banned, false) AS banned,
        u."banReason",
        u."emailVerified",
        u."createdAt",
        MAX(s."createdAt") AS "lastLoginAt",
        COUNT(s.id)::int AS "sessionCount"
      FROM neon_auth."user" u
      LEFT JOIN neon_auth."session" s ON s."userId" = u.id
      GROUP BY u.id
      ORDER BY u."createdAt" DESC
    `);

    const filtered = rows.filter((row) => {
      const matchesQuery =
        !q ||
        (row.name && String(row.name).toLowerCase().includes(q)) ||
        (row.email && String(row.email).toLowerCase().includes(q));
      const isBanned = Boolean(row.banned);
      const matchesStatus =
        status === "all" ||
        (status === "active" && !isBanned) ||
        (status === "disabled" && isBanned);
      return matchesQuery && matchesStatus;
    });

    return NextResponse.json({
      users: filtered,
      summary: {
        total: rows.length,
        active: rows.filter((r) => !r.banned).length,
        disabled: rows.filter((r) => Boolean(r.banned)).length,
        loggedIn: rows.filter((r) => r.sessionCount > 0).length,
      },
    });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Database error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
