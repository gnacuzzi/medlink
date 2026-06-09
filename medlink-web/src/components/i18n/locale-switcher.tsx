"use client";

import { useI18n } from "@/src/components/i18n/i18n-provider";

export function LocaleSwitcher() {
  const { locale, setLocale, t } = useI18n();

  return (
    <div className="inline-flex items-center rounded-full border border-slate-200 bg-white p-1 shadow-sm">
      <button
        className={`rounded-full px-3 py-1 text-xs font-semibold transition ${
          locale === "es" ? "bg-[#0d47a1] text-white" : "text-slate-600 hover:text-slate-950"
        }`}
        onClick={() => setLocale("es")}
        type="button"
      >
        {t("locale.spanish")}
      </button>
      <button
        className={`rounded-full px-3 py-1 text-xs font-semibold transition ${
          locale === "en" ? "bg-[#0d47a1] text-white" : "text-slate-600 hover:text-slate-950"
        }`}
        onClick={() => setLocale("en")}
        type="button"
      >
        {t("locale.english")}
      </button>
    </div>
  );
}
