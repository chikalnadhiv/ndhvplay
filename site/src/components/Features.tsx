import {
  Home,
  Activity,
  Download,
  Upload,
  Monitor,
  RefreshCw,
  Speaker,
  PictureInPicture2,
  Sliders,
} from "lucide-react";

const STATS = [
  { value: "14 MB", label: "Windows installer" },
  { value: "~130 MB", label: "Memory while playing" },
  { value: "0 fps", label: "Drawn when idle" },
  { value: "27", label: "Community themes" },
];

const BENTO = [
  {
    icon: Home,
    title: "Your feed and library",
    desc: "Listen again, Quick picks, your mixes and mood filters, plus liked songs, saved albums, playlists and history once you sign in.",
  },
  {
    icon: Activity,
    title: "Even volume, quick skips",
    desc: "Loudness normalization, next-track prefetching for instant skips, and 256 kbps Opus audio with Premium.",
  },
  {
    icon: Download,
    title: "Offline downloads",
    desc: "Save any song as a tagged .m4a or .opus file with cover art and embedded lyrics. Downloaded tracks play locally.",
  },
  {
    icon: Upload,
    title: "Upload your own files",
    desc: "Drop MP3, M4A, FLAC, OGG or WMA files onto the window to upload directly to your YouTube Music library.",
  },
  {
    icon: Monitor,
    title: "Native OS integration",
    desc: "System media controls (SMTC / MPRIS), global hotkeys, close-to-tray, Discord Rich Presence and Last.fm scrobbling.",
  },
  {
    icon: RefreshCw,
    title: "Built-in updater",
    desc: "New releases download quietly in the background and apply when you close the app.",
  },
  {
    icon: Speaker,
    title: "AirPlay & Chromecast",
    desc: "Stream directly to AirPlay and Chromecast speakers on your local network.",
  },
  {
    icon: PictureInPicture2,
    title: "Compact mini player",
    desc: "Shrink the window into a compact player strip with live lyrics when you want music out of the way.",
  },
  {
    icon: Sliders,
    title: "10-band EQ & effects",
    desc: "Reverb, pitch-preserving playback speed, transpose, and A-B loop repeat built into the audio pipeline.",
  },
];

const ROWS = [
  {
    eyebrow: "01 / LISTEN TOGETHER",
    title: "Same song, same second, different rooms.",
    desc: "Start a jam session and share the code or link. Up to 16 listeners stay synced within a tenth of a second, each streaming independently.",
    bullets: [
      "Up to 16 people in one jam session.",
      "Host controls whether guests can add songs or control playback.",
      "Guest picks queue next, labeled with who added them.",
    ],
    img: "/img/app/jam-770.webp",
    alt: "Listen together page in ndhvplay",
    flip: false,
  },
  {
    eyebrow: "02 / SPOTIFY TRANSFER",
    title: "Bring your Spotify library with you.",
    desc: "Select a playlist, your Liked Songs, or paste any public playlist URL. ndhvplay matches tracks to YouTube Music in the background.",
    bullets: [
      "Prompts you when a match isn't certain before creating the playlist.",
      "Preserves Liked Songs ordering.",
      "Resumes automatically if interrupted.",
    ],
    img: "/img/app/transfer-1105.webp",
    alt: "Transfer from Spotify page in ndhvplay",
    flip: true,
  },
  {
    eyebrow: "03 / MULTILINGUAL LYRICS",
    title: "Read along, in any script.",
    desc: "Japanese, Korean, Chinese and other non-Latin lyrics display romanization and translation rows underneath each line, filling word by word.",
    bullets: [
      "Pulls from every Better Lyrics source with automatic fallback.",
      "Click any line to seek, or adjust per-song timing offsets.",
    ],
    img: "/img/app/jp-1600.webp",
    alt: "ndhvplay showing Japanese lyrics with romaji and English translation",
    flip: false,
  },
  {
    eyebrow: "04 / DISCOVER",
    title: "Your home feed, artists and search.",
    desc: "Talks directly to YouTube Music's internal API so your recommendations, mixes, charts and artist discographies load fast without a webview.",
    bullets: [
      "Full artist pages with top songs, albums, singles and radio.",
      "Charts, new releases, and instant search across everything.",
    ],
    img: "/img/app/home-tall-ndhvplay.jpg",
    alt: "ndhvplay home feed with mood filters and mixes",
    flip: true,
  },
];

export function Features() {
  return (
    <>
      {/* Hairline Stats Bar */}
      <section className="border-b border-white/[0.08] bg-[#0c0c0e]">
        <div className="mx-auto grid max-w-6xl grid-cols-2 divide-x divide-y divide-white/[0.08] sm:grid-cols-4 sm:divide-y-0">
          {STATS.map((s) => (
            <div key={s.label} className="px-6 py-7">
              <div className="font-display text-2xl font-bold tracking-tight text-white sm:text-3xl">
                {s.value}
              </div>
              <div className="mt-1 font-mono text-xs text-[#71717a]">
                {s.label}
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Bento Grid + Feature Rows */}
      <section id="features" className="border-b border-white/[0.08] py-20 sm:py-24">
        <div className="mx-auto max-w-6xl px-5 sm:px-8">
          <div className="max-w-2xl">
            <p className="font-mono text-xs tracking-widest text-[#ef4444] uppercase">
              Features
            </p>
            <h2 className="mt-2 font-display text-3xl font-bold tracking-tight text-white sm:text-4xl">
              Everything you use YouTube Music for.
            </h2>
            <p className="mt-3 text-sm leading-relaxed text-[#a1a1aa] sm:text-base">
              Your feed, library, and playlists in a small native binary that
              stays out of the way.
            </p>
          </div>

          {/* Hairline 1px Grid */}
          <div className="mt-12 grid gap-px overflow-hidden rounded-xl border border-white/[0.08] bg-white/[0.08] sm:grid-cols-2 lg:grid-cols-3">
            {BENTO.map((item) => {
              const Icon = item.icon;
              return (
                <article
                  key={item.title}
                  className="bg-[#09090b] p-6 transition-colors hover:bg-[#111114]"
                >
                  <Icon className="h-4 w-4 text-[#ef4444]" />
                  <h3 className="mt-4 font-display text-base font-semibold text-white">
                    {item.title}
                  </h3>
                  <p className="mt-1.5 text-sm leading-relaxed text-[#a1a1aa]">
                    {item.desc}
                  </p>
                </article>
              );
            })}
          </div>

          <div className="mt-24 space-y-20">
            {ROWS.map((row) => (
              <article
                key={row.title}
                className={`grid items-center gap-10 lg:grid-cols-2 ${
                  row.flip ? "lg:[&>*:first-child]:order-2" : ""
                }`}
              >
                <div>
                  <p className="font-mono text-xs tracking-widest text-[#71717a] uppercase">
                    {row.eyebrow}
                  </p>
                  <h3 className="mt-2 font-display text-2xl font-bold tracking-tight text-white sm:text-3xl">
                    {row.title}
                  </h3>
                  <p className="mt-3 text-sm leading-relaxed text-[#a1a1aa] sm:text-base">
                    {row.desc}
                  </p>
                  <ul className="mt-5 space-y-2 text-sm text-[#d4d4d8]">
                    {row.bullets.map((b) => (
                      <li key={b} className="flex items-start gap-2.5">
                        <span className="mt-2 h-1 w-1 shrink-0 rounded-full bg-[#ef4444]" />
                        <span>{b}</span>
                      </li>
                    ))}
                  </ul>
                </div>
                <div className="overflow-hidden rounded-xl border border-white/[0.1] bg-[#111113]">
                  <img
                    src={row.img}
                    alt={row.alt}
                    loading="lazy"
                    className="w-full object-cover"
                  />
                </div>
              </article>
            ))}
          </div>
        </div>
      </section>
    </>
  );
}
