import Link from "next/link";

export default function NotFound() {
  return (
    <main className="grid min-h-screen place-items-center bg-[#09090b] px-4 text-center">
      <div className="flex flex-col items-center">
        <img
          src="/icon-192.png"
          alt="ndhvplay"
          width={56}
          height={56}
          className="mb-6 rounded-xl border border-white/10"
        />
        <p className="font-mono text-xs tracking-widest text-[#71717a] uppercase">
          404 · Not Found
        </p>
        <h1 className="mt-2 font-display text-4xl font-bold tracking-tight text-white sm:text-5xl">
          This track skipped.
        </h1>
        <p className="mt-3 mb-7 text-sm text-[#a1a1aa]">
          The page you were looking for isn&apos;t here.
        </p>
        <Link
          href="/"
          className="rounded-lg border border-white/15 bg-white px-5 py-2.5 text-sm font-medium text-[#09090b] transition hover:bg-[#e4e4e7]"
        >
          Back to ndhvplay
        </Link>
      </div>
    </main>
  );
}
