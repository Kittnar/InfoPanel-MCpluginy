import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "QPlay | Panel hráče",
  description: "Herní panel serveru QPlay - správa účtu, VIP, statistiky a podpora.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="cs">
      <body className="antialiased font-sans">{children}</body>
    </html>
  );
}
