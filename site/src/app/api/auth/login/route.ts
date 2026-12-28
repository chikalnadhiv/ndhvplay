import { NextResponse } from "next/server";
import { getNeonAuthBaseUrl, getPool } from "@/lib/db";
import { getBannedDeviceReason, recordUserDevice } from "@/lib/device-ban";
import { buildAuthHeaders, forwardAuthHeaders } from "@/lib/neon-auth";

export async function POST(request: Request) {
  try {
    const baseUrl = getNeonAuthBaseUrl();
    if (!baseUrl) {
      return NextResponse.json(
        { error: "NEON_AUTH_BASE_URL is not configured" },
        { status: 500 }
      );
    }

    const { email, password, deviceId } = (await request.json()) as {
      email?: string;
      password?: string;
      deviceId?: string;
    };

    if (!email || !password) {
      return NextResponse.json(
        { error: "Email and password are required" },
        { status: 400 }
      );
    }

    const deviceBanReason = await getBannedDeviceReason(deviceId);
    if (deviceBanReason) {
      return NextResponse.json({ error: deviceBanReason }, { status: 403 });
    }

    const pool = getPool();
    const { rows } = await pool.query(
      `SELECT COALESCE(banned, false) AS banned, "banReason" FROM neon_auth."user" WHERE LOWER(email) = LOWER($1) LIMIT 1`,
      [email]
    );
    if (rows[0]?.banned) {
      return NextResponse.json(
        {
          error:
            rows[0].banReason ||
            "Akun Anda dinonaktifkan oleh administrator.",
        },
        { status: 403 }
      );
    }

    const res = await fetch(`${baseUrl}/sign-in/email`, {
      method: "POST",
      headers: buildAuthHeaders(baseUrl),
      body: JSON.stringify({ email, password }),
    });

    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      return NextResponse.json(
        { error: data.message || "Invalid email or password" },
        { status: res.status }
      );
    }

    const headerToken = res.headers.get("set-auth-token");
    const user = data.user ?? data;
    await recordUserDevice(user?.id, deviceId);
    const response = NextResponse.json({
      token: data.token ?? headerToken ?? undefined,
      user,
    });
    forwardAuthHeaders(res, response);
    return response;
  } catch (error) {
    const message = error instanceof Error ? error.message : "Login error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
