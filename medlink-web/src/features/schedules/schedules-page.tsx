"use client";

import { useEffect, useMemo, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getCurrentMedic } from "@/src/lib/api/resources";
import { createSchedules, deleteSchedule, listSchedules } from "@/src/lib/api/schedules";
import { getApiDetail, getApiFieldErrors, translateApiFieldErrors } from "@/src/lib/api/validation";
import type { Medic } from "@/src/types/medic";
import type { Schedule } from "@/src/types/schedule";

import { FeedbackBanner, PageStatusCard, SectionCard } from "@/src/features/prescriptions/ui";

type FormState = {
  weekdays: string[];
  startTime: string;
  endTime: string;
};

const WEEKDAYS = [
  "MONDAY",
  "TUESDAY",
  "WEDNESDAY",
  "THURSDAY",
  "FRIDAY",
  "SATURDAY",
  "SUNDAY",
] as const;

export function SchedulesPage() {
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [medic, setMedic] = useState<Medic | null>(null);
  const [schedules, setSchedules] = useState<Schedule[]>([]);
  const [form, setForm] = useState<FormState>({
    weekdays: ["MONDAY"],
    startTime: "",
    endTime: "",
  });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [deletingId, setDeletingId] = useState<string | null>(null);

  useEffect(() => {
    if (currentUser?.role !== "MEDIC" || !currentUser.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("schedulesPage.forbidden"));
      return;
    }

    const role = currentUser.role;
    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function load() {
      setIsLoading(true);

      try {
        const currentMedic = await getCurrentMedic(resourceHref);
        const currentSchedules = await listSchedules(currentMedic.id);

        if (cancelled) {
          return;
        }

        setMedic(currentMedic);
        setSchedules(currentSchedules);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("schedulesPage.unavailableDescription"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void load();

    return () => {
      cancelled = true;
    };
  }, [currentUser, t]);

  const groupedSchedules = useMemo(() => {
    const groups = new Map<string, Schedule[]>();

    WEEKDAYS.forEach((weekday) => {
      groups.set(weekday, []);
    });

    schedules
      .slice()
      .sort((left, right) => {
        const weekdayDelta = weekdayOrder(left.weekday) - weekdayOrder(right.weekday);
        if (weekdayDelta !== 0) {
          return weekdayDelta;
        }
        return (left.startTime ?? "").localeCompare(right.startTime ?? "");
      })
      .forEach((schedule) => {
        const weekday = schedule.weekday ?? "MONDAY";
        groups.set(weekday, [...(groups.get(weekday) ?? []), schedule]);
      });

    return groups;
  }, [schedules]);

  function focusField(fieldName: string) {
    if (typeof document === "undefined") {
      return;
    }

    const element = document.querySelector<HTMLElement>(`[name="${fieldName}"]`);
    if (!element) {
      return;
    }

    element.scrollIntoView({ behavior: "smooth", block: "center" });
    element.focus();
  }

  function setField<K extends keyof FormState>(field: K, value: FormState[K]) {
    setForm((current) => ({ ...current, [field]: value }));
    setFieldErrors((current) => {
      const next = { ...current };
      delete next[field];
      return next;
    });
  }

  function toggleWeekday(weekday: string) {
    setForm((current) => ({
      ...current,
      weekdays: current.weekdays.includes(weekday)
        ? current.weekdays.filter((day) => day !== weekday)
        : [...current.weekdays, weekday],
    }));
    setFieldErrors((current) => {
      const next = { ...current };
      delete next.weekdays;
      return next;
    });
  }

  async function refreshSchedules(currentMedicId: string) {
    const currentSchedules = await listSchedules(currentMedicId);
    setSchedules(currentSchedules);
  }

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setSuccessMessage(null);
    setFieldErrors({});

    if (!medic) {
      return;
    }

    const clientErrors: Record<string, string> = {};
    if (form.weekdays.length === 0) {
      clientErrors.weekdays = t("schedulesPage.noWeekdaySelected");
    }
    if (!form.startTime) {
      clientErrors.startTime = t("schedulesPage.startTimeRequired");
    }
    if (!form.endTime) {
      clientErrors.endTime = t("schedulesPage.endTimeRequired");
    }
    if (form.startTime && form.endTime && form.endTime <= form.startTime) {
      clientErrors.endTime = t("schedulesPage.endAfterStart");
    }
    if (Object.keys(clientErrors).length > 0) {
      setFieldErrors(clientErrors);
      const firstField = ["weekdays", "startTime", "endTime"].find((field) => clientErrors[field]);
      if (firstField) {
        focusField(firstField);
      }
      return;
    }

    setIsSubmitting(true);
    const selectedWeekdays = [...form.weekdays].sort((left, right) => weekdayOrder(left) - weekdayOrder(right));

    try {
      await createSchedules({
        medicId: medic.id,
        weekdays: selectedWeekdays,
        startTime: form.startTime,
        endTime: form.endTime,
      });
      await refreshSchedules(medic.id);
      setForm((current) => ({
        ...current,
        startTime: "",
        endTime: "",
      }));
      setSuccessMessage(
        selectedWeekdays.length > 1
          ? t("schedulesPage.createSuccessMany", { count: selectedWeekdays.length })
          : t("schedulesPage.createSuccess"),
      );
    } catch (error) {
      const nextFieldErrors = translateApiFieldErrors(getApiFieldErrors(error), t);
      if (Object.keys(nextFieldErrors).length > 0) {
        setFieldErrors(nextFieldErrors);
        const firstField =
          ["weekdays", "startTime", "endTime"].find((fieldName) => nextFieldErrors[fieldName]) ??
          Object.keys(nextFieldErrors)[0];
        if (firstField) {
          focusField(firstField);
        }
      }
      const detail =
        nextFieldErrors.weekdays ??
        nextFieldErrors.startTime ??
        nextFieldErrors.endTime ??
        getApiDetail(error) ??
        t("schedulesPage.saveError");
      if (Object.keys(nextFieldErrors).length === 0) {
        setErrorMessage(detail);
      }
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleDelete(scheduleId: string) {
    if (!medic) {
      return;
    }

    setDeletingId(scheduleId);
    setErrorMessage(null);
    setSuccessMessage(null);

    try {
      await deleteSchedule(scheduleId);
      await refreshSchedules(medic.id);
      setSuccessMessage(t("schedulesPage.deleteSuccess"));
    } catch (error) {
      setErrorMessage(getApiDetail(error) ?? t("schedulesPage.deleteError"));
    } finally {
      setDeletingId(null);
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("schedulesPage.loading")}>{t("schedulesPage.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !medic) {
    return (
      <PageStatusCard title={t("schedulesPage.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  if (!medic) {
    return (
      <PageStatusCard title={t("schedulesPage.unavailable")}>
        <span className="text-red-600">{t("schedulesPage.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  return (
    <div className="grid gap-6">
      <FeedbackBanner errorMessage={errorMessage} successMessage={successMessage} />

      <SectionCard title={t("schedulesPage.formTitle")}>
        <form className="grid gap-5" onSubmit={handleSubmit}>
          <div className="grid gap-2">
            <span className="text-sm font-medium text-slate-900">{t("schedulesPage.weekdays")}</span>
            <div className="flex flex-wrap gap-2">
              {WEEKDAYS.map((weekday) => {
                const selected = form.weekdays.includes(weekday);
                return (
                  <button
                    className={`rounded-xl border px-3 py-2 text-sm font-medium capitalize transition ${
                      selected
                        ? "border-[#0d47a1] bg-[#0d47a1] text-white"
                        : "border-slate-200 bg-white text-slate-700 hover:bg-slate-50"
                    }`}
                    key={weekday}
                    name="weekdays"
                    onClick={() => toggleWeekday(weekday)}
                    type="button"
                  >
                    {formatWeekday(weekday, locale)}
                  </button>
                );
              })}
            </div>
            <p className="text-xs text-slate-500">{t("schedulesPage.weekdaysHint")}</p>
            {fieldErrors.weekdays ? <span className="text-xs text-red-600">{fieldErrors.weekdays}</span> : null}
          </div>

          <div className="grid gap-4 md:grid-cols-2">
            <InputField
              error={fieldErrors.startTime}
              label={t("schedulesPage.startTime")}
              name="startTime"
              onChange={(value) => setField("startTime", value)}
              type="time"
              value={form.startTime}
            />
            <InputField
              error={fieldErrors.endTime}
              label={t("schedulesPage.endTime")}
              name="endTime"
              onChange={(value) => setField("endTime", value)}
              type="time"
              value={form.endTime}
            />
          </div>

          <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
            <p className="text-sm font-medium text-slate-900">{t("schedulesPage.guidelinesTitle")}</p>
            <ul className="mt-2 space-y-1 text-sm text-slate-600">
              <li>{t("schedulesPage.guidelineDuration")}</li>
              <li>{t("schedulesPage.guidelineBusinessHours")}</li>
              <li>{t("schedulesPage.guidelineOverlap")}</li>
            </ul>
          </div>

          <div className="flex justify-end">
            <button
              className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-5 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
              disabled={isSubmitting}
              type="submit"
            >
              {isSubmitting ? t("schedulesPage.saving") : t("schedulesPage.submit")}
            </button>
          </div>
        </form>
      </SectionCard>

      <SectionCard title={t("schedulesPage.previewTitle")}>
        {schedules.length === 0 ? (
          <p className="text-sm text-slate-500">{t("schedulesPage.emptyDescription")}</p>
        ) : (
          <div className="grid gap-4 xl:grid-cols-2">
            {WEEKDAYS.map((weekday) => (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={weekday}>
                <h3 className="text-sm font-semibold text-slate-900">{formatWeekday(weekday, locale)}</h3>
                {groupedSchedules.get(weekday)?.length ? (
                  <div className="mt-3 grid gap-3">
                    {groupedSchedules.get(weekday)?.map((schedule) => (
                      <ScheduleRow
                        deleting={deletingId === schedule.id}
                        key={schedule.id}
                        onDelete={() => handleDelete(schedule.id)}
                        timeLabel={formatTimeRange(schedule.startTime, schedule.endTime, locale)}
                        t={t}
                      />
                    ))}
                  </div>
                ) : (
                  <p className="mt-3 text-sm text-slate-500">{t("schedulesPage.emptyDay")}</p>
                )}
              </div>
            ))}
          </div>
        )}
      </SectionCard>

      {schedules.length > 0 ? (
        <SectionCard title={t("schedulesPage.listTitle")}>
          <div className="grid gap-3">
            {schedules
              .slice()
              .sort((left, right) => {
                const weekdayDelta = weekdayOrder(left.weekday) - weekdayOrder(right.weekday);
                if (weekdayDelta !== 0) {
                  return weekdayDelta;
                }
                return (left.startTime ?? "").localeCompare(right.startTime ?? "");
              })
              .map((schedule) => (
                <div
                  className="flex flex-col gap-4 rounded-2xl border border-slate-200 bg-white px-4 py-4 md:flex-row md:items-center md:justify-between"
                  key={schedule.id}
                >
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{formatWeekday(schedule.weekday, locale)}</p>
                    <p className="mt-1 text-sm text-slate-600">{formatTimeRange(schedule.startTime, schedule.endTime, locale)}</p>
                  </div>
                  <button
                    className="inline-flex items-center justify-center rounded-xl border border-red-200 bg-red-50 px-4 py-2.5 text-sm font-medium text-red-700 transition hover:bg-red-100 disabled:cursor-not-allowed disabled:opacity-50"
                    disabled={deletingId === schedule.id}
                    onClick={() => handleDelete(schedule.id)}
                    type="button"
                  >
                    {deletingId === schedule.id ? t("schedulesPage.deleting") : t("schedulesPage.delete")}
                  </button>
                </div>
              ))}
          </div>
        </SectionCard>
      ) : null}
    </div>
  );
}

function ScheduleRow({
  deleting,
  onDelete,
  t,
  timeLabel,
}: {
  deleting: boolean;
  onDelete: () => void;
  t: (key: string, values?: Record<string, string | number>) => string;
  timeLabel: string;
}) {
  return (
    <div className="flex items-center justify-between gap-3 rounded-2xl border border-slate-200 bg-white px-4 py-3">
      <p className="text-sm text-slate-700">{timeLabel}</p>
      <button
        className="inline-flex items-center justify-center rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-xs font-medium text-red-700 transition hover:bg-red-100 disabled:cursor-not-allowed disabled:opacity-50"
        disabled={deleting}
        onClick={onDelete}
        type="button"
      >
        {deleting ? t("schedulesPage.deleting") : t("schedulesPage.delete")}
      </button>
    </div>
  );
}

function InputField({
  error,
  label,
  name,
  onChange,
  type = "text",
  value,
}: {
  error?: string;
  label: string;
  name: string;
  onChange: (value: string) => void;
  type?: string;
  value: string;
}) {
  return (
    <label className="flex flex-col gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <input
        className={`w-full rounded-2xl border bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition ${
          error ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15" : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        }`}
        name={name}
        onChange={(event) => onChange(event.target.value)}
        type={type}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}

function weekdayOrder(weekday: string | null) {
  return WEEKDAYS.indexOf((weekday ?? "MONDAY") as (typeof WEEKDAYS)[number]);
}

function formatWeekday(weekday: string | null, locale: string) {
  if (!weekday) {
    return "-";
  }

  const map: Record<string, number> = {
    MONDAY: 1,
    TUESDAY: 2,
    WEDNESDAY: 3,
    THURSDAY: 4,
    FRIDAY: 5,
    SATURDAY: 6,
    SUNDAY: 0,
  };

  const dayIndex = map[weekday];
  if (dayIndex === undefined) {
    return weekday;
  }

  const reference = new Date(Date.UTC(2024, 0, 7 + dayIndex));
  return new Intl.DateTimeFormat(locale, { weekday: "long", timeZone: "UTC" }).format(reference);
}

function formatTimeRange(startTime: string | null, endTime: string | null, locale: string) {
  if (!startTime || !endTime) {
    return "-";
  }

  try {
    const start = new Date(`1970-01-01T${extractTimePart(startTime)}`);
    const end = new Date(`1970-01-01T${extractTimePart(endTime)}`);
    const formatter = new Intl.DateTimeFormat(locale, {
      hour: "2-digit",
      minute: "2-digit",
    });
    return `${formatter.format(start)} - ${formatter.format(end)}`;
  } catch {
    return `${startTime} - ${endTime}`;
  }
}

function extractTimePart(value: string) {
  return value.includes("T") ? value.split("T")[1] : value;
}
