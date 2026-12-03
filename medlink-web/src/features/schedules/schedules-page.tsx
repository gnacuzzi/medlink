"use client";

import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getCurrentMedic } from "@/src/lib/api/resources";
import { createSchedules, deleteSchedule, deleteScheduleSlot, listSchedules } from "@/src/lib/api/schedules";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import type { Medic } from "@/src/types/medic";
import type { Schedule } from "@/src/types/schedule";

import { FeedbackBanner, PageStatusCard, SectionCard } from "@/src/features/prescriptions/ui";

type FormState = {
  weekdays: string[];
  startTime: string;
  endTime: string;
};

type IntervalRemovalState = {
  schedule: Schedule;
  slotStartTime: string;
};

type ScheduleSlot = {
  schedule: Schedule;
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

const MINUTE_OPTIONS = Array.from({ length: 60 }, (_, minute) => String(minute).padStart(2, "0"));
const HOUR_OPTIONS = MINUTE_OPTIONS.slice(0, 24);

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
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();
  const { startSubmission: startDeletion, finishSubmission: finishDeletion } = useSubmission();
  const [deletingId, setDeletingId] = useState<string | null>(null);
  const [intervalRemoval, setIntervalRemoval] = useState<IntervalRemovalState | null>(null);
  const [intervalErrors, setIntervalErrors] = useState<Record<string, string>>({});

  useEffect(() => {
    if (currentUser?.role !== "MEDIC" || !currentUser.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("schedulesPage.forbidden"));
      return;
    }

    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function load() {
      setIsLoading(true);

      try {
        const currentMedic = await getCurrentMedic(resourceHref);
        const currentSchedules = await listSchedules(currentMedic.id, currentMedic.links.schedules);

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

  async function refreshSchedules(currentMedic: Medic) {
    const currentSchedules = await listSchedules(currentMedic.id, currentMedic.links.schedules);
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

    if (!startSubmission()) return;
    const selectedWeekdays = [...form.weekdays].sort((left, right) => weekdayOrder(left) - weekdayOrder(right));

    try {
      await createSchedules({
        medicId: medic.id,
        weekdays: selectedWeekdays,
        startTime: form.startTime,
        endTime: form.endTime,
      });
      await refreshSchedules(medic);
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
      if (nextFieldErrors.form || Object.keys(nextFieldErrors).length === 0) {
        setErrorMessage(getApiFormMessage(error, t, "schedulesPage.saveError"));
      }
    } finally {
      finishSubmission();
    }
  }

  async function handleDelete(schedule: Schedule) {
    if (!medic || !startDeletion()) {
      return;
    }

    setDeletingId(schedule.id);
    setErrorMessage(null);
    setSuccessMessage(null);

    try {
      await deleteSchedule(schedule.id, schedule.links.self);
      await refreshSchedules(medic);
      setSuccessMessage(t("schedulesPage.deleteSuccess"));
    } catch (error) {
      setErrorMessage(getApiFormMessage(error, t, "schedulesPage.deleteError"));
    } finally {
      finishDeletion();
      setDeletingId(null);
    }
  }

  function openIntervalRemoval(schedule: Schedule, slotStartTime = "") {
    setIntervalRemoval({ schedule, slotStartTime });
    setIntervalErrors({});
    setErrorMessage(null);
    setSuccessMessage(null);
  }

  async function handleIntervalRemoval(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!medic || !intervalRemoval) {
      return;
    }

    const { schedule, slotStartTime } = intervalRemoval;
    if (!slotStartTime) {
      setIntervalErrors({ form: t("schedulesPage.slotRequired") });
      return;
    }

    if (!startDeletion()) return;
    setDeletingId(schedule.id);
    setIntervalErrors({});
    try {
      await deleteScheduleSlot(schedule.id, slotStartTime, schedule.links.self);
      await refreshSchedules(medic);
      setIntervalRemoval(null);
      setSuccessMessage(t("schedulesPage.intervalDeleteSuccess"));
    } catch (error) {
      setIntervalErrors({ form: getApiFormMessage(error, t, "schedulesPage.intervalDeleteError") });
    } finally {
      finishDeletion();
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
            <TimeField
              error={fieldErrors.startTime}
              label={t("schedulesPage.startTime")}
              hourLabel={t("schedulesPage.hour")}
              minuteLabel={t("schedulesPage.minutes")}
              name="startTime"
              onChange={(value) => setField("startTime", value)}
              value={form.startTime}
            />
            <TimeField
              error={fieldErrors.endTime}
              label={t("schedulesPage.endTime")}
              hourLabel={t("schedulesPage.hour")}
              minuteLabel={t("schedulesPage.minutes")}
              name="endTime"
              onChange={(value) => setField("endTime", value)}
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
          <WeeklyScheduleCalendar
            isDeleting={deletingId !== null}
            durationMinutes={medic.appointmentDurationMinutes ?? 30}
            locale={locale}
            onSlotClick={(slot) => openIntervalRemoval(slot.schedule, slot.startTime)}
            schedules={schedules}
            t={t}
          />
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
                  <ScheduleActions
                    deleting={deletingId === schedule.id}
                    disabled={deletingId !== null}
                    onDelete={() => handleDelete(schedule)}
                    onPartialDelete={() => openIntervalRemoval(schedule)}
                    t={t}
                  />
                </div>
              ))}
          </div>
        </SectionCard>
      ) : null}

      {intervalRemoval ? (
        <div aria-labelledby="interval-removal-title" aria-modal="true" className="fixed inset-0 z-50 grid place-items-center bg-slate-950/40 p-4" role="dialog">
          <form className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-xl" onSubmit={handleIntervalRemoval}>
            <h2 className="text-lg font-semibold text-slate-950" id="interval-removal-title">
              {t("schedulesPage.intervalDeleteTitle")}
            </h2>
            <p className="mt-2 text-sm text-slate-600">
              {t("schedulesPage.intervalDeleteDescription", {
                interval: formatTimeRange(intervalRemoval.schedule.startTime, intervalRemoval.schedule.endTime, locale),
                duration: medic?.appointmentDurationMinutes ?? 30,
              })}
            </p>
            <div aria-label={t("schedulesPage.availableSlots")} className="mt-5 grid grid-cols-2 gap-2 sm:grid-cols-3" role="group">
              {buildScheduleSlots(intervalRemoval.schedule, medic?.appointmentDurationMinutes ?? 30).map((slot) => {
                const selected = intervalRemoval.slotStartTime === slot.startTime;
                return (
                  <button
                    aria-pressed={selected}
                    className={`rounded-xl border px-3 py-2.5 text-sm font-medium transition ${selected
                      ? "border-red-600 bg-red-50 text-red-700"
                      : "border-slate-200 text-slate-700 hover:bg-slate-50"}`}
                    key={slot.startTime}
                    onClick={() => {
                      setIntervalRemoval((current) => current ? { ...current, slotStartTime: slot.startTime } : current);
                      setIntervalErrors({});
                    }}
                    type="button"
                  >
                    {formatTimeRange(slot.startTime, slot.endTime, locale)}
                  </button>
                );
              })}
            </div>
            {intervalErrors.form ? <p className="mt-3 text-sm text-red-600">{intervalErrors.form}</p> : null}
            <p className="mt-3 text-xs text-slate-500">{t("schedulesPage.intervalDeleteHint")}</p>
            <div className="mt-6 flex justify-end gap-3">
              <button
                className="rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50"
                disabled={deletingId === intervalRemoval.schedule.id}
                onClick={() => setIntervalRemoval(null)}
                type="button"
              >
                {t("schedulesPage.cancel")}
              </button>
              <button
                className="rounded-xl bg-red-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-red-700 disabled:cursor-not-allowed disabled:opacity-50"
                disabled={!intervalRemoval.slotStartTime || deletingId !== null}
                type="submit"
              >
                {deletingId === intervalRemoval.schedule.id
                  ? t("schedulesPage.deleting")
                  : t("schedulesPage.removeInterval")}
              </button>
            </div>
          </form>
        </div>
      ) : null}
    </div>
  );
}

function WeeklyScheduleCalendar({
  isDeleting,
  durationMinutes,
  locale,
  onSlotClick,
  schedules,
  t,
}: {
  isDeleting: boolean;
  durationMinutes: number;
  locale: string;
  onSlotClick: (slot: ScheduleSlot) => void;
  schedules: Schedule[];
  t: (key: string, values?: Record<string, string | number>) => string;
}) {
  const slots = schedules.flatMap((schedule) =>
    buildScheduleSlots(schedule, durationMinutes).map((slot) => ({ ...slot, schedule })),
  );
  const rowStartTimes = buildRowStartTimes(slots.map((slot) => slot.startTime), durationMinutes);
  const slotsByCell = new Map(
    slots.map((slot) => [`${slot.schedule.weekday ?? ""}-${slot.startTime}`, slot]),
  );

  return (
    <div>
      <p className="mb-4 text-sm text-slate-600">
        {t("schedulesPage.calendarHint", { duration: durationMinutes })}
      </p>
      <div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white shadow-sm">
        <div
          aria-label={t("schedulesPage.calendarLabel")}
          className="min-w-[960px]"
          role="grid"
        >
          <div className="grid grid-cols-[7rem_repeat(7,minmax(7.5rem,1fr))] bg-slate-50" role="row">
            <div className="flex min-h-14 items-center justify-center border-r border-slate-200 px-3 text-xs font-semibold uppercase tracking-wide text-slate-500" role="columnheader">
              {t("schedulesPage.startTime")}
            </div>
            {WEEKDAYS.map((weekday) => (
              <div
                className="flex min-h-14 items-center justify-center border-r border-slate-200 px-3 text-center text-sm font-semibold text-slate-900 last:border-r-0"
                key={weekday}
                role="columnheader"
              >
                {formatWeekday(weekday, locale)}
              </div>
            ))}
          </div>

          {rowStartTimes.map((startTime) => (
            <div
              className="grid grid-cols-[7rem_repeat(7,minmax(7.5rem,1fr))] border-t border-slate-200"
              key={startTime}
              role="row"
            >
              <div className="flex min-h-16 items-center justify-center border-r border-slate-200 bg-slate-50 px-3 text-sm font-medium tabular-nums text-slate-600" role="rowheader">
                {startTime}
              </div>
              {WEEKDAYS.map((weekday) => {
                const slot = slotsByCell.get(`${weekday}-${startTime}`);
                return (
                  <div className="min-h-16 border-r border-slate-200 p-1.5 last:border-r-0" key={weekday} role="gridcell">
                    {slot ? (
                      <button
                        aria-label={t("schedulesPage.calendarSlotLabel", {
                          day: formatWeekday(weekday, locale),
                          interval: formatTimeRange(slot.startTime, slot.endTime, locale),
                        })}
                        className="flex min-h-12 w-full items-center justify-center rounded-xl border border-[#0d47a1]/25 bg-[#0d47a1]/10 px-2 py-2 text-center text-xs font-semibold text-[#0d47a1] transition hover:border-[#0d47a1]/50 hover:bg-[#0d47a1]/20 focus:outline-none focus:ring-2 focus:ring-[#0d47a1]/30 disabled:cursor-not-allowed disabled:opacity-50"
                        disabled={isDeleting}
                        onClick={() => onSlotClick(slot)}
                        type="button"
                      >
                        <span>
                          <span className="block">{t("schedulesPage.available")}</span>
                          <span className="mt-0.5 block whitespace-nowrap font-medium tabular-nums">
                            {formatTimeRange(slot.startTime, slot.endTime, locale)}
                          </span>
                        </span>
                      </button>
                    ) : null}
                  </div>
                );
              })}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function ScheduleActions({
  deleting,
  disabled,
  onDelete,
  onPartialDelete,
  t,
}: {
  deleting: boolean;
  disabled: boolean;
  onDelete: () => void;
  onPartialDelete: () => void;
  t: (key: string, values?: Record<string, string | number>) => string;
}) {
  return (
    <div className="flex flex-wrap justify-end gap-2">
      <button
        className="inline-flex items-center justify-center rounded-xl border border-amber-200 bg-amber-50 px-4 py-2.5 text-sm font-medium text-amber-800 transition hover:bg-amber-100 disabled:cursor-not-allowed disabled:opacity-50"
        disabled={disabled}
        onClick={onPartialDelete}
        type="button"
      >
        {t("schedulesPage.removeInterval")}
      </button>
      <button
        className="inline-flex items-center justify-center rounded-xl border border-red-200 bg-red-50 px-4 py-2.5 text-sm font-medium text-red-700 transition hover:bg-red-100 disabled:cursor-not-allowed disabled:opacity-50"
        disabled={disabled}
        onClick={onDelete}
        type="button"
      >
        {deleting ? t("schedulesPage.deleting") : t("schedulesPage.delete")}
      </button>
    </div>
  );
}

function TimeField({
  error,
  label,
  hourLabel,
  minuteLabel,
  name,
  onChange,
  value,
}: {
  error?: string;
  label: string;
  hourLabel: string;
  minuteLabel: string;
  name: string;
  onChange: (value: string) => void;
  value: string;
}) {
  const [hour, minute = "00"] = value.split(":");
  const errorId = error ? `${name}-error` : undefined;
  const selectClassName = `w-full rounded-xl border bg-white px-3 py-2.5 text-sm tabular-nums text-slate-950 transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#0d47a1] disabled:bg-transparent disabled:text-slate-500 ${
    error ? "border-red-300" : "border-slate-200 hover:border-slate-400"
  }`;

  return (
    <fieldset className="min-w-0">
      <legend className="mb-2 text-sm font-medium text-slate-900">{label}</legend>
      <div className="grid grid-cols-[minmax(0,1fr)_auto_minmax(0,1fr)] items-center gap-2 rounded-2xl border border-slate-200 bg-slate-50 p-2">
        <select
          aria-label={`${label} · ${hourLabel}`}
          aria-describedby={errorId}
          aria-invalid={Boolean(error)}
          className={selectClassName}
          name={name}
          onChange={(event) => onChange(event.target.value ? `${event.target.value}:${minute}` : "")}
          value={hour}
        >
          <option value="">{hourLabel}</option>
          {HOUR_OPTIONS.map((option) => <option key={option}>{option}</option>)}
        </select>
        <span aria-hidden="true" className="font-semibold text-slate-500">:</span>
        <select
          aria-label={`${label} · ${minuteLabel}`}
          aria-describedby={errorId}
          aria-invalid={Boolean(error)}
          className={selectClassName}
          disabled={!hour}
          onChange={(event) => onChange(`${hour}:${event.target.value}`)}
          value={hour ? minute : ""}
        >
          {!hour && <option value="">{minuteLabel}</option>}
          {MINUTE_OPTIONS.map((option) => <option key={option}>{option}</option>)}
        </select>
      </div>
      {error && <p className="mt-2 text-xs text-red-600" id={errorId}>{error}</p>}
    </fieldset>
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

function normalizeTime(value: string | null) {
  return value ? extractTimePart(value).slice(0, 5) : "";
}

function buildScheduleSlots(schedule: Schedule, durationMinutes: number) {
  const scheduleStart = normalizeTime(schedule.startTime);
  const scheduleEnd = normalizeTime(schedule.endTime);
  if (!scheduleStart || !scheduleEnd || durationMinutes <= 0) {
    return [];
  }

  const slots: Array<{ startTime: string; endTime: string }> = [];
  let startMinutes = minutesSinceMidnight(scheduleStart);
  const endMinutes = minutesSinceMidnight(scheduleEnd);
  while (startMinutes + durationMinutes <= endMinutes) {
    slots.push({
      startTime: formatMinutes(startMinutes),
      endTime: formatMinutes(startMinutes + durationMinutes),
    });
    startMinutes += durationMinutes;
  }
  return slots;
}

function buildRowStartTimes(slotStartTimes: string[], durationMinutes: number) {
  const startTimes = new Set(slotStartTimes);
  if (startTimes.size === 0 || durationMinutes <= 0) {
    return Array.from(startTimes).sort();
  }

  const sortedMinutes = Array.from(startTimes).map(minutesSinceMidnight).sort((a, b) => a - b);
  const lastMinutes = sortedMinutes[sortedMinutes.length - 1];
  for (let minutes = sortedMinutes[0]; minutes <= lastMinutes; minutes += durationMinutes) {
    startTimes.add(formatMinutes(minutes));
  }
  return Array.from(startTimes).sort();
}

function minutesSinceMidnight(time: string) {
  const [hour, minute] = time.split(":").map(Number);
  return hour * 60 + minute;
}

function formatMinutes(totalMinutes: number) {
  const hour = Math.floor(totalMinutes / 60);
  const minute = totalMinutes % 60;
  return `${String(hour).padStart(2, "0")}:${String(minute).padStart(2, "0")}`;
}
