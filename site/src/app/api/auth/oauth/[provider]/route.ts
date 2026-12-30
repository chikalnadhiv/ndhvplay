import crypto from "node:crypto";
import { NextResponse } from "next/server";
import { signOAuthState } from "@/lib/oauth-session";

export async function GET(
  request: Request,
  context: { params: Promise<{ provider: string }> }
) {
  const { provider } = await context.params;
  const url = new URL(request.url);
  const platform = url.searchParams.get("platform") || "android";
  const port = url.searchParams.get("port") || "";
  const deviceId = url.searchParams.get("deviceId") || "";

  const origin = `${url.protocol}//${url.host}`;
  const callbackUrl = `${origin}/api/auth/oauth/${provider}/callback`;

  const state = signOAuthState({
    provider,
    platform,
    port,
    deviceId,
    nonce: crypto.randomBytes(8).toString("hex"),
  });

  if (provider === "google") {
    const clientId = process.env.GOOGLE_CLIENT_ID;
    if (!clientId) {
      return new NextResponse(
        `<html><body style="font-family:sans-serif;background:#0c0a0e;color:#fff;padding:32px">
          <h2>Google Login Belum Dikonfigurasi</h2>
          <p>Tambahkan <code>GOOGLE_CLIENT_ID</code> dan <code>GOOGLE_CLIENT_SECRET</code> di file <code>.env</code> server, lalu set Redirect URI:</p>
          <pre style="background:#18151e;padding:12px;border-radius:8px">${callbackUrl}</pre>
        </body></html>`,
        { status: 500, headers: { "Content-Type": "text/html; charset=utf-8" } }
      );
    }
    const authUrl = new URL("https://accounts.google.com/o/oauth2/v2/auth");
    authUrl.searchParams.set("client_id", clientId);
    authUrl.searchParams.set("redirect_uri", callbackUrl);
    authUrl.searchParams.set("response_type", "code");
    authUrl.searchParams.set("scope", "openid email profile");
    authUrl.searchParams.set("prompt", "select_account");
    authUrl.searchParams.set("state", state);
    return NextResponse.redirect(authUrl.toString());
  }

  if (provider === "facebook") {
    const clientId = process.env.FACEBOOK_CLIENT_ID;
    if (!clientId) {
      return new NextResponse(
        `<html><body style="font-family:sans-serif;background:#0c0a0e;color:#fff;padding:32px">
          <h2>Facebook Login Belum Dikonfigurasi</h2>
          <p>Tambahkan <code>FACEBOOK_CLIENT_ID</code> dan <code>FACEBOOK_CLIENT_SECRET</code> di file <code>.env</code> server, lalu set Redirect URI:</p>
          <pre style="background:#18151e;padding:12px;border-radius:8px">${callbackUrl}</pre>
        </body></html>`,
        { status: 500, headers: { "Content-Type": "text/html; charset=utf-8" } }
      );
    }
    const authUrl = new URL("https://www.facebook.com/v19.0/dialog/oauth");
    authUrl.searchParams.set("client_id", clientId);
    authUrl.searchParams.set("redirect_uri", callbackUrl);
    authUrl.searchParams.set("scope", "email,public_profile");
    authUrl.searchParams.set("state", state);
    return NextResponse.redirect(authUrl.toString());
  }

  return NextResponse.json({ error: "Unsupported provider" }, { status: 400 });
}
