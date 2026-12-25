const FAQS = [
  {
    q: "Is ndhvplay free?",
    a: "Yes. ndhvplay is free and open source under the GPL-3.0 license. There are no ads, accounts or paid tiers in the app itself.",
    defaultOpen: true,
  },
  {
    q: "Is it an official YouTube Music app?",
    a: "No. ndhvplay is an independent, unofficial client. It communicates with the same endpoints music.youtube.com uses, so upstream changes can occasionally affect playback or sign-in.",
  },
  {
    q: "Do I need YouTube Premium?",
    a: "No. You can browse, search and play without signing in. Signing in unlocks your home feed, library, likes and history. Premium accounts play at 256 kbps Opus.",
  },
  {
    q: "Does it run on macOS and Linux?",
    a: "Yes. Releases include a Windows installer, a macOS disk image for Apple Silicon and Intel (macOS 11+), and Linux packages (.deb, .rpm, Arch, AppImage). On macOS, right-click and choose Open on first launch.",
  },
  {
    q: "How does signing in work?",
    a: "Open Settings → Sign in with Google. Google's sign-in page opens in a temporary system webview, and your session is stored locally in your OS credential store (Credential Manager, Keychain, or keyring).",
  },
  {
    q: "Where do synced lyrics come from?",
    a: "Synced lyrics are fetched from Better Lyrics sources including Better Lyrics, Unison, and LRCLib, with automatic fallback and per-song timing offset controls.",
  },
];

export function FaqFooter() {
  return (
    <>
      <section id="faq" className="py-20 sm:py-24">
        <div className="mx-auto max-w-4xl px-5 sm:px-8">
          <p className="font-mono text-xs tracking-widest text-[#ef4444] uppercase">
            FAQ
          </p>
          <h2 className="mt-2 font-display text-3xl font-bold tracking-tight text-white sm:text-4xl">
            Questions, answered.
          </h2>

          <div className="mt-8 divide-y divide-white/[0.08] border-y border-white/[0.08]">
            {FAQS.map((item) => (
              <details
                key={item.q}
                open={item.defaultOpen}
                className="group py-4"
              >
                <summary className="flex cursor-pointer list-none items-center justify-between font-display text-base font-semibold text-white">
                  <span>{item.q}</span>
                  <span className="ml-4 font-mono text-sm text-[#71717a] transition group-open:rotate-45 group-open:text-white">
                    +
                  </span>
                </summary>
                <p className="mt-2.5 pr-8 text-sm leading-relaxed text-[#a1a1aa]">
                  {item.a}
                </p>
              </details>
            ))}
          </div>
        </div>
      </section>

      <footer className="border-t border-white/[0.08] py-10">
        <div className="mx-auto max-w-6xl px-5 sm:px-8">
          <div className="flex flex-col justify-between gap-6 sm:flex-row sm:items-center">
            <div className="flex items-center gap-2.5">
              <img
                src="/icon-192.png"
                alt="ndhvplay"
                width={24}
                height={24}
                className="rounded-md"
              />
              <span className="font-display text-sm font-bold text-white">
                ndhvplay
              </span>
              <span className="font-mono text-xs text-[#71717a]">
                · Native YouTube Music client
              </span>
            </div>

            <nav className="flex flex-wrap gap-5 font-mono text-xs text-[#a1a1aa]">
              <a
                href="https://github.com/chikalnadhiv/ndhvplay"
                target="_blank"
                rel="noopener noreferrer"
                className="hover:text-white"
              >
                GitHub
              </a>
              <a
                href="https://github.com/chikalnadhiv/ndhvplay/releases"
                target="_blank"
                rel="noopener noreferrer"
                className="hover:text-white"
              >
                Releases
              </a>
              <a
                href="https://github.com/chikalnadhiv/ndhvplay/blob/main/LICENSE"
                target="_blank"
                rel="noopener noreferrer"
                className="hover:text-white"
              >
                GPL-3.0
              </a>
            </nav>
          </div>

          <p className="mt-6 text-xs leading-relaxed text-[#52525b]">
            ndhvplay is an independent, unofficial client and is not affiliated
            with YouTube or Google.
          </p>
        </div>
      </footer>
    </>
  );
}
