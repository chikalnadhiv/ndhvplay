import type { Metadata } from "next";
import { Inter, Inter_Tight, JetBrains_Mono } from "next/font/google";
import "./globals.css";

const inter = Inter({
  subsets: ["latin"],
  variable: "--font-sans",
});

const interTight = Inter_Tight({
  subsets: ["latin"],
  variable: "--font-display",
});

const jetbrainsMono = JetBrains_Mono({
  subsets: ["latin"],
  weight: ["400", "500"],
  variable: "--font-mono",
});

export const metadata: Metadata = {
  title: "ndhvplay — Native YouTube Music Desktop Client",
  description:
    "ndhvplay is a fast, lightweight, native YouTube Music desktop client written in Rust for Windows, macOS, and Linux. Word-by-word synced lyrics, romanization, 30 themes, and no Electron.",
  icons: {
    icon: [
      { url: "/favicon.ico", sizes: "any" },
      { url: "/favicon-32.png", type: "image/png", sizes: "32x32" },
    ],
    apple: "/apple-touch-icon.png",
  },
  manifest: "/site.webmanifest",
  openGraph: {
    type: "website",
    siteName: "ndhvplay",
    title: "ndhvplay — YouTube Music, without the browser",
    description:
      "A native YouTube Music desktop app for Windows, macOS, and Linux, written in Rust. Word-by-word synced lyrics, 30 themes, free and open source.",
    images: [{ url: "/og.png", width: 1200, height: 630 }],
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html
      lang="en"
      className={`${inter.variable} ${interTight.variable} ${jetbrainsMono.variable} dark`}
    >
      <body className="min-h-screen bg-[#09090b] text-[#ededed] antialiased selection:bg-[#ef4444]/30 selection:text-white">
        {children}
      </body>
    </html>
  );
}
