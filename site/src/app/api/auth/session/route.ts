import { NextResponse } from "next/server";
import { getNeonAuthBaseUrl, getPool } from "@/lib/db";
import { buildAuthHeaders } from "@/lib/neon-auth";

function forwardClientAuth(request: Request): Record<string, string> {
  const headers: Record<string, string> = {};
  const auth = request.headers.get("authorization");
  if (auth) headers.Authorization = auth;
  const cookie = request.headers.get("cookie");
  if (cookie) headers.Cookie = cookie;
  return headers;
}

export async function GET(request: Request) {
  try {
    const baseUrl = getNeonAuthBaseUrl();
    if (!baseUrl) {
      return NextResponse.json(
        { error: "NEON_AUTH_BASE_URL is not configured" },
        { status: 500 }
      );
    }

    const res = await fetch(`${baseUrl}/get-session`, {
      method: "GET",
      headers: buildAuthHeaders(baseUrl, forwardClientAuth(request)),
    });

    if (res.status === 401 || res.status === 403) {
      return NextResponse.json(null, { status: res.status });
    }
    if (!res.ok) {
      return NextResponse.json(
        { error: "Session verification failed" },
        { status: res.status }
      );
    }

    const data = await res.json().catch(() => null);
    if (!data?.user?.id) {
      return NextResponse.json(null, { status: 200 });
    }

    const pool = getPool();
    const { rows } = await pool.query(
      `SELECT COALESCE(banned, false) AS banned FROM neon_auth."user" WHERE id = $1 LIMIT 1`,
      [data.user.id]
    );
    if (rows[0]?.banned) {
      return NextResponse.json(
        { error: "Account has been deactivated by an administrator." },
        { status: 403 }
      );
    }

    return NextResponse.json(data);
  } catch (error) {
    const message =
      error instanceof Error ? error.message : "Session verification error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function DELETE(request: Request) {
  try {
    const baseUrl = getNeonAuthBaseUrl();
    if (!baseUrl) {
      return NextResponse.json({ ok: true });
    }
    await fetch(`${baseUrl}/sign-out`, {
      method: "POST",
      headers: buildAuthHeaders(baseUrl, forwardClientAuth(request)),
      body: JSON.stringify({}),
    }).catch(() => {});
    return NextResponse.json({ ok: true });
  } catch {
    return NextResponse.json({ ok: true });
  }
}
