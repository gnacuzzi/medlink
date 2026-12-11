"use client";

import Link from "next/link";
import { useEffect, useState, type ReactNode } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getAppointmentStatusLabel } from "@/src/features/appointments/ui";
import { formatConsultationPrice } from "@/src/lib/consultation-details";
import { listAppointments } from "@/src/lib/api/appointments";
import { listExams } from "@/src/lib/api/exams";
import { ApiError } from "@/src/lib/api/http";
import { getMedic, listPrescriptions } from "@/src/lib/api/prescriptions";
import { getCurrentPatient } from "@/src/lib/api/resources";
import type { Appointment } from "@/src/types/appointment";
import type { Exam } from "@/src/types/exam";
import type { Medic } from "@/src/types/medic";
import type { Prescription } from "@/src/types/prescription";

import { PageStatusCard, SectionCard, formatDateTime } from "@/src/features/prescriptions/ui";

export function MedicDetailPage({ medicId }: { medicId: string }) {
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [medic, setMedic] = useState<Medic | null>(null);
  const [exams, setExams] = useState<Exam[]>([]);
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([]);
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [relatedErrors, setRelatedErrors] = useState({ exams: false, prescriptions: false, appointments: false });
  const [showPastAppointments, setShowPastAppointments] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (currentUser?.role !== "PATIENT" && currentUser?.role !== "MEDIC") {
      setIsLoading(false);
      setErrorMessage(t("medicDetail.forbidden"));
      return;
    }

    if (!medicId) {
      setIsLoading(false);
      setErrorMessage(t("medicDetail.notFound"));
      return;
    }

    const role = currentUser.role;
    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function load() {
      setIsLoading(true);
      setRelatedErrors({ exams: false, prescriptions: false, appointments: false });

      try {
        const nextMedic = await getMedic(medicId);

        if (cancelled) {
          return;
        }

        setMedic(nextMedic);
        setErrorMessage(null);

        let patientId: string | undefined;
        if (role === "PATIENT") {
          if (!resourceHref) {
            setRelatedErrors({ exams: true, prescriptions: true, appointments: true });
            return;
          }
          try {
            const patient = await getCurrentPatient(resourceHref);
            patientId = patient.id;
          } catch {
            if (!cancelled) {
              setRelatedErrors({ exams: true, prescriptions: true, appointments: true });
            }
            return;
          }
        }

        const appointmentStatus = showPastAppointments ? "COMPLETED" : "SCHEDULED";
        const [examsResult, prescriptionsResult, appointmentsResult] = await Promise.allSettled([
          listExams({ medicId, patientId, page: 1, pageSize: 5 }, nextMedic.links.exams),
          listPrescriptions({ medicId, patientId, page: 1, pageSize: 5 }, nextMedic.links.prescriptions),
          listAppointments({ medicId, patientId, status: appointmentStatus, page: 1, pageSize: 5 }, nextMedic.links.appointments),
        ]);

        if (cancelled) {
          return;
        }

        setExams(examsResult.status === "fulfilled" ? examsResult.value.items : []);
        setPrescriptions(prescriptionsResult.status === "fulfilled" ? prescriptionsResult.value.items : []);
        setAppointments(appointmentsResult.status === "fulfilled" ? appointmentsResult.value.items : []);
        setRelatedErrors({
          exams: examsResult.status === "rejected",
          prescriptions: prescriptionsResult.status === "rejected",
          appointments: appointmentsResult.status === "rejected",
        });
      } catch (error) {
        if (!cancelled) {
          setMedic(null);
          setErrorMessage(getMedicDetailError(error, t));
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
  }, [currentUser, medicId, showPastAppointments, t]);

  if (isLoading) {
    return <PageStatusCard title={t("medicDetail.loading")}>{t("medicDetail.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !medic) {
    return (
      <PageStatusCard title={t("medicDetail.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("medicDetail.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  const officeName = medic.name?.trim();
  // The registration API defaults the office name to the doctor's first name.
  const showOfficeName = officeName && officeName !== medic.firstName.trim();

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/medics">
          {t("medicDetail.back")}
        </Link>
        {currentUser?.role === "PATIENT" ? (
          <Link
            className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
            href={`/appointments/new?medicId=${medic.id}`}
          >
            {t("medicDetail.newAppointment")}
          </Link>
        ) : null}
      </div>

      <SectionCard title={`${medic.firstName} ${medic.lastName}`}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("medicDetail.specialty")} value={medic.specialty} />
          <InfoBlock label={t("medicDetail.licenseNumber")} value={medic.licenseNumber} />
          <InfoBlock label={t("medicDetail.email")} value={medic.email} />
          <InfoBlock label={t("medicDetail.mobile")} value={medic.mobile} />
        </div>
      </SectionCard>

      <SectionCard title={t("medicDetail.officeTitle")}>
        <div className="grid gap-4 md:grid-cols-2">
          {showOfficeName ? <InfoBlock label={t("medicDetail.officeName")} value={officeName} /> : null}
          <InfoBlock label={t("medicDetail.address")} value={medic.address || "-"} />
          <InfoBlock label={t("medicDetail.city")} value={medic.city || "-"} />
          <InfoBlock label={t("medicDetail.postalCode")} value={medic.postalCode || "-"} />
          <InfoBlock label={t("medicDetail.country")} value={medic.country || "-"} />
          <InfoBlock label={t("consultation.price")} value={formatConsultationPrice(medic.appointmentPrice, locale) ?? t("consultation.priceMissing")} />
          <InfoBlock label={t("consultation.coverages")} value={medic.acceptedCoverageNames?.join(", ") || t("consultation.coveragesMissing")} />
          <InfoBlock
            label={t("medicDetail.appointmentDuration")}
            value={
              medic.appointmentDurationMinutes
                ? t("medicDetail.minutes", { count: medic.appointmentDurationMinutes })
                : "-"
            }
          />
        </div>
      </SectionCard>

      <SectionCard title={t("medicDetail.examsTitle")}>
        {relatedErrors.exams ? (
          <RelatedError>{t("medicDetail.examsUnavailable")}</RelatedError>
        ) : exams.length === 0 ? (
          <EmptyText>
            {t(currentUser?.role === "PATIENT" ? "medicDetail.emptyExamsForPatient" : "medicDetail.emptyExams")}
          </EmptyText>
        ) : (
          <div className="grid gap-3">
            {exams.map((exam) => (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={exam.id}>
                <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{exam.type}</p>
                    <p className="mt-1 text-sm text-slate-600">{exam.description}</p>
                  </div>
                  <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href={`/exams/detail?id=${exam.id}`}>
                    {t("medicDetail.viewDetails")}
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </SectionCard>

      <SectionCard title={t("medicDetail.prescriptionsTitle")}>
        {relatedErrors.prescriptions ? (
          <RelatedError>{t("medicDetail.prescriptionsUnavailable")}</RelatedError>
        ) : prescriptions.length === 0 ? (
          <EmptyText>{t("medicDetail.emptyPrescriptions")}</EmptyText>
        ) : (
          <div className="grid gap-3">
            {prescriptions.map((prescription) => (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={prescription.id}>
                <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{prescription.frequency}</p>
                    <p className="mt-1 text-sm text-slate-600">{prescription.description}</p>
                  </div>
                  <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href={`/prescriptions/detail?id=${prescription.id}`}>
                    {t("medicDetail.viewDetails")}
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </SectionCard>

      <SectionCard title={t("medicDetail.appointmentsTitle")}>
        <div className="mb-4 flex items-center gap-2">
          <button
            className={`rounded-full px-4 py-2 text-sm font-medium transition ${
              !showPastAppointments ? "bg-[#0d47a1] text-white" : "bg-slate-100 text-slate-600 hover:bg-slate-200"
            }`}
            onClick={() => setShowPastAppointments(false)}
            type="button"
          >
            {t("medicDetail.pendingAppointments")}
          </button>
          <button
            className={`rounded-full px-4 py-2 text-sm font-medium transition ${
              showPastAppointments ? "bg-[#0d47a1] text-white" : "bg-slate-100 text-slate-600 hover:bg-slate-200"
            }`}
            onClick={() => setShowPastAppointments(true)}
            type="button"
          >
            {t("medicDetail.pastAppointments")}
          </button>
        </div>

        {relatedErrors.appointments ? (
          <RelatedError>{t("medicDetail.appointmentsUnavailable")}</RelatedError>
        ) : appointments.length === 0 ? (
          <EmptyText>{t("medicDetail.emptyAppointments")}</EmptyText>
        ) : (
          <div className="grid gap-3">
            {appointments.map((appointment) => (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={appointment.id}>
                <p className="text-sm font-semibold text-slate-900">{formatDateTime(appointment.appointmentAt, locale)}</p>
                <p className="mt-1 text-sm text-slate-600">{appointment.reason}</p>
                <p className="mt-2 text-xs text-slate-500">{getAppointmentStatusLabel(appointment.status, t)}</p>
              </div>
            ))}
          </div>
        )}
      </SectionCard>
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

function EmptyText({ children }: { children: ReactNode }) {
  return <p className="text-sm text-slate-500">{children}</p>;
}

function RelatedError({ children }: { children: ReactNode }) {
  return <p className="text-sm text-amber-700">{children}</p>;
}

function getMedicDetailError(
  error: unknown,
  t: (key: string, values?: Record<string, string | number>) => string,
) {
  if (error instanceof ApiError) {
    if (error.status === 401) {
      return t("medicDetail.unauthorized");
    }
    if (error.status === 403) {
      return t("medicDetail.forbidden");
    }
    if (error.status === 404) {
      return t("medicDetail.notFound");
    }
  }

  return t("medicDetail.networkError");
}
