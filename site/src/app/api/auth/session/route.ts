import { NextResponse } from "next/server";
import { getNeonAuthBaseUrl } from "@/lib/db";
import { buildAuthHeaders } from "@/lib/neon-auth";
import {
  deleteOAuthSession,
  extractBearerToken,
  resolveSessionFromRequest,
} from "@/lib/oauth-session";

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
    const resolved = await resolveSessionFromRequest(request);
    if (!resolved) {
      return NextResponse.json(null, { status: 200 });
    }
    if (!resolved.ok) {
      if (resolved.status === 401) {
        return NextResponse.json(null, { status: 401 });
      }
      return NextResponse.json(
        { error: resolved.error },
        { status: resolved.status }
      );
    }
    return NextResponse.json(resolved.session);
  } catch (error) {
    const message =
      error instanceof Error ? error.message : "Session verification error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function DELETE(request: Request) {
  try {
    const bearer = extractBearerToken(request);
    if (bearer) {
      await deleteOAuthSession(bearer).catch(() => {});
    }
    const baseUrl = getNeonAuthBaseUrl();
    if (baseUrl) {
      await fetch(`${baseUrl}/sign-out`, {
        method: "POST",
        headers: buildAuthHeaders(baseUrl, forwardClientAuth(request)),
        body: JSON.stringify({}),
      }).catch(() => {});
    }
    return NextResponse.json({ ok: true });
  } catch {
    return NextResponse.json({ ok: true });
  }
}
