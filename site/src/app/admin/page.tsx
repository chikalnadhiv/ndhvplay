"use client";

import { useCallback, useEffect, useState } from "react";
import Link from "next/link";
import {
  ArrowLeft,
  RefreshCw,
  Search,
  UserCheck,
  UserX,
  Shield,
  Lock,
  LogOut,
  KeyRound,
  X,
  Music,
  History,
  ListMusic,
  BarChart3,
} from "lucide-react";

interface AdminUser {
  id: string;
  name: string | null;
  email: string;
  role: string | null;
  banned: boolean;
  banReason: string | null;
  emailVerified: boolean;
  createdAt: string;
  lastLoginAt: string | null;
  sessionCount: number;
}

interface Summary {
  total: number;
  active: number;
  disabled: number;
  loggedIn: number;
}

interface SyncTrack {
  id?: string;
  title?: string;
  artist?: string;
  durationSec?: number;
  count?: number;
}

interface SyncPlaylist {
  id?: string;
  name?: string;
  tracks?: SyncTrack[];
}

interface UserSyncData {
  searchHistory?: string[];
  recentTracks?: SyncTrack[];
  playlists?: SyncPlaylist[];
  songsPlayedCount?: number;
  listeningStats?: {
    totalSeconds?: number;
    artists?: Record<string, number>;
    tracks?: SyncTrack[];
  };
}

export default function AdminPage() {
  const [authChecked, setAuthChecked] = useState(false);
  const [configured, setConfigured] = useState(true);
  const [authenticated, setAuthenticated] = useState(false);
  const [password, setPassword] = useState("");
  const [confirmSetup, setConfirmSetup] = useState("");
  const [authError, setAuthError] = useState<string | null>(null);
  const [authLoading, setAuthLoading] = useState(false);

  const [showChangePw, setShowChangePw] = useState(false);
  const [currentPw, setCurrentPw] = useState("");
  const [newPw, setNewPw] = useState("");
  const [confirmNewPw, setConfirmNewPw] = useState("");
  const [pwLoading, setPwLoading] = useState(false);
  const [pwMsg, setPwMsg] = useState<{
    type: "ok" | "err";
    text: string;
  } | null>(null);

  const [users, setUsers] = useState<AdminUser[]>([]);
  const [summary, setSummary] = useState<Summary>({
    total: 0,
    active: 0,
    disabled: 0,
    loggedIn: 0,
  });
  const [query, setQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState<"all" | "active" | "disabled">(
    "all"
  );
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [updatingId, setUpdatingId] = useState<string | null>(null);

  const [detailUser, setDetailUser] = useState<AdminUser | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailSync, setDetailSync] = useState<UserSyncData | null>(null);
  const [detailUpdatedAt, setDetailUpdatedAt] = useState<string | null>(null);
  const [detailError, setDetailError] = useState<string | null>(null);

  const openUserDetail = async (u: AdminUser) => {
    setDetailUser(u);
    setDetailLoading(true);
    setDetailError(null);
    setDetailSync(null);
    setDetailUpdatedAt(null);
    try {
      const res = await fetch(`/api/admin/users/${encodeURIComponent(u.id)}`, {
        cache: "no-store",
      });
      const data = await res.json();
      if (!res.ok) {
        throw new Error(data.error || "Gagal memuat detail penggunaan");
      }
      setDetailSync(data.syncData || null);
      setDetailUpdatedAt(data.syncUpdatedAt || null);
    } catch (err) {
      setDetailError(
        err instanceof Error ? err.message : "Gagal memuat detail penggunaan"
      );
    } finally {
      setDetailLoading(false);
    }
  };

  useEffect(() => {
    fetch("/api/admin/auth", { cache: "no-store" })
      .then((r) => r.json())
      .then((d) => {
        setAuthenticated(Boolean(d.authenticated));
        setConfigured(Boolean(d.configured));
      })
      .catch(() => {
        setAuthenticated(false);
      })
      .finally(() => setAuthChecked(true));
  }, []);

  const loadUsers = useCallback(async () => {
    if (!authenticated) return;
    setLoading(true);
    setError(null);
    try {
      const params = new URLSearchParams();
      if (query.trim()) params.set("q", query.trim());
      if (statusFilter !== "all") params.set("status", statusFilter);
      const res = await fetch(`/api/admin/users?${params.toString()}`, {
        cache: "no-store",
      });
      if (res.status === 401) {
        setAuthenticated(false);
        return;
      }
      const data = await res.json();
      if (!res.ok) {
        throw new Error(data.error || "Failed to load users");
      }
      setUsers(data.users || []);
      setSummary(
        data.summary || { total: 0, active: 0, disabled: 0, loggedIn: 0 }
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load users");
    } finally {
      setLoading(false);
    }
  }, [authenticated, query, statusFilter]);

  useEffect(() => {
    if (!authenticated) return;
    const timer = setTimeout(() => {
      loadUsers();
    }, 150);
    return () => clearTimeout(timer);
  }, [authenticated, loadUsers]);

  const handleAuthSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setAuthError(null);

    if (!configured && password !== confirmSetup) {
      setAuthError("Konfirmasi password tidak cocok");
      return;
    }

    setAuthLoading(true);
    try {
      const res = await fetch("/api/admin/auth", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          action: configured ? "login" : "setup",
          password,
        }),
      });
      const data = await res.json();
      if (!res.ok) {
        throw new Error(data.error || "Gagal memproses permintaan");
      }
      setPassword("");
      setConfirmSetup("");
      setConfigured(true);
      setAuthenticated(true);
    } catch (err) {
      setAuthError(
        err instanceof Error ? err.message : "Gagal memproses permintaan"
      );
    } finally {
      setAuthLoading(false);
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setPwMsg(null);
    if (newPw !== confirmNewPw) {
      setPwMsg({ type: "err", text: "Konfirmasi password baru tidak cocok" });
      return;
    }
    setPwLoading(true);
    try {
      const res = await fetch("/api/admin/auth", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          currentPassword: currentPw,
          newPassword: newPw,
        }),
      });
      const data = await res.json();
      if (!res.ok) {
        throw new Error(data.error || "Gagal mengganti password");
      }
      setCurrentPw("");
      setNewPw("");
      setConfirmNewPw("");
      setPwMsg({ type: "ok", text: "Password admin berhasil diperbarui." });
    } catch (err) {
      setPwMsg({
        type: "err",
        text: err instanceof Error ? err.message : "Gagal mengganti password",
      });
    } finally {
      setPwLoading(false);
    }
  };

  const handleAdminLogout = async () => {
    await fetch("/api/admin/auth", { method: "DELETE" });
    setAuthenticated(false);
    setUsers([]);
  };

  const toggleAccount = async (user: AdminUser) => {
    setUpdatingId(user.id);
    setError(null);
    try {
      const res = await fetch(`/api/admin/users/${user.id}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          active: user.banned,
        }),
      });
      if (res.status === 401) {
        setAuthenticated(false);
        return;
      }
      const data = await res.json();
      if (!res.ok) {
        throw new Error(data.error || "Failed to update account status");
      }
      await loadUsers();
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to update account status"
      );
    } finally {
      setUpdatingId(null);
    }
  };

  const fmtDate = (iso: string | null) => {
    if (!iso) return "Belum pernah";
    const d = new Date(iso);
    if (isNaN(d.getTime())) return "—";
    return d.toLocaleString("id-ID", {
      day: "2-digit",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  if (!authChecked) {
    return (
      <div className="grid min-h-screen place-items-center bg-[#09090b] text-sm text-[#71717a]">
        Memeriksa sesi admin...
      </div>
    );
  }

  if (!authenticated) {
    return (
      <div className="grid min-h-screen place-items-center bg-[#09090b] px-4 text-[#ededed]">
        <div className="w-full max-w-sm rounded-xl border border-white/[0.1] bg-[#111113] p-6">
          <Link
            href="/"
            className="inline-flex items-center gap-1.5 text-xs text-[#a1a1aa] hover:text-white"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            <span>Kembali ke ndhvplay</span>
          </Link>

          <div className="mt-5 flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg border border-[#ef4444]/30 bg-[#ef4444]/10 text-[#ef4444]">
              <Lock className="h-4 w-4" />
            </div>
            <div>
              <h1 className="font-display text-lg font-bold text-white">
                {configured ? "Admin Access Only" : "Setup Password Admin"}
              </h1>
              <p className="text-xs text-[#71717a]">
                {configured
                  ? "Halaman ini khusus untuk administrator."
                  : "Buat password admin pertama kali (disimpan di database)."}
              </p>
            </div>
          </div>

          <form onSubmit={handleAuthSubmit} className="mt-6 space-y-3.5">
            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                {configured ? "Password Admin" : "Password Admin Baru"}
              </label>
              <input
                type="password"
                required
                minLength={6}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Minimal 6 karakter"
                className="mt-1.5 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
              />
            </div>

            {!configured && (
              <div>
                <label className="block font-mono text-xs text-[#a1a1aa]">
                  Konfirmasi Password
                </label>
                <input
                  type="password"
                  required
                  minLength={6}
                  value={confirmSetup}
                  onChange={(e) => setConfirmSetup(e.target.value)}
                  placeholder="Ulangi password admin"
                  className="mt-1.5 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
                />
              </div>
            )}

            {authError && (
              <div className="rounded-lg border border-[#ef4444]/40 bg-[#ef4444]/10 px-3 py-2 text-xs text-[#fca5a5]">
                {authError}
              </div>
            )}

            <button
              type="submit"
              disabled={authLoading}
              className="w-full rounded-lg bg-[#ef4444] py-2.5 text-sm font-semibold text-white transition hover:bg-[#dc2626] disabled:opacity-50"
            >
              {authLoading
                ? "Memproses..."
                : configured
                  ? "Masuk sebagai Admin"
                  : "Simpan & Masuk"}
            </button>
          </form>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#09090b] text-[#ededed]">
      <header className="border-b border-white/[0.08] bg-[#09090b]">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between px-5 sm:px-8">
          <div className="flex items-center gap-3">
            <Link
              href="/"
              className="inline-flex items-center gap-1.5 text-xs font-medium text-[#a1a1aa] transition hover:text-white"
            >
              <ArrowLeft className="h-3.5 w-3.5" />
              <span>ndhvplay</span>
            </Link>
            <span className="text-white/20">/</span>
            <span className="inline-flex items-center gap-1.5 font-mono text-xs font-medium text-white">
              <Shield className="h-3.5 w-3.5 text-[#ef4444]" />
              Admin
            </span>
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => {
                setShowChangePw((v) => !v);
                setPwMsg(null);
              }}
              className="inline-flex items-center gap-1.5 rounded-md border border-white/10 px-3 py-1.5 text-xs font-medium text-[#d4d4d8] transition hover:border-white/25 hover:text-white"
            >
              <KeyRound className="h-3.5 w-3.5" />
              <span>Ganti Password</span>
            </button>
            <button
              type="button"
              onClick={loadUsers}
              disabled={loading}
              className="inline-flex items-center gap-1.5 rounded-md border border-white/10 bg-white/[0.04] px-3 py-1.5 text-xs font-medium text-white transition hover:bg-white/[0.08] disabled:opacity-50"
            >
              <RefreshCw
                className={`h-3.5 w-3.5 ${loading ? "animate-spin" : ""}`}
              />
              <span>Refresh</span>
            </button>
            <button
              type="button"
              onClick={handleAdminLogout}
              className="inline-flex items-center gap-1.5 rounded-md border border-white/10 px-3 py-1.5 text-xs font-medium text-[#a1a1aa] transition hover:border-white/25 hover:text-white"
            >
              <LogOut className="h-3.5 w-3.5" />
              <span>Keluar</span>
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-5 py-10 sm:px-8">
        {showChangePw && (
          <div className="mb-8 rounded-xl border border-white/[0.1] bg-[#111113] p-6">
            <div className="flex items-center justify-between">
              <div>
                <h2 className="font-display text-base font-bold text-white">
                  Ganti Password Admin
                </h2>
                <p className="text-xs text-[#71717a]">
                  Password disimpan dalam bentuk hash di database Postgres.
                </p>
              </div>
              <button
                type="button"
                onClick={() => setShowChangePw(false)}
                className="font-mono text-xs text-[#71717a] hover:text-white"
              >
                Tutup
              </button>
            </div>

            <form
              onSubmit={handleChangePassword}
              className="mt-4 grid gap-3 sm:grid-cols-4 sm:items-end"
            >
              <div>
                <label className="block font-mono text-xs text-[#a1a1aa]">
                  Password Lama
                </label>
                <input
                  type="password"
                  required
                  value={currentPw}
                  onChange={(e) => setCurrentPw(e.target.value)}
                  className="mt-1 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
                />
              </div>
              <div>
                <label className="block font-mono text-xs text-[#a1a1aa]">
                  Password Baru
                </label>
                <input
                  type="password"
                  required
                  minLength={6}
                  value={newPw}
                  onChange={(e) => setNewPw(e.target.value)}
                  className="mt-1 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
                />
              </div>
              <div>
                <label className="block font-mono text-xs text-[#a1a1aa]">
                  Konfirmasi Baru
                </label>
                <input
                  type="password"
                  required
                  minLength={6}
                  value={confirmNewPw}
                  onChange={(e) => setConfirmNewPw(e.target.value)}
                  className="mt-1 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
                />
              </div>
              <button
                type="submit"
                disabled={pwLoading}
                className="rounded-lg bg-[#ef4444] px-4 py-2 text-sm font-semibold text-white transition hover:bg-[#dc2626] disabled:opacity-50"
              >
                {pwLoading ? "Menyimpan..." : "Simpan Password"}
              </button>
            </form>

            {pwMsg && (
              <div
                className={`mt-3 rounded-lg border px-3 py-2 text-xs ${
                  pwMsg.type === "ok"
                    ? "border-emerald-500/40 bg-emerald-500/10 text-emerald-300"
                    : "border-[#ef4444]/40 bg-[#ef4444]/10 text-[#fca5a5]"
                }`}
              >
                {pwMsg.text}
              </div>
            )}
          </div>
        )}

        <div>
          <p className="font-mono text-xs tracking-widest text-[#ef4444] uppercase">
            User Management
          </p>
          <h1 className="mt-1 font-display text-2xl font-bold tracking-tight text-white sm:text-3xl">
            Data User &amp; Status Akun
          </h1>
          <p className="mt-1.5 text-sm text-[#a1a1aa]">
            Kelola akun yang sudah melakukan registrasi dan login di ndhvplay.
          </p>
        </div>

        {/* Summary Cards */}
        <div className="mt-8 grid grid-cols-2 gap-px overflow-hidden rounded-xl border border-white/[0.08] bg-white/[0.08] sm:grid-cols-4">
          <div className="bg-[#09090b] p-5">
            <div className="font-mono text-xs text-[#71717a]">Total User</div>
            <div className="mt-1 font-display text-2xl font-bold text-white">
              {summary.total}
            </div>
          </div>
          <div className="bg-[#09090b] p-5">
            <div className="font-mono text-xs text-[#71717a]">Akun Aktif</div>
            <div className="mt-1 font-display text-2xl font-bold text-emerald-400">
              {summary.active}
            </div>
          </div>
          <div className="bg-[#09090b] p-5">
            <div className="font-mono text-xs text-[#71717a]">
              Dinonaktifkan
            </div>
            <div className="mt-1 font-display text-2xl font-bold text-[#ef4444]">
              {summary.disabled}
            </div>
          </div>
          <div className="bg-[#09090b] p-5">
            <div className="font-mono text-xs text-[#71717a]">
              Pernah Login
            </div>
            <div className="mt-1 font-display text-2xl font-bold text-white">
              {summary.loggedIn}
            </div>
          </div>
        </div>

        {/* Filters */}
        <div className="mt-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="relative w-full sm:max-w-xs">
            <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-[#71717a]" />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Cari nama atau email..."
              className="w-full rounded-lg border border-white/[0.1] bg-[#111113] py-2 pr-3 pl-9 text-sm text-white placeholder-[#71717a] outline-none focus:border-white/30"
            />
          </div>

          <div className="flex gap-1.5">
            {(["all", "active", "disabled"] as const).map((st) => (
              <button
                key={st}
                type="button"
                onClick={() => setStatusFilter(st)}
                className={`rounded-md border px-3 py-1.5 font-mono text-xs capitalize transition ${
                  statusFilter === st
                    ? "border-white bg-white text-[#09090b]"
                    : "border-white/[0.08] bg-[#111113] text-[#a1a1aa] hover:text-white"
                }`}
              >
                {st === "all"
                  ? "Semua"
                  : st === "active"
                    ? "Aktif"
                    : "Nonaktif"}
              </button>
            ))}
          </div>
        </div>

        {error && (
          <div className="mt-4 rounded-lg border border-[#ef4444]/40 bg-[#ef4444]/10 px-4 py-3 text-sm text-[#fca5a5]">
            {error}
          </div>
        )}

        {/* Users Table */}
        <div className="mt-5 overflow-x-auto rounded-xl border border-white/[0.08] bg-[#111113]">
          <table className="w-full border-collapse text-left text-sm">
            <thead>
              <tr className="border-b border-white/[0.08] font-mono text-xs text-[#71717a]">
                <th className="px-5 py-3.5 font-medium">User</th>
                <th className="px-5 py-3.5 font-medium">Status</th>
                <th className="px-5 py-3.5 font-medium">Terdaftar</th>
                <th className="px-5 py-3.5 font-medium">Login Terakhir</th>
                <th className="px-5 py-3.5 text-right font-medium">Aksi</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-white/[0.06]">
              {loading && users.length === 0 ? (
                <tr>
                  <td
                    colSpan={5}
                    className="px-5 py-10 text-center text-sm text-[#71717a]"
                  >
                    Memuat data user...
                  </td>
                </tr>
              ) : users.length === 0 ? (
                <tr>
                  <td
                    colSpan={5}
                    className="px-5 py-10 text-center text-sm text-[#71717a]"
                  >
                    Belum ada user yang terdaftar.
                  </td>
                </tr>
              ) : (
                users.map((u) => (
                  <tr
                    key={u.id}
                    onClick={() => openUserDetail(u)}
                    className="cursor-pointer transition hover:bg-white/[0.04]"
                  >
                    <td className="px-5 py-4">
                      <div className="font-medium text-white">
                        {u.name || "Tanpa Nama"}
                      </div>
                      <div className="font-mono text-xs text-[#a1a1aa]">
                        {u.email}
                      </div>
                    </td>
                    <td className="px-5 py-4">
                      {u.banned ? (
                        <span className="inline-flex items-center gap-1.5 rounded border border-[#ef4444]/30 bg-[#ef4444]/10 px-2 py-0.5 font-mono text-xs text-[#fca5a5]">
                          <span className="h-1.5 w-1.5 rounded-full bg-[#ef4444]" />
                          Nonaktif
                        </span>
                      ) : (
                        <span className="inline-flex items-center gap-1.5 rounded border border-emerald-500/30 bg-emerald-500/10 px-2 py-0.5 font-mono text-xs text-emerald-300">
                          <span className="h-1.5 w-1.5 rounded-full bg-emerald-400" />
                          Aktif
                        </span>
                      )}
                    </td>
                    <td className="px-5 py-4 font-mono text-xs text-[#a1a1aa]">
                      {fmtDate(u.createdAt)}
                    </td>
                    <td className="px-5 py-4 font-mono text-xs text-[#a1a1aa]">
                      {u.sessionCount > 0 ? (
                        <span>
                          {fmtDate(u.lastLoginAt)}{" "}
                          <span className="text-[#71717a]">
                            ({u.sessionCount} sesi)
                          </span>
                        </span>
                      ) : (
                        <span className="text-[#71717a]">Belum pernah</span>
                      )}
                    </td>
                    <td
                      className="px-5 py-4 text-right"
                      onClick={(e) => e.stopPropagation()}
                    >
                      <button
                        type="button"
                        disabled={updatingId === u.id}
                        onClick={() => toggleAccount(u)}
                        className={`inline-flex items-center gap-1.5 rounded-md border px-3 py-1.5 text-xs font-medium transition disabled:opacity-50 ${
                          u.banned
                            ? "border-emerald-500/40 bg-emerald-500/10 text-emerald-300 hover:bg-emerald-500/20"
                            : "border-[#ef4444]/40 bg-[#ef4444]/10 text-[#fca5a5] hover:bg-[#ef4444]/20"
                        }`}
                      >
                        {u.banned ? (
                          <>
                            <UserCheck className="h-3.5 w-3.5" />
                            <span>Aktifkan</span>
                          </>
                        ) : (
                          <>
                            <UserX className="h-3.5 w-3.5" />
                            <span>Nonaktifkan</span>
                          </>
                        )}
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* User Usage Detail Modal */}
        {detailUser && (
          <div
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4"
            onClick={() => setDetailUser(null)}
          >
            <div
              className="max-h-[85vh] w-full max-w-2xl overflow-y-auto rounded-2xl border border-white/[0.1] bg-[#111113] p-6 shadow-2xl"
              onClick={(e) => e.stopPropagation()}
            >
              <div className="flex items-start justify-between gap-4 border-b border-white/[0.08] pb-4">
                <div>
                  <h2 className="font-display text-lg font-bold text-white">
                    {detailUser.name || "Tanpa Nama"}
                  </h2>
                  <p className="font-mono text-xs text-[#a1a1aa]">
                    {detailUser.email}
                  </p>
                  {detailUpdatedAt && (
                    <p className="mt-1 font-mono text-[11px] text-[#71717a]">
                      Terakhir sinkron: {fmtDate(detailUpdatedAt)}
                    </p>
                  )}
                </div>
                <button
                  type="button"
                  onClick={() => setDetailUser(null)}
                  className="rounded-lg border border-white/[0.1] p-1.5 text-[#a1a1aa] hover:bg-white/[0.06] hover:text-white"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>

              {detailLoading ? (
                <div className="py-12 text-center text-sm text-[#71717a]">
                  Memuat data penggunaan...
                </div>
              ) : detailError ? (
                <div className="mt-4 rounded-lg border border-[#ef4444]/40 bg-[#ef4444]/10 p-4 text-sm text-[#fca5a5]">
                  {detailError}
                </div>
              ) : !detailSync ? (
                <div className="py-12 text-center text-sm text-[#71717a]">
                  User ini belum memiliki data penggunaan yang tersinkronisasi dari aplikasi mobile.
                </div>
              ) : (
                <div className="mt-5 space-y-6">
                  {/* Statistik Mendengarkan */}
                  <div>
                    <div className="mb-2.5 flex items-center gap-2 font-mono text-xs text-[#a1a1aa]">
                      <BarChart3 className="h-3.5 w-3.5 text-[#ff4e45]" />
                      <span>STATISTIK MENDENGARKAN</span>
                    </div>
                    <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
                      <div className="rounded-xl border border-white/[0.08] bg-[#09090b] p-3.5">
                        <div className="font-mono text-[11px] text-[#71717a]">
                          Total Lagu Diputar
                        </div>
                        <div className="mt-1 font-display text-xl font-bold text-white">
                          {detailSync.songsPlayedCount ?? 0}
                        </div>
                      </div>
                      <div className="rounded-xl border border-white/[0.08] bg-[#09090b] p-3.5">
                        <div className="font-mono text-[11px] text-[#71717a]">
                          Estimasi Waktu
                        </div>
                        <div className="mt-1 font-display text-xl font-bold text-white">
                          {Math.floor(
                            (detailSync.listeningStats?.totalSeconds ?? 0) / 60
                          )}{" "}
                          menit
                        </div>
                      </div>
                      <div className="rounded-xl border border-white/[0.08] bg-[#09090b] p-3.5">
                        <div className="font-mono text-[11px] text-[#71717a]">
                          Playlist
                        </div>
                        <div className="mt-1 font-display text-xl font-bold text-white">
                          {detailSync.playlists?.length ?? 0}
                        </div>
                      </div>
                    </div>
                  </div>

                  {/* Riwayat Pencarian */}
                  <div>
                    <div className="mb-2 flex items-center gap-2 font-mono text-xs text-[#a1a1aa]">
                      <Search className="h-3.5 w-3.5 text-[#ff4e45]" />
                      <span>
                        RIWAYAT PENCARIAN ({detailSync.searchHistory?.length ?? 0})
                      </span>
                    </div>
                    {detailSync.searchHistory &&
                    detailSync.searchHistory.length > 0 ? (
                      <div className="flex flex-wrap gap-1.5">
                        {detailSync.searchHistory.map((term, i) => (
                          <span
                            key={`${term}-${i}`}
                            className="rounded-md border border-white/[0.08] bg-[#09090b] px-2.5 py-1 text-xs text-[#ededed]"
                          >
                            {term}
                          </span>
                        ))}
                      </div>
                    ) : (
                      <p className="text-xs text-[#71717a]">
                        Belum ada riwayat pencarian.
                      </p>
                    )}
                  </div>

                  {/* Baru Diputar */}
                  <div>
                    <div className="mb-2 flex items-center gap-2 font-mono text-xs text-[#a1a1aa]">
                      <History className="h-3.5 w-3.5 text-[#ff4e45]" />
                      <span>
                        BARU DIPUTAR ({detailSync.recentTracks?.length ?? 0})
                      </span>
                    </div>
                    {detailSync.recentTracks &&
                    detailSync.recentTracks.length > 0 ? (
                      <div className="max-h-44 space-y-1.5 overflow-y-auto pr-1">
                        {detailSync.recentTracks.map((t, i) => (
                          <div
                            key={`${t.id}-${i}`}
                            className="flex items-center justify-between rounded-lg border border-white/[0.06] bg-[#09090b] px-3 py-2 text-xs"
                          >
                            <div className="min-w-0">
                              <div className="truncate font-medium text-white">
                                {t.title || t.id}
                              </div>
                              {t.artist && (
                                <div className="truncate text-[#71717a]">
                                  {t.artist}
                                </div>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>
                    ) : (
                      <p className="text-xs text-[#71717a]">
                        Belum ada lagu yang baru diputar.
                      </p>
                    )}
                  </div>

                  {/* Playlist */}
                  <div>
                    <div className="mb-2 flex items-center gap-2 font-mono text-xs text-[#a1a1aa]">
                      <ListMusic className="h-3.5 w-3.5 text-[#ff4e45]" />
                      <span>
                        PLAYLIST ({detailSync.playlists?.length ?? 0})
                      </span>
                    </div>
                    {detailSync.playlists && detailSync.playlists.length > 0 ? (
                      <div className="space-y-2">
                        {detailSync.playlists.map((pl, i) => (
                          <div
                            key={`${pl.id}-${i}`}
                            className="rounded-lg border border-white/[0.08] bg-[#09090b] p-3"
                          >
                            <div className="flex items-center justify-between text-xs">
                              <span className="font-medium text-white">
                                {pl.name || "Playlist"}
                              </span>
                              <span className="font-mono text-[#71717a]">
                                {pl.tracks?.length ?? 0} lagu
                              </span>
                            </div>
                            {pl.tracks && pl.tracks.length > 0 && (
                              <div className="mt-2 space-y-1 border-t border-white/[0.06] pt-2">
                                {pl.tracks.slice(0, 5).map((tr, j) => (
                                  <div
                                    key={`${tr.id}-${j}`}
                                    className="flex items-center gap-1.5 truncate text-[11px] text-[#a1a1aa]"
                                  >
                                    <Music className="h-3 w-3 shrink-0 text-[#71717a]" />
                                    <span className="truncate">
                                      {tr.title}
                                      {tr.artist ? ` — ${tr.artist}` : ""}
                                    </span>
                                  </div>
                                ))}
                              </div>
                            )}
                          </div>
                        ))}
                      </div>
                    ) : (
                      <p className="text-xs text-[#71717a]">
                        Belum ada playlist yang dibuat.
                      </p>
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
