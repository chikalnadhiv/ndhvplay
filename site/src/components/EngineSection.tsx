const NOTES = [
  {
    k: "streams",
    title: "Direct stream URLs",
    desc: "Playback queries YouTube's player endpoint directly and handles byte-range requests and 403 URL refreshes seamlessly mid-track.",
  },
  {
    k: "quickjs",
    title: "Embedded QuickJS solver",
    desc: "Signed-in Premium streams solve player JavaScript inside rquickjs 0.14 in ~5 seconds, cached per player version.",
  },
  {
    k: "audio",
    title: "Instant streaming decode",
    desc: "Starts playback immediately on a streaming decoder, then swaps in a seekable buffer-backed decoder the moment you scrub.",
  },
  {
    k: "frames",
    title: "Budgeted frame pacing",
    desc: "Browsing runs at 15 fps, now playing at 30 fps, and lyric sweeps get full frame rate. When idle, 0 frames are drawn.",
  },
  {
    k: "shader",
    title: "Native Kawarp shader",
    desc: "Warped album-art backdrops run as native shaders reacting to the music, without WebGL or DOM overhead.",
  },
  {
    k: "lyrics",
    title: "True blur & baseline alignment",
    desc: "Lyric glow uses real letter blur rather than stacked fake boxes, with CJK lines aligned on the same baseline as Latin text.",
  },
];

export function EngineSection() {
  return (
    <section id="engine" className="border-b border-white/[0.08] py-20 sm:py-24">
      <div className="mx-auto max-w-6xl px-5 sm:px-8">
        <div className="max-w-2xl">
          <p className="font-mono text-xs tracking-widest text-[#ef4444] uppercase">
            Architecture
          </p>
          <h2 className="mt-2 font-display text-3xl font-bold tracking-tight text-white sm:text-4xl">
            No Chromium anywhere in the player.
          </h2>
          <p className="mt-3 text-sm leading-relaxed text-[#a1a1aa] sm:text-base">
            UI rendered by egui on OpenGL. Audio decoded by rodio and
            Symphonia. Everything compiles into one native executable.
          </p>
        </div>

        {/* Clean 3-column Architecture Diagram */}
        <div className="mt-10 grid items-center gap-6 rounded-xl border border-white/[0.08] bg-[#111113] p-6 md:grid-cols-3 md:p-8">
          <div className="space-y-2.5">
            <div className="rounded-lg border border-white/[0.08] bg-[#09090b] px-4 py-3">
              <div className="text-sm font-medium text-white">YouTube Music</div>
              <div className="font-mono text-[11px] text-[#71717a]">innertube API</div>
            </div>
            <div className="rounded-lg border border-white/[0.08] bg-[#09090b] px-4 py-3">
              <div className="text-sm font-medium text-white">Better Lyrics</div>
              <div className="font-mono text-[11px] text-[#71717a]">synced lyrics sources</div>
            </div>
            <div className="rounded-lg border border-white/[0.08] bg-[#09090b] px-4 py-3">
              <div className="text-sm font-medium text-white">Unison + Google</div>
              <div className="font-mono text-[11px] text-[#71717a]">romaji &amp; translation</div>
            </div>
          </div>

          <div className="flex flex-col items-center justify-center py-4 text-center">
            <img
              src="/icon-192.png"
              alt="ndhvplay"
              width={48}
              height={48}
              className="rounded-xl border border-white/10"
            />
            <div className="mt-3 font-display text-base font-bold text-white">
              ndhvplay
            </div>
            <div className="font-mono text-xs text-[#ef4444]">Rust · tokio</div>
          </div>

          <div className="space-y-2.5">
            <div className="rounded-lg border border-white/[0.08] bg-[#09090b] px-4 py-3">
              <div className="text-sm font-medium text-white">egui + OpenGL</div>
              <div className="font-mono text-[11px] text-[#71717a]">native UI rendering</div>
            </div>
            <div className="rounded-lg border border-white/[0.08] bg-[#09090b] px-4 py-3">
              <div className="text-sm font-medium text-white">rodio + Symphonia</div>
              <div className="font-mono text-[11px] text-[#71717a]">AAC / Opus decoding</div>
            </div>
            <div className="rounded-lg border border-white/[0.08] bg-[#09090b] px-4 py-3">
              <div className="text-sm font-medium text-white">OS Media Controls</div>
              <div className="font-mono text-[11px] text-[#71717a]">SMTC · MPRIS · Discord</div>
            </div>
          </div>
        </div>

        <div className="mt-6 grid gap-px overflow-hidden rounded-xl border border-white/[0.08] bg-white/[0.08] sm:grid-cols-2 lg:grid-cols-3">
          {NOTES.map((n) => (
            <article key={n.k} className="bg-[#09090b] p-6">
              <span className="font-mono text-[11px] text-[#ef4444] uppercase">
                {n.k}
              </span>
              <h3 className="mt-2 font-display text-base font-semibold text-white">
                {n.title}
              </h3>
              <p className="mt-1.5 text-sm leading-relaxed text-[#a1a1aa]">
                {n.desc}
              </p>
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}
