import type { Metadata } from "next";
import { getAllThemePresets } from "@/lib/themes-data";
import { Navbar } from "@/components/Navbar";
import { FaqFooter } from "@/components/FaqFooter";
import { ThemesMarketplace } from "@/components/ThemesMarketplace";

export const metadata: Metadata = {
  title: "Themes — ndhvplay",
  description:
    "Browse and download community and built-in themes for ndhvplay.",
};

export default function ThemesPage() {
  const themes = getAllThemePresets().map(({ raw: _raw, ...rest }) => rest);

  return (
    <div className="min-h-screen bg-[#09090b] text-[#ededed]">
      <Navbar stars={null} />
      <main>
        <ThemesMarketplace themes={themes} />
      </main>
      <FaqFooter />
    </div>
  );
}
