import type { Metadata } from "next";
import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import "./globals.css";

export const metadata: Metadata = {
  title: "Medlink SPA",
  description: "Frontend SPA para la migracion de Medlink",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="es">
      <body>
        <I18nProvider>{children}</I18nProvider>
      </body>
    </html>
  );
}
