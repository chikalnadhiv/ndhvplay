"use client";

import { useDesktopOS, useGitHubData } from "@/lib/github";
import { Navbar } from "@/components/Navbar";
import { Hero } from "@/components/Hero";
import { Features } from "@/components/Features";
import { LyricsDemo } from "@/components/LyricsDemo";
import { ThemesShowcase } from "@/components/ThemesShowcase";
import { EngineSection } from "@/components/EngineSection";
import { DownloadSection } from "@/components/DownloadSection";
import { FaqFooter } from "@/components/FaqFooter";

export default function HomePage() {
  const os = useDesktopOS();
  const { stars, release } = useGitHubData(os);

  return (
    <div className="min-h-screen bg-[#09090b] text-[#ededed]">
      <Navbar stars={stars} />
      <main>
        <Hero os={os} release={release} />
        <Features />
        <LyricsDemo />
        <ThemesShowcase />
        <EngineSection />
        <DownloadSection os={os} release={release} />
      </main>
      <FaqFooter />
    </div>
  );
}
