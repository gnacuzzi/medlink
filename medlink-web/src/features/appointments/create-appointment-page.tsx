"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import {
  createAppointment,
  getMedic,
  getPatient,
  listAppointmentAvailability,
  listPatients,
  type PaginatedCollection,
} from "@/src/lib/api/appointments";
import { listMedics } from "@/src/lib/api/medics";
import { getCurrentMedic, getCurrentPatient } from "@/src/lib/api/resources";
import { listSchedules } from "@/src/lib/api/schedules";
import { getApiFieldErrors, getApiFormMessage } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import { formatConsultationPrice } from "@/src/lib/consultation-details";
import { pageFromSearchParams, pageSizeFromSearchParams, useUrlListState } from "@/src/lib/hooks/use-url-list-state";
import type { AppointmentAvailabilityDay } from "@/src/types/appointment-availability";
import type { Medic, MedicSummary } from "@/src/types/medic";
import type { Patient, PatientSummary } from "@/src/types/patient";
import type { Schedule } from "@/src/types/schedule";

import { translateAppointmentFieldErrors } from "@/src/features/appointments/ui";
import { FeedbackBanner, PageStatusCard, SectionCard, SecondaryLink } from "@/src/features/prescriptions/ui";

type ViewMode = "LINKED" | "ALL";

type MedicFilters = {
  specialty: string;
  licenseNumber: string;
};

type PatientFilters = {
  affiliateNumber: string;
  idNumber: string;
  coverageName: string;
};

type FormState = {
  reason: string;
};

export function CreateAppointmentPage() {
  const router = useRouter();
  const { searchParams, setParams } = useUrlListState();
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [currentMedic, setCurrentMedic] = useState<Medic | null>(null);
  const [currentPatient, setCurrentPatient] = useState<Patient | null>(null);
  const [selectedMedic, setSelectedMedic] = useState<MedicSummary | Medic | null>(null);
  const [medicCoverage, setMedicCoverage] = useState<{ id: string; names: string[] | null } | null>(null);
  const [selectedPatient, setSelectedPatient] = useState<PatientSummary | null>(null);
  const [medics, setMedics] = useState<PaginatedCollection<MedicSummary> | null>(null);
  const [patients, setPatients] = useState<PaginatedCollection<PatientSummary> | null>(null);
  const [schedules, setSchedules] = useState<Schedule[]>([]);
  const [availability, setAvailability] = useState<AppointmentAvailabilityDay[]>([]);
  const [selectedDate, setSelectedDate] = useState("");
  const [selectedDateTime, setSelectedDateTime] = useState("");
  const [selectionMode, setSelectionMode] = useState<ViewMode>("LINKED");
  const [medicFilters, setMedicFilters] = useState<MedicFilters>({ specialty: "", licenseNumber: "" });
  const [patientFilters, setPatientFilters] = useState<PatientFilters>({ affiliateNumber: "", idNumber: "", coverageName: "" });
  const [form, setForm] = useState<FormState>({ reason: "" });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isSelectionLoading, setIsSelectionLoading] = useState(false);
  const [isAvailabilityLoading, setIsAvailabilityLoading] = useState(false);
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();

  const initialMedicId = searchParams.get("medicId") ?? "";
  const initialPatientId = searchParams.get("patientId") ?? "";
  const selectionPage = pageFromSearchParams(searchParams);
  const selectionPageSize = pageSizeFromSearchParams(searchParams);
  const isPatient = currentUser?.role === "PATIENT";
  const isMedic = currentUser?.role === "MEDIC";

  useEffect(() => {
    if (!isPatient || !selectedMedic || "email" in selectedMedic) {
      return;
    }
    let cancelled = false;
    const { id, links } = selectedMedic;
    void getMedic(links.self).then(
      (medic) => {
        if (!cancelled) setMedicCoverage({ id, names: medic.acceptedCoverageNames ?? [] });
      },
      () => {
        if (!cancelled) setMedicCoverage({ id, names: null });
      },
    );
    return () => { cancelled = true; };
  }, [isPatient, selectedMedic]);

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("appointmentForm.unavailableDescription"));
      return;
    }

    if (!isPatient && !isMedic) {
      setIsLoading(false);
      setErrorMessage(t("appointmentForm.forbidden"));
      return;
    }

    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function bootstrap() {
      setIsLoading(true);

      try {
        if (isPatient) {
          const patient = await getCurrentPatient(resourceHref);
          const medic = initialMedicId ? await getMedic(initialMedicId) : null;

          if (cancelled) {
            return;
          }

          setCurrentPatient(patient);
          setSelectedPatient(patient);
          setSelectedMedic(medic);
        } else {
          const medic = await getCurrentMedic(resourceHref);
          const patient = initialPatientId ? await getPatient(initialPatientId) : null;

          if (cancelled) {
            return;
          }

          setCurrentMedic(medic);
          setSelectedMedic(medic);
          setSelectedPatient(patient);
        }

        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("appointmentForm.unavailableDescription"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void bootstrap();

    return () => {
      cancelled = true;
    };
  }, [currentUser, initialMedicId, initialPatientId, isMedic, isPatient, t]);

  useEffect(() => {
    const medicId = selectedMedic?.id;
    const patientId = selectedPatient?.id;
    const schedulesHref = selectedMedic?.links.schedules;

    if (!medicId || !patientId) {
      setSchedules([]);
      setAvailability([]);
      setSelectedDate("");
      setSelectedDateTime("");
      return;
    }

    const medicIdValue: string = medicId;
    const patientIdValue: string = patientId;
    let cancelled = false;

    async function loadAvailability() {
      setIsAvailabilityLoading(true);

      try {
        const from = new Date().toISOString().slice(0, 10);
        const [nextSchedules, nextAvailability] = await Promise.all([
          listSchedules(medicIdValue, schedulesHref),
          listAppointmentAvailability({ medicId: medicIdValue, patientId: patientIdValue, from, days: 15 }),
        ]);

        if (cancelled) {
          return;
        }

        setSchedules(nextSchedules);
        setAvailability(nextAvailability);

        const firstAvailableDay = nextAvailability.find((day) => day.slots.some((slot) => slot.available));
        const fallbackDate = firstAvailableDay?.date ?? nextAvailability[0]?.date ?? "";
        setSelectedDate((current) =>
          current && nextAvailability.some((day) => day.date === current) ? current : fallbackDate,
        );
        setSelectedDateTime("");
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("appointmentForm.availabilityError"));
        }
      } finally {
        if (!cancelled) {
          setIsAvailabilityLoading(false);
        }
      }
    }

    void loadAvailability();

    return () => {
      cancelled = true;
    };
  }, [selectedMedic, selectedPatient, t]);

  useEffect(() => {
    if ((isPatient && selectedMedic) || (isMedic && selectedPatient) || !currentUser) {
      return;
    }

    let cancelled = false;

    async function loadSelection() {
      setIsSelectionLoading(true);

      try {
        if (isPatient && currentPatient) {
          const nextMedics = await listMedics({
            patientId: selectionMode === "LINKED" ? currentPatient.id : undefined,
            specialty: medicFilters.specialty.trim() || undefined,
            licenseNumber: medicFilters.licenseNumber.trim() || undefined,
            page: selectionPage,
            pageSize: selectionPageSize,
          });

          if (!cancelled) {
            setMedics(nextMedics);
          }
        }

        if (isMedic && currentMedic) {
          const nextPatients = await listPatients({
            medicId: selectionMode === "LINKED" ? currentMedic.id : undefined,
            affiliateNumber: patientFilters.affiliateNumber.trim() || undefined,
            idNumber: patientFilters.idNumber.trim() || undefined,
            coverageName: patientFilters.coverageName.trim() || undefined,
            page: selectionPage,
            pageSize: selectionPageSize,
          });

          if (!cancelled) {
            setPatients(nextPatients);
          }
        }

        if (!cancelled) {
          setErrorMessage(null);
        }
      } catch {
        if (!cancelled) {
          setErrorMessage(t("appointmentForm.selectionError"));
        }
      } finally {
        if (!cancelled) {
          setIsSelectionLoading(false);
        }
      }
    }

    void loadSelection();

    return () => {
      cancelled = true;
    };
  }, [
    currentMedic,
    currentPatient,
    currentUser,
    isMedic,
    isPatient,
    medicFilters.licenseNumber,
    medicFilters.specialty,
    patientFilters.affiliateNumber,
    patientFilters.coverageName,
    patientFilters.idNumber,
    selectedMedic,
    selectedPatient,
    selectionMode,
    selectionPage,
    selectionPageSize,
    t,
  ]);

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

  function clearPartySelection() {
    setSelectedDate("");
    setSelectedDateTime("");
    setAvailability([]);
    setSchedules([]);
    if (isPatient) {
      setSelectedMedic(null);
    } else {
      setSelectedPatient(null);
    }
    setParams({ page: 1 });
  }

  function handleSelectMedic(medic: MedicSummary) {
    setSelectedMedic(medic);
    if (currentPatient) {
      setSelectedPatient(currentPatient);
    }
  }

  function handleSelectPatient(patient: PatientSummary) {
    setSelectedPatient(patient);
    if (currentMedic) {
      setSelectedMedic(currentMedic);
    }
  }

  function handleDateChange(date: string) {
    setSelectedDate(date);
    setSelectedDateTime("");
    setFieldErrors((current) => {
      const next = { ...current };
      delete next.appointmentAt;
      return next;
    });
  }

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setFieldErrors({});

    const medicId = selectedMedic?.id;
    const patientId = selectedPatient?.id;

    const clientErrors: Record<string, string> = {};
    if (!selectedDateTime) clientErrors.appointmentAt = t("appointmentForm.pickSlotError");
    if (!form.reason.trim()) clientErrors.reason = t("appointmentForm.reasonRequired");
    if (!medicId || !patientId) {
      setErrorMessage(t("appointmentForm.partyMissing"));
    }
    if (Object.keys(clientErrors).length > 0 || !medicId || !patientId) {
      setFieldErrors(clientErrors);
      const firstField = ["appointmentAt", "reason"].find((field) => clientErrors[field]);
      if (firstField) focusField(firstField);
      return;
    }

    if (!startSubmission()) return;

    try {
      const created = await createAppointment({
        medicId,
        patientId,
        appointmentAt: selectedDateTime,
        reason: form.reason.trim(),
      });

      router.push(`/appointments/detail?id=${created.id}&created=1`);
      router.refresh();
    } catch (error) {
      const { form, ...nextFieldErrors } = translateAppointmentFieldErrors(getApiFieldErrors(error), t);
      if (Object.keys(nextFieldErrors).length > 0) {
        setFieldErrors(nextFieldErrors);
        const firstField =
          ["appointmentAt", "reason", "medicId", "patientId"].find((fieldName) => nextFieldErrors[fieldName]) ??
          Object.keys(nextFieldErrors)[0];
        if (firstField) {
          focusField(firstField);
        }
        setErrorMessage(form ?? null);
      } else {
        setErrorMessage(form ?? getApiFormMessage(error, t, "appointmentForm.saveError"));
      }
    } finally {
      finishSubmission();
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("appointmentForm.loading")}>{t("appointmentForm.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !currentMedic && !currentPatient) {
    return (
      <PageStatusCard title={t("appointmentForm.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  const readyToSchedule = Boolean(selectedMedic && selectedPatient);
  const coverages = selectedMedic && "email" in selectedMedic
    ? selectedMedic.acceptedCoverageNames ?? []
    : medicCoverage?.id === selectedMedic?.id ? medicCoverage?.names : undefined;
  const selectedDay = availability.find((day) => day.date === selectedDate) ?? null;
  const availableSlots = selectedDay?.slots.filter((slot) => slot.available) ?? [];
  const linkedModeLabel = isPatient ? t("appointmentForm.myMedics") : t("appointmentForm.myPatients");
  const allModeLabel = isPatient ? t("appointmentForm.allMedics") : t("appointmentForm.allPatients");

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/appointments">
          {t("appointmentForm.back")}
        </Link>
        {readyToSchedule ? (
          <button
            className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
            onClick={clearPartySelection}
            type="button"
          >
            {t("appointmentForm.changeSelection")}
          </button>
        ) : null}
      </div>

      <FeedbackBanner errorMessage={errorMessage} />

      {!readyToSchedule ? (
        <SectionCard title={isPatient ? t("appointmentForm.selectMedicTitle") : t("appointmentForm.selectPatientTitle")}>
          <div className="mb-5 flex flex-wrap gap-2">
            <button
              className={`rounded-full px-4 py-2 text-sm font-medium transition ${
                selectionMode === "LINKED" ? "bg-[#0d47a1] text-white" : "bg-slate-100 text-slate-600 hover:bg-slate-200"
              }`}
              onClick={() => {
                setSelectionMode("LINKED");
                setParams({ page: 1 });
              }}
              type="button"
            >
              {linkedModeLabel}
            </button>
            <button
              className={`rounded-full px-4 py-2 text-sm font-medium transition ${
                selectionMode === "ALL" ? "bg-[#0d47a1] text-white" : "bg-slate-100 text-slate-600 hover:bg-slate-200"
              }`}
              onClick={() => {
                setSelectionMode("ALL");
                setParams({ page: 1 });
              }}
              type="button"
            >
              {allModeLabel}
            </button>
          </div>

          {isPatient ? (
            <div className="grid gap-4 md:grid-cols-2">
              <InputField
                label={t("appointmentForm.specialty")}
                name="specialty"
                onChange={(value) => {
                  setMedicFilters((current) => ({ ...current, specialty: value }));
                  setParams({ page: 1 });
                }}
                value={medicFilters.specialty}
              />
              <InputField
                label={t("appointmentForm.licenseNumber")}
                name="licenseNumber"
                onChange={(value) => {
                  setMedicFilters((current) => ({ ...current, licenseNumber: value }));
                  setParams({ page: 1 });
                }}
                value={medicFilters.licenseNumber}
              />
            </div>
          ) : (
            <div className="grid gap-4 md:grid-cols-3">
              <InputField
                label={t("appointmentForm.affiliateNumber")}
                name="affiliateNumber"
                onChange={(value) => {
                  setPatientFilters((current) => ({ ...current, affiliateNumber: value }));
                  setParams({ page: 1 });
                }}
                value={patientFilters.affiliateNumber}
              />
              <InputField
                label={t("appointmentForm.idNumber")}
                name="idNumber"
                onChange={(value) => {
                  setPatientFilters((current) => ({ ...current, idNumber: value }));
                  setParams({ page: 1 });
                }}
                value={patientFilters.idNumber}
              />
              <InputField
                label={t("appointmentForm.coverageName")}
                name="coverageName"
                onChange={(value) => {
                  setPatientFilters((current) => ({ ...current, coverageName: value }));
                  setParams({ page: 1 });
                }}
                value={patientFilters.coverageName}
              />
            </div>
          )}

          {isSelectionLoading ? (
            <p className="mt-6 text-sm text-slate-500">{t("appointmentForm.selectionLoading")}</p>
          ) : null}

          {isPatient && medics ? (
            <SelectableList
              emptyDescription={
                selectionMode === "LINKED"
                  ? t("appointmentForm.emptyLinkedMedics")
                  : t("appointmentForm.emptyAllMedics")
              }
              hasNext={medics.hasNext}
              hasPrevious={medics.hasPrevious}
              items={medics.items}
              nextLabel={t("appointmentsPage.next")}
              onNext={() => setParams({ page: selectionPage + 1 })}
              pageLabel={t("appointmentsPage.pageIndicator", { page: medics.page, total: medics.totalPages || 1 })}
              onPrevious={() => setParams({ page: Math.max(1, selectionPage - 1) })}
              pageSizeSelector={
                <PageSizeSelector
                  label={t("common.itemsPerPage")}
                  onChange={(value) => setParams({ pageSize: value, page: 1 })}
                  value={selectionPageSize}
                />
              }
              previousLabel={t("appointmentsPage.previous")}
              renderItem={(medic) => (
                <SelectableCard
                  key={medic.id}
                  actionLabel={t("appointmentForm.select")}
                  description={medic.specialty}
                  meta={[medic.licenseNumber, medic.city].filter(Boolean)}
                  title={`${medic.firstName} ${medic.lastName}`}
                  onSelect={() => handleSelectMedic(medic)}
                />
              )}
            />
          ) : null}

          {isMedic && patients ? (
            <SelectableList
              emptyDescription={
                selectionMode === "LINKED"
                  ? t("appointmentForm.emptyLinkedPatients")
                  : t("appointmentForm.emptyAllPatients")
              }
              hasNext={patients.hasNext}
              hasPrevious={patients.hasPrevious}
              items={patients.items}
              nextLabel={t("appointmentsPage.next")}
              onNext={() => setParams({ page: selectionPage + 1 })}
              pageLabel={t("appointmentsPage.pageIndicator", { page: patients.page, total: patients.totalPages || 1 })}
              onPrevious={() => setParams({ page: Math.max(1, selectionPage - 1) })}
              pageSizeSelector={
                <PageSizeSelector
                  label={t("common.itemsPerPage")}
                  onChange={(value) => setParams({ pageSize: value, page: 1 })}
                  value={selectionPageSize}
                />
              }
              previousLabel={t("appointmentsPage.previous")}
              renderItem={(patient) => (
                <SelectableCard
                  key={patient.id}
                  actionLabel={t("appointmentForm.select")}
                  description=""
                  meta={[]}
                  title={`${patient.firstName} ${patient.lastName}`}
                  onSelect={() => handleSelectPatient(patient)}
                />
              )}
            />
          ) : null}
        </SectionCard>
      ) : null}

      {readyToSchedule ? (
        <form className="grid gap-6" onSubmit={handleSubmit}>
          <SectionCard title={t("appointmentForm.summaryTitle")}>
            <div className="grid gap-4 md:grid-cols-2">
              <InfoBlock
                label={t("appointmentForm.medic")}
                value={selectedMedic ? `${selectedMedic.firstName} ${selectedMedic.lastName}` : "-"}
              />
              <InfoBlock
                label={t("appointmentForm.patient")}
                value={selectedPatient ? `${selectedPatient.firstName} ${selectedPatient.lastName}` : "-"}
              />
              {isPatient && (
                <>
                  <InfoBlock
                    label={t("consultation.price")}
                    value={formatConsultationPrice(selectedMedic?.appointmentPrice, locale) ?? t("consultation.priceMissing")}
                  />
                  <InfoBlock
                    label={t("consultation.coverages")}
                    value={coverages === undefined ? t("consultation.coveragesLoading")
                      : coverages === null ? t("consultation.coveragesUnavailable")
                      : coverages.join(", ") || t("consultation.coveragesMissing")}
                  />
                </>
              )}
            </div>
          </SectionCard>

          <SectionCard title={t("appointmentForm.scheduleTitle")}>
            {schedules.length === 0 ? (
              <p className="text-sm text-slate-500">{t("appointmentForm.emptySchedules")}</p>
            ) : (
              <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
                {schedules.map((schedule) => (
                  <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={schedule.id}>
                    <p className="text-sm font-semibold text-slate-900">{formatWeekday(schedule.weekday, locale)}</p>
                    <p className="mt-1 text-sm text-slate-600">
                      {formatTimeRange(schedule.startTime, schedule.endTime, locale)}
                    </p>
                  </div>
                ))}
              </div>
            )}
          </SectionCard>

          <SectionCard title={t("appointmentForm.slotTitle")}>
            {isAvailabilityLoading ? (
              <p className="text-sm text-slate-500">{t("appointmentForm.availabilityLoading")}</p>
            ) : (
              <>
                <div className="flex flex-wrap gap-2">
                  {availability.map((day) => {
                    const hasAvailableSlots = day.slots.some((slot) => slot.available);
                    return (
                      <button
                        className={`rounded-2xl border px-4 py-3 text-left text-sm transition ${
                          selectedDate === day.date
                            ? "border-[#0d47a1] bg-[#e8f1ff] text-[#0d47a1]"
                            : hasAvailableSlots
                              ? "border-slate-200 bg-white text-slate-700 hover:bg-slate-50"
                              : "border-slate-200 bg-slate-100 text-slate-400"
                        }`}
                        key={day.date}
                        onClick={() => handleDateChange(day.date)}
                        type="button"
                      >
                        <span className="block font-medium">{formatDisplayDate(day.date, locale)}</span>
                        <span className="mt-1 block text-xs">
                          {hasAvailableSlots ? t("appointmentForm.availableSlots") : t("appointmentForm.noSlots")}
                        </span>
                      </button>
                    );
                  })}
                </div>

                <div className="mt-5">
                  <p className="text-sm font-medium text-slate-900">{t("appointmentForm.pickSlot")}</p>
                  <div className="mt-3 grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
                    {availableSlots.map((slot) => {
                      const value = buildAppointmentDateTime(selectedDate, slot.startTime);
                      const isSelected = selectedDateTime === value;
                      return (
                        <button
                          className={`rounded-2xl border px-4 py-3 text-sm font-medium transition ${
                            isSelected
                              ? "border-[#0d47a1] bg-[#0d47a1] text-white"
                              : "border-slate-200 bg-white text-slate-700 hover:bg-slate-50"
                          }`}
                          key={`${selectedDate}-${slot.startTime}`}
                          name="appointmentAt"
                          onClick={() => {
                            setSelectedDateTime(value);
                            setFieldErrors((current) => {
                              const next = { ...current };
                              delete next.appointmentAt;
                              return next;
                            });
                          }}
                          type="button"
                        >
                          {formatTimeRange(slot.startTime, slot.endTime, locale)}
                        </button>
                      );
                    })}
                  </div>
                  {fieldErrors.appointmentAt ? <span className="mt-2 block text-xs text-red-600">{fieldErrors.appointmentAt}</span> : null}
                  {selectedDay && availableSlots.length === 0 ? (
                    <p className="mt-3 text-sm text-slate-500">{t("appointmentForm.noSlotsForDate")}</p>
                  ) : null}
                </div>
              </>
            )}
          </SectionCard>

          <SectionCard title={t("appointmentForm.reasonTitle")}>
            <TextAreaField
              error={fieldErrors.reason}
              label={t("appointmentForm.reason")}
              name="reason"
              onChange={(value) => setForm({ reason: value })}
              placeholder={t("appointmentForm.reasonPlaceholder")}
              value={form.reason}
            />
          </SectionCard>

          <div className="flex flex-col gap-3 sm:flex-row sm:justify-end">
            <SecondaryLink href="/appointments">{t("appointmentForm.cancel")}</SecondaryLink>
            <button
              className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-5 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
              disabled={isSubmitting || isAvailabilityLoading}
              type="submit"
            >
              {isSubmitting ? t("appointmentForm.saving") : t("appointmentForm.submit")}
            </button>
          </div>
        </form>
      ) : null}
    </div>
  );
}

function SelectableList<T>({
  emptyDescription,
  hasNext,
  hasPrevious,
  items,
  nextLabel,
  onNext,
  pageLabel,
  onPrevious,
  pageSizeSelector,
  previousLabel,
  renderItem,
}: {
  emptyDescription: string;
  hasNext: boolean;
  hasPrevious: boolean;
  items: T[];
  nextLabel: string;
  onNext: () => void;
  pageLabel: string;
  onPrevious: () => void;
  pageSizeSelector: ReactNode;
  previousLabel: string;
  renderItem: (item: T) => ReactNode;
}) {
  if (items.length === 0) {
    return (
      <div className="mt-6 grid gap-4">
        <div className="flex justify-end">{pageSizeSelector}</div>
        <p className="text-sm text-slate-500">{emptyDescription}</p>
      </div>
    );
  }

  return (
    <div className="mt-6 grid gap-4">
      <div className="grid gap-3">{items.map(renderItem)}</div>
      <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm">
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!hasPrevious}
          onClick={onPrevious}
          type="button"
        >
          {previousLabel}
        </button>
        <div className="flex flex-wrap items-center justify-center gap-4">
          <p className="text-sm text-slate-500">{pageLabel}</p>
          {pageSizeSelector}
        </div>
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!hasNext}
          onClick={onNext}
          type="button"
        >
          {nextLabel}
        </button>
      </div>
    </div>
  );
}

function SelectableCard({
  actionLabel,
  description,
  meta,
  onSelect,
  title,
}: {
  actionLabel: string;
  description: string;
  meta: string[];
  onSelect: () => void;
  title: string;
}) {
  return (
    <div className="flex flex-col gap-4 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4 md:flex-row md:items-center md:justify-between">
      <div>
        <p className="text-sm font-semibold text-slate-900">{title}</p>
        {description ? <p className="mt-1 text-sm text-slate-600">{description}</p> : null}
        {meta.length > 0 ? <p className="mt-2 text-xs text-slate-500">{meta.join(" · ")}</p> : null}
      </div>
      <button
        className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
        onClick={onSelect}
        type="button"
      >
        {actionLabel}
      </button>
    </div>
  );
}

function InfoBlock({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{label}</p>
      <p className="mt-2 text-sm text-slate-900">{value}</p>
    </div>
  );
}

function InputField({
  label,
  name,
  onChange,
  value,
}: {
  label: string;
  name: string;
  onChange: (value: string) => void;
  value: string;
}) {
  return (
    <label className="flex flex-col gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <input
        className="w-full rounded-2xl border border-slate-200 bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        name={name}
        onChange={(event) => onChange(event.target.value)}
        value={value}
      />
    </label>
  );
}

function TextAreaField({
  error,
  label,
  name,
  onChange,
  placeholder,
  value,
}: {
  error?: string;
  label: string;
  name: string;
  onChange: (value: string) => void;
  placeholder?: string;
  value: string;
}) {
  return (
    <label className="flex flex-col gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <textarea
        className={`min-h-32 w-full rounded-2xl border bg-white px-3 py-3 text-sm text-slate-950 outline-none transition ${
          error ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15" : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        }`}
        name={name}
        onChange={(event) => onChange(event.target.value)}
        placeholder={placeholder}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}

function formatDisplayDate(date: string, locale: string) {
  try {
    return new Intl.DateTimeFormat(locale, {
      weekday: "short",
      day: "numeric",
      month: "long",
    }).format(new Date(`${date}T00:00:00`));
  } catch {
    return date;
  }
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

function buildAppointmentDateTime(date: string, startTime: string | null) {
  if (!date || !startTime) {
    return "";
  }

  return startTime.includes("T") ? startTime : `${date}T${startTime}`;
}

function extractTimePart(value: string) {
  return value.includes("T") ? value.split("T")[1] : value;
}
