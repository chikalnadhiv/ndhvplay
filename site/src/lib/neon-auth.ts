import { NextResponse } from "next/server";

export function authOrigin(baseUrl: string): string | undefined {
  try {
    return new URL(baseUrl).origin;
  } catch {
    return undefined;
  }
}

export function buildAuthHeaders(
  baseUrl: string,
  extra?: Record<string, string>
): HeadersInit {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...extra,
  };
  const origin = authOrigin(baseUrl);
  if (origin) {
    headers.Origin = origin;
  }
  return headers;
}

export function forwardAuthHeaders(
  upstream: Response,
  target: NextResponse
): void {
  const token = upstream.headers.get("set-auth-token");
  if (token) {
    target.headers.set("set-auth-token", token);
  }
  const getSetCookie = (
    upstream.headers as Headers & { getSetCookie?: () => string[] }
  ).getSetCookie;
  const cookies =
    typeof getSetCookie === "function"
      ? getSetCookie.call(upstream.headers)
      : upstream.headers.get("set-cookie")
        ? [upstream.headers.get("set-cookie") as string]
        : [];
  for (const cookie of cookies) {
    target.headers.append("set-cookie", cookie);
  }
}
