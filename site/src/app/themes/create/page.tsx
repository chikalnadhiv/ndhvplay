import type { Metadata } from "next";
import { getAllThemePresets } from "@/lib/themes-data";
import { Navbar } from "@/components/Navbar";
import { FaqFooter } from "@/components/FaqFooter";
import { ThemeEditor } from "@/components/ThemeEditor";

export const metadata: Metadata = {
  title: "Theme Editor — ndhvplay",
  description: "Create and customize JSON theme presets for ndhvplay.",
};

export default async function ThemeCreatePage({
  searchParams,
}: {
  searchParams: Promise<{ base?: string }>;
}) {
  const presets = getAllThemePresets();
  const { base } = await searchParams;

  return (
    <div className="min-h-screen bg-[#09090b] text-[#ededed]">
      <Navbar stars={null} />
      <main>
        <ThemeEditor presets={presets} initialBaseId={base} />
      </main>
      <FaqFooter />
    </div>
  );
}
