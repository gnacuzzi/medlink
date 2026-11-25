"use client";

import { useI18n } from "@/src/components/i18n/i18n-provider";
import type { ConsultationForm } from "@/src/lib/consultation-details";

type Props = {
  value: ConsultationForm;
  errors: Record<string, string>;
  onChange: (value: ConsultationForm) => void;
};

const inputClass = "mt-1 block w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-slate-900 focus:border-blue-600 focus:outline-none";

export function ConsultationFields({ value, errors, onChange }: Props) {
  const { t } = useI18n();

  return (
    <>
      <label className="block text-sm font-medium text-slate-700">
        {t("consultation.priceInput")}
        <input
          aria-invalid={Boolean(errors.appointmentPrice)}
          className={inputClass}
          inputMode="decimal"
          name="appointmentPrice"
          value={value.price}
          onChange={(event) => onChange({ ...value, price: event.target.value })}
        />
        {errors.appointmentPrice && <span className="text-red-700">{errors.appointmentPrice}</span>}
      </label>
      <label className="block text-sm font-medium text-slate-700">
        {t("consultation.coveragesInput")}
        <textarea
          aria-invalid={Boolean(errors.acceptedCoverageNames)}
          className={inputClass}
          name="acceptedCoverageNames"
          rows={3}
          value={value.coverages}
          onChange={(event) => onChange({ ...value, coverages: event.target.value })}
        />
        <span className="text-xs text-slate-500">{t("consultation.coveragesHint")}</span>
        {errors.acceptedCoverageNames && <span className="block text-red-700">{errors.acceptedCoverageNames}</span>}
      </label>
    </>
  );
}
