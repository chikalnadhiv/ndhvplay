"use client";

import { useState } from "react";
import Link from "next/link";
import { ArrowLeft } from "lucide-react";

export default function LoginPage() {
  const [mode, setMode] = useState<"login" | "register">("login");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState<{
    type: "ok" | "err";
    text: string;
  } | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setMessage(null);
    try {
      const endpoint =
        mode === "register" ? "/api/auth/register" : "/api/auth/login";
      const payload =
        mode === "register" ? { name, email, password } : { email, password };
      const res = await fetch(endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      const data = await res.json();
      if (!res.ok) {
        throw new Error(data.error || "Gagal memproses permintaan");
      }
      setMessage({
        type: "ok",
        text:
          mode === "register"
            ? `Registrasi berhasil untuk ${data.user?.email || email}.`
            : `Login berhasil sebagai ${data.user?.email || email}.`,
      });
    } catch (err) {
      setMessage({
        type: "err",
        text: err instanceof Error ? err.message : "Terjadi kesalahan",
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="grid min-h-screen place-items-center bg-[#09090b] px-4 text-[#ededed]">
      <div className="w-full max-w-sm rounded-xl border border-white/[0.1] bg-[#111113] p-6">
        <div className="flex items-center justify-between">
          <Link
            href="/"
            className="inline-flex items-center gap-1.5 text-xs text-[#a1a1aa] hover:text-white"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            <span>Kembali</span>
          </Link>
        </div>

        <h1 className="mt-5 font-display text-2xl font-bold text-white">
          {mode === "login" ? "Masuk ke ndhvplay" : "Daftar akun ndhvplay"}
        </h1>
        <p className="mt-1 text-xs text-[#a1a1aa]">
          {mode === "login"
            ? "Gunakan email dan password terdaftar."
            : "Buat akun baru untuk tercatat di halaman admin."}
        </p>

        <div className="mt-5 grid grid-cols-2 gap-1 rounded-lg border border-white/[0.08] bg-[#09090b] p-1">
          <button
            type="button"
            onClick={() => {
              setMode("login");
              setMessage(null);
            }}
            className={`rounded-md py-1.5 text-xs font-medium transition ${
              mode === "login"
                ? "bg-white text-[#09090b]"
                : "text-[#a1a1aa] hover:text-white"
            }`}
          >
            Login
          </button>
          <button
            type="button"
            onClick={() => {
              setMode("register");
              setMessage(null);
            }}
            className={`rounded-md py-1.5 text-xs font-medium transition ${
              mode === "register"
                ? "bg-white text-[#09090b]"
                : "text-[#a1a1aa] hover:text-white"
            }`}
          >
            Register
          </button>
        </div>

        <form onSubmit={handleSubmit} className="mt-5 space-y-3.5">
          {mode === "register" && (
            <div>
              <label className="block font-mono text-xs text-[#a1a1aa]">
                Nama
              </label>
              <input
                type="text"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="Nama lengkap"
                className="mt-1 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
              />
            </div>
          )}

          <div>
            <label className="block font-mono text-xs text-[#a1a1aa]">
              Email
            </label>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="nama@email.com"
              className="mt-1 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
            />
          </div>

          <div>
            <label className="block font-mono text-xs text-[#a1a1aa]">
              Password
            </label>
            <input
              type="password"
              required
              minLength={8}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Minimal 8 karakter"
              className="mt-1 w-full rounded-lg border border-white/[0.1] bg-[#09090b] px-3 py-2 text-sm text-white outline-none focus:border-white/30"
            />
          </div>

          {message && (
            <div
              className={`rounded-lg border px-3 py-2 text-xs ${
                message.type === "ok"
                  ? "border-emerald-500/40 bg-emerald-500/10 text-emerald-300"
                  : "border-[#ef4444]/40 bg-[#ef4444]/10 text-[#fca5a5]"
              }`}
            >
              {message.text}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg bg-[#ef4444] py-2.5 text-sm font-semibold text-white transition hover:bg-[#dc2626] disabled:opacity-50"
          >
            {loading
              ? "Memproses..."
              : mode === "login"
                ? "Login"
                : "Register"}
          </button>
        </form>
      </div>
    </div>
  );
}
