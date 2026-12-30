import crypto from "node:crypto";
import { NextResponse } from "next/server";
import { getPool } from "@/lib/db";
import { getBannedDeviceReason, recordUserDevice } from "@/lib/device-ban";
import { createOAuthSession, verifyOAuthState } from "@/lib/oauth-session";

function htmlError(title: string, message: string, status = 400) {
  return new NextResponse(
    `<html><body style="font-family:sans-serif;background:#0c0a0e;color:#f4f1f8;padding:32px;text-align:center">
      <h2 style="color:#e84a5f">${title}</h2>
      <p style="color:#b2acba">${message}</p>
    </body></html>`,
    { status, headers: { "Content-Type": "text/html; charset=utf-8" } }
  );
}

export async function GET(
  request: Request,
  context: { params: Promise<{ provider: string }> }
) {
  try {
    const { provider } = await context.params;
    const url = new URL(request.url);
    const code = url.searchParams.get("code");
    const stateRaw = url.searchParams.get("state") || "";
    const oauthErr = url.searchParams.get("error");

    if (oauthErr) {
      return htmlError("Login Dibatalkan", oauthErr, 400);
    }
    if (!code) {
      return htmlError("Kode OAuth Tidak Ditemukan", "Silakan ulangi proses login.", 400);
    }

    const state = verifyOAuthState(stateRaw);
    if (!state || state.provider !== provider) {
      return htmlError("State Tidak Valid", "Sesi OAuth kedaluwarsa atau tidak valid.", 400);
    }

    const platform = String(state.platform || "android");
    const port = String(state.port || "");
    const deviceId = String(state.deviceId || "");

    const origin = `${url.protocol}//${url.host}`;
    const callbackUrl = `${origin}/api/auth/oauth/${provider}/callback`;

    let email = "";
    let name = "";
    let picture: string | null = null;

    if (provider === "google") {
      const clientId = process.env.GOOGLE_CLIENT_ID || "";
      const clientSecret = process.env.GOOGLE_CLIENT_SECRET || "";
      const tokenRes = await fetch("https://oauth2.googleapis.com/token", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams({
          code,
          client_id: clientId,
          client_secret: clientSecret,
          redirect_uri: callbackUrl,
          grant_type: "authorization_code",
        }),
      });
      const tokenJson = await tokenRes.json().catch(() => ({}));
      if (!tokenRes.ok || !tokenJson.access_token) {
        return htmlError(
          "Gagal Login Google",
          tokenJson.error_description || tokenJson.error || "Token exchange gagal",
          400
        );
      }
      const userRes = await fetch("https://www.googleapis.com/oauth2/v2/userinfo", {
        headers: { Authorization: `Bearer ${tokenJson.access_token}` },
      });
      const userJson = await userRes.json().catch(() => ({}));
      email = String(userJson.email || "").trim();
      name = String(userJson.name || email.split("@")[0] || "User Google").trim();
      picture = userJson.picture ? String(userJson.picture) : null;
    } else if (provider === "facebook") {
      const clientId = process.env.FACEBOOK_CLIENT_ID || "";
      const clientSecret = process.env.FACEBOOK_CLIENT_SECRET || "";
      const tokenUrl = new URL("https://graph.facebook.com/v19.0/oauth/access_token");
      tokenUrl.searchParams.set("client_id", clientId);
      tokenUrl.searchParams.set("client_secret", clientSecret);
      tokenUrl.searchParams.set("redirect_uri", callbackUrl);
      tokenUrl.searchParams.set("code", code);

      const tokenRes = await fetch(tokenUrl.toString());
      const tokenJson = await tokenRes.json().catch(() => ({}));
      if (!tokenRes.ok || !tokenJson.access_token) {
        return htmlError(
          "Gagal Login Facebook",
          tokenJson.error?.message || "Token exchange gagal",
          400
        );
      }
      const meUrl = new URL("https://graph.facebook.com/me");
      meUrl.searchParams.set("fields", "id,name,email,picture.type(large)");
      meUrl.searchParams.set("access_token", tokenJson.access_token);
      const userRes = await fetch(meUrl.toString());
      const userJson = await userRes.json().catch(() => ({}));
      const fbId = String(userJson.id || "");
      email = String(userJson.email || (fbId ? `fb_${fbId}@facebook.ndhvplay.local` : "")).trim();
      name = String(userJson.name || "User Facebook").trim();
      picture = userJson.picture?.data?.url ? String(userJson.picture.data.url) : null;
    } else {
      return htmlError("Provider Tidak Didukung", provider, 400);
    }

    if (!email) {
      return htmlError("Email Tidak Tersedia", "Akun tidak memiliki email yang dapat digunakan.", 400);
    }

    const deviceBanReason = await getBannedDeviceReason(deviceId || undefined);
    if (deviceBanReason) {
      return htmlError("Perangkat Diblokir", deviceBanReason, 403);
    }

    const pool = getPool();
    const existing = await pool.query(
      `SELECT id, name, email, image, COALESCE(banned, false) AS banned, "banReason"
       FROM neon_auth."user" WHERE LOWER(email) = LOWER($1) LIMIT 1`,
      [email]
    );

    let user: { id: string; name: string; email: string; image?: string | null };
    if (existing.rows[0]) {
      const row = existing.rows[0];
      if (row.banned) {
        return htmlError(
          "Akun Dinonaktifkan",
          row.banReason || "Akun Anda dinonaktifkan oleh administrator.",
          403
        );
      }
      user = {
        id: row.id,
        name: row.name || name,
        email: row.email,
        image: row.image ?? picture,
      };
    } else {
      const newId = crypto.randomUUID();
      await pool.query(
        `INSERT INTO neon_auth."user" (id, name, email, "emailVerified", image, role, banned, "createdAt", "updatedAt")
         VALUES ($1, $2, $3, true, $4, 'user', false, NOW(), NOW())`,
        [newId, name, email, picture]
      );
      user = { id: newId, name, email, image: picture };
    }

    await recordUserDevice(user.id, deviceId || undefined);
    const token = await createOAuthSession(user.id, provider);

    if (platform === "desktop" && /^\d+$/.test(port)) {
      const desktopTarget = new URL(`http://127.0.0.1:${port}/callback`);
      desktopTarget.searchParams.set("token", token);
      desktopTarget.searchParams.set("id", user.id);
      desktopTarget.searchParams.set("name", user.name);
      desktopTarget.searchParams.set("email", user.email);
      return NextResponse.redirect(desktopTarget.toString());
    }

    if (platform === "android") {
      const deepLink = new URL("ndhvplay://auth");
      deepLink.searchParams.set("token", token);
      deepLink.searchParams.set("id", user.id);
      deepLink.searchParams.set("name", user.name);
      deepLink.searchParams.set("email", user.email);
      const href = deepLink.toString();
      return new NextResponse(
        `<html><head><meta http-equiv="refresh" content="0;url=${href}"></head>
        <body style="font-family:sans-serif;background:#0c0a0e;color:#f4f1f8;padding:32px;text-align:center">
          <h2>Login Berhasil</h2>
          <p style="color:#b2acba">Mengalihkan kembali ke aplikasi ndhvplay...</p>
          <a href="${href}" style="display:inline-block;margin-top:16px;padding:12px 24px;background:#e84a5f;color:#fff;border-radius:10px;text-decoration:none;font-weight:bold">Buka ndhvplay</a>
          <script>window.location.href = ${JSON.stringify(href)};</script>
        </body></html>`,
        { status: 200, headers: { "Content-Type": "text/html; charset=utf-8" } }
      );
    }

    const webRes = NextResponse.redirect(`${origin}/`);
    webRes.headers.set("set-auth-token", token);
    return webRes;
  } catch (error) {
    const message = error instanceof Error ? error.message : "OAuth error";
    return htmlError("Terjadi Kesalahan", message, 500);
  }
}
