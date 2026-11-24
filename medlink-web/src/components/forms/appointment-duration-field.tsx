"use client";

import { useI18n } from "@/src/components/i18n/i18n-provider";

export const RECOMMENDED_APPOINTMENT_DURATIONS = [15, 30, 45, 60, 90, 120] as const;

export function AppointmentDurationField({
  error,
  fieldName = "appointmentDurationMinutes",
  label,
  onChange,
  value,
}: {
  error?: string;
  fieldName?: string;
  label: string;
  onChange: (value: string) => void;
  value: string;
}) {
  const { t } = useI18n();
  const selectedDuration = Number.parseInt(value, 10);

  return (
    <div className="flex flex-col gap-2">
      <label className="text-sm font-medium text-slate-900" htmlFor={fieldName}>
        {label}
      </label>
      <input
        aria-invalid={error ? "true" : "false"}
        className={`w-full rounded-xl border bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition ${
          error
            ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15"
            : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        }`}
        id={fieldName}
        max={1439}
        min={1}
        name={fieldName}
        onChange={(event) => onChange(event.target.value)}
        type="number"
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
      <p className="text-xs text-slate-500">{t("appointmentDurationField.help")}</p>
      <div aria-label={t("appointmentDurationField.recommendations")} className="flex flex-wrap gap-2" role="group">
        {RECOMMENDED_APPOINTMENT_DURATIONS.map((minutes) => {
          const selected = selectedDuration === minutes;
          return (
            <button
              aria-pressed={selected}
              className={`rounded-lg border px-3 py-1.5 text-xs font-medium transition ${
                selected
                  ? "border-[#0d47a1] bg-[#0d47a1] text-white"
                  : "border-slate-200 bg-white text-slate-700 hover:border-[#0d47a1] hover:text-[#0d47a1]"
              }`}
              key={minutes}
              onClick={() => onChange(String(minutes))}
              type="button"
            >
              {formatDuration(minutes, t)}
            </button>
          );
        })}
      </div>
    </div>
  );
}

function formatDuration(
  minutes: number,
  t: (key: string, params?: Record<string, string | number>) => string,
) {
  if (minutes < 60) {
    return t("appointmentDurationField.minutes", { count: minutes });
  }

  const hours = Math.floor(minutes / 60);
  const remainingMinutes = minutes % 60;
  return remainingMinutes === 0
    ? t("appointmentDurationField.hours", { count: hours })
    : t("appointmentDurationField.hoursMinutes", { hours, minutes: remainingMinutes });
}
