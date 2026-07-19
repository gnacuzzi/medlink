"use client";

import { useI18n } from "@/src/components/i18n/i18n-provider";
import type { Locale } from "@/src/i18n/types";

const LOCALES: Array<{ value: Locale; labelKey: string }> = [
  { value: "es", labelKey: "locale.spanish" },
  { value: "en", labelKey: "locale.english" },
];

export function LocaleSwitcher() {
  const { locale, setLocale, t } = useI18n();

  return (
    <div className="flex items-center rounded-xl border border-slate-200 bg-white p-0.5">
      {LOCALES.map(({ value, labelKey }) => (
        <button
          className={`rounded-[10px] px-2.5 py-1 text-xs font-semibold transition ${
            locale === value
              ? "bg-[#0d47a1] text-white"
              : "text-slate-500 hover:text-slate-900"
          }`}
          key={value}
          onClick={() => setLocale(value)}
          type="button"
        >
          {t(labelKey)}
        </button>
      ))}
    </div>
  );
}
