"use client";

import { useEffect, useState } from "react";
import { Github } from "lucide-react";

interface NavbarProps {
  stars: number | null;
}

export function Navbar({ stars }: NavbarProps) {
  const [scrolled, setScrolled] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 16);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  return (
    <header
      className={`fixed top-0 inset-x-0 z-50 transition-colors duration-200 ${
        scrolled
          ? "border-b border-white/[0.08] bg-[#09090b]/90 backdrop-blur-md"
          : "border-b border-transparent bg-transparent"
      }`}
    >
      <div className="mx-auto flex h-14 max-w-6xl items-center justify-between px-5 sm:px-8">
        <a
          href="#top"
          className="flex items-center gap-2.5 font-display text-base font-bold tracking-tight text-white"
        >
          <img
            src="/icon-192.png"
            alt="ndhvplay"
            width={24}
            height={24}
            className="rounded-md"
          />
          <span>ndhvplay</span>
        </a>

        <nav className="hidden md:flex items-center gap-6 text-[13px] font-medium text-[#a1a1aa]">
          <a href="#features" className="transition hover:text-white">
            Features
          </a>
          <a href="#lyrics" className="transition hover:text-white">
            Lyrics
          </a>
          <a href="#themes" className="transition hover:text-white">
            Themes
          </a>
          <a href="#engine" className="transition hover:text-white">
            Architecture
          </a>
          <a href="#faq" className="transition hover:text-white">
            FAQ
          </a>
        </nav>

        <div className="flex items-center gap-2">
          <a
            href="https://github.com/chikalnadhiv/ndhvplay"
            target="_blank"
            rel="noopener noreferrer"
            className="hidden sm:inline-flex items-center gap-1.5 rounded-md border border-white/10 bg-white/[0.03] px-3 py-1.5 text-xs font-medium text-[#d4d4d8] transition hover:border-white/20 hover:text-white"
          >
            <Github className="h-3.5 w-3.5" />
            <span>GitHub</span>
            {stars !== null && (
              <span className="border-l border-white/10 pl-1.5 font-mono text-[11px] text-[#a1a1aa] tabular-nums">
                {stars.toLocaleString()}
              </span>
            )}
          </a>
          <a
            href="#download"
            className="rounded-md bg-[#ef4444] px-3.5 py-1.5 text-xs font-semibold text-white transition hover:bg-[#dc2626]"
          >
            Download
          </a>
        </div>
      </div>
    </header>
  );
}
