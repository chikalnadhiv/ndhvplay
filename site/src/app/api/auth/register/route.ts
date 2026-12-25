import { NextResponse } from "next/server";
import { getNeonAuthBaseUrl } from "@/lib/db";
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

    const { name, email, password } = (await request.json()) as {
      name?: string;
      email?: string;
      password?: string;
    };

    if (!name || !email || !password) {
      return NextResponse.json(
        { error: "Name, email, and password are required" },
        { status: 400 }
      );
    }

    const res = await fetch(`${baseUrl}/sign-up/email`, {
      method: "POST",
      headers: buildAuthHeaders(baseUrl),
      body: JSON.stringify({ name, email, password }),
    });

    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      return NextResponse.json(
        { error: data.message || "Registration failed" },
        { status: res.status }
      );
    }

    const headerToken = res.headers.get("set-auth-token");
    const response = NextResponse.json({
      token: data.token ?? headerToken ?? undefined,
      user: data.user ?? data,
    });
    forwardAuthHeaders(res, response);
    return response;
  } catch (error) {
    const message =
      error instanceof Error ? error.message : "Registration error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
