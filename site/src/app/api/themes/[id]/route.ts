import { NextResponse } from "next/server";
import { getThemePresetById } from "@/lib/themes-data";

export async function GET(
  _req: Request,
  context: { params: Promise<{ id: string }> }
) {
  const { id } = await context.params;
  const preset = getThemePresetById(id);

  if (!preset) {
    return NextResponse.json({ error: "Theme not found" }, { status: 404 });
  }

  return new NextResponse(JSON.stringify(preset.raw, null, 2), {
    status: 200,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Content-Disposition": `attachment; filename="${preset.id}.json"`,
    },
  });
}
