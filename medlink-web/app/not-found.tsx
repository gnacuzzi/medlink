"use client";

import Link from "next/link";

import { useI18n } from "@/src/components/i18n/i18n-provider";

export default function NotFound() {
  const { t } = useI18n();

  return (
    <main className="flex min-h-screen items-center justify-center bg-[#f5f7fb] px-4 text-slate-950">
      <div className="w-full max-w-md rounded-[22px] border border-slate-200 bg-white p-10 text-center shadow-[0_24px_60px_rgba(13,71,161,0.08)]">
        <p className="text-5xl font-bold text-[#0d47a1]">404</p>
        <h1 className="mt-4 text-xl font-semibold text-slate-950">{t("notFound.title")}</h1>
        <p className="mt-2 text-sm text-slate-500">{t("notFound.description")}</p>
        <Link
          className="mt-6 inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-5 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
          href="/dashboard"
        >
          {t("notFound.backHome")}
        </Link>
      </div>
    </main>
  );
}
