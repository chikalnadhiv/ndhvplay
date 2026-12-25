import { NextResponse } from "next/server";
import {
  ADMIN_COOKIE_NAME,
  createAdminSessionToken,
  getStoredAdminPasswordHash,
  isAdminAuthenticated,
  setStoredAdminPassword,
  verifyPasswordHash,
} from "@/lib/admin-auth";

export async function GET() {
  try {
    const [authenticated, storedHash] = await Promise.all([
      isAdminAuthenticated(),
      getStoredAdminPasswordHash(),
    ]);
    return NextResponse.json({
      authenticated,
      configured: Boolean(storedHash),
    });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Database error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function POST(request: Request) {
  try {
    const body = (await request.json().catch(() => ({}))) as {
      action?: "setup" | "login";
      password?: string;
    };

    const storedHash = await getStoredAdminPasswordHash();

    if (body.action === "setup") {
      if (storedHash) {
        return NextResponse.json(
          { error: "Password admin sudah pernah diatur" },
          { status: 400 }
        );
      }
      if (!body.password || body.password.length < 6) {
        return NextResponse.json(
          { error: "Password minimal 6 karakter" },
          { status: 400 }
        );
      }
      await setStoredAdminPassword(body.password);
    } else {
      if (!storedHash) {
        return NextResponse.json(
          { error: "Password admin belum diatur" },
          { status: 400 }
        );
      }
      if (!body.password || !verifyPasswordHash(body.password, storedHash)) {
        return NextResponse.json(
          { error: "Password admin salah" },
          { status: 401 }
        );
      }
    }

    const token = createAdminSessionToken();
    const res = NextResponse.json({ authenticated: true, configured: true });
    res.cookies.set(ADMIN_COOKIE_NAME, token, {
      httpOnly: true,
      sameSite: "lax",
      path: "/",
      maxAge: 60 * 60 * 12,
    });
    return res;
  } catch (error) {
    const message = error instanceof Error ? error.message : "Auth error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function PUT(request: Request) {
  try {
    if (!(await isAdminAuthenticated())) {
      return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
    }

    const body = (await request.json().catch(() => ({}))) as {
      currentPassword?: string;
      newPassword?: string;
    };

    if (!body.currentPassword || !body.newPassword) {
      return NextResponse.json(
        { error: "Password lama dan password baru wajib diisi" },
        { status: 400 }
      );
    }

    if (body.newPassword.length < 6) {
      return NextResponse.json(
        { error: "Password baru minimal 6 karakter" },
        { status: 400 }
      );
    }

    const storedHash = await getStoredAdminPasswordHash();
    if (!storedHash || !verifyPasswordHash(body.currentPassword, storedHash)) {
      return NextResponse.json(
        { error: "Password lama salah" },
        { status: 400 }
      );
    }

    await setStoredAdminPassword(body.newPassword);

    const token = createAdminSessionToken();
    const res = NextResponse.json({ ok: true });
    res.cookies.set(ADMIN_COOKIE_NAME, token, {
      httpOnly: true,
      sameSite: "lax",
      path: "/",
      maxAge: 60 * 60 * 12,
    });
    return res;
  } catch (error) {
    const message = error instanceof Error ? error.message : "Auth error";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}

export async function DELETE() {
  const res = NextResponse.json({ authenticated: false });
  res.cookies.delete(ADMIN_COOKIE_NAME);
  return res;
}
