"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { cancelAppointment, getAppointment } from "@/src/lib/api/appointments";
import { listExams } from "@/src/lib/api/exams";
import { getMedic, getPatient, listPrescriptions } from "@/src/lib/api/prescriptions";
import { getApiFormMessage } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import type { Appointment } from "@/src/types/appointment";
import type { Exam } from "@/src/types/exam";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";
import type { Prescription } from "@/src/types/prescription";

import { getAppointmentStatusLabel } from "@/src/features/appointments/ui";
import { FeedbackBanner, PageStatusCard, PrimaryLink, SectionCard, formatDateTime } from "@/src/features/prescriptions/ui";

export function AppointmentDetailPage({ appointmentId }: { appointmentId: string }) {
  const router = useRouter();
  const searchParams = useSearchParams();
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [appointment, setAppointment] = useState<Appointment | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [patient, setPatient] = useState<Patient | null>(null);
  const [exams, setExams] = useState<Exam[]>([]);
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const { isSubmitting: isDeleting, startSubmission, finishSubmission } = useSubmission();
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [relatedErrorMessage, setRelatedErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      setIsLoading(true);
      setErrorMessage(null);
      setRelatedErrorMessage(null);

      try {
        const nextAppointment = await getAppointment(appointmentId);
        if (cancelled) return;
        setAppointment(nextAppointment);

        const [medicResult, patientResult, examsResult, prescriptionsResult] = await Promise.allSettled([
          nextAppointment.links.medic ? getMedic(nextAppointment.links.medic) : Promise.resolve(null),
          nextAppointment.links.patient ? getPatient(nextAppointment.links.patient) : Promise.resolve(null),
          listExams({ appointmentId, page: 1, pageSize: 5 }, nextAppointment.links.exams),
          listPrescriptions({ appointmentId, page: 1, pageSize: 5 }, nextAppointment.links.prescriptions),
        ]);

        if (cancelled) {
          return;
        }

        setMedic(medicResult.status === "fulfilled" ? medicResult.value : null);
        setPatient(patientResult.status === "fulfilled" ? patientResult.value : null);
        setExams(examsResult.status === "fulfilled" ? examsResult.value.items : []);
        setPrescriptions(prescriptionsResult.status === "fulfilled" ? prescriptionsResult.value.items : []);
        if ([medicResult, patientResult, examsResult, prescriptionsResult].some((result) => result.status === "rejected")) {
          setRelatedErrorMessage(t("appointmentDetail.relatedUnavailable"));
        }
      } catch {
        if (!cancelled) {
          setAppointment(null);
          setErrorMessage(t("appointmentDetail.unavailableDescription"));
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
  }, [appointmentId, t]);

  async function handleCancelAppointment() {
    if (!appointment || appointment.status !== "SCHEDULED") {
      return;
    }

    if (!startSubmission()) return;
    setErrorMessage(null);

    try {
      await cancelAppointment(appointment.links.self, appointment.etag);
      router.push("/appointments");
      router.refresh();
    } catch (error) {
      setErrorMessage(getApiFormMessage(error, t, "appointmentDetail.cancelError"));
    } finally {
      finishSubmission();
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("appointmentDetail.loading")}>{t("appointmentDetail.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !appointment) {
    return (
      <PageStatusCard title={t("appointmentDetail.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  if (!appointment) {
    return (
      <PageStatusCard title={t("appointmentDetail.unavailable")}>
        <span className="text-red-600">{t("appointmentDetail.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  const isMedic = currentUser?.role === "MEDIC";

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/appointments">
          {t("appointmentDetail.back")}
        </Link>
        <div className="flex flex-wrap gap-2">
          {isMedic && patient ? (
            <>
              <PrimaryLink href={`/exams/new?patientId=${patient.id}&appointmentId=${appointment.id}`}>{t("appointmentDetail.newExam")}</PrimaryLink>
              <PrimaryLink href={`/prescriptions/new?patientId=${patient.id}&appointmentId=${appointment.id}`}>{t("appointmentDetail.newPrescription")}</PrimaryLink>
            </>
          ) : null}
          {appointment.status === "SCHEDULED" ? (
            <button
              className="inline-flex items-center justify-center rounded-xl border border-red-200 bg-red-50 px-4 py-2.5 text-sm font-medium text-red-700 transition hover:bg-red-100 disabled:cursor-not-allowed disabled:opacity-50"
              disabled={isDeleting}
              onClick={handleCancelAppointment}
              type="button"
            >
              {isDeleting ? t("appointmentDetail.cancelling") : t("appointmentDetail.cancel")}
            </button>
          ) : null}
        </div>
      </div>

      <FeedbackBanner errorMessage={errorMessage ?? relatedErrorMessage} successMessage={searchParams.get("created") ? t("common.createdSuccess") : null} />

      <SectionCard title={formatDateTime(appointment.appointmentAt, locale)}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("appointmentDetail.reason")} value={appointment.reason} />
          <InfoBlock label={t("appointmentDetail.status")} value={getAppointmentStatusLabel(appointment.status, t)} />
          <InfoBlock label={t("appointmentDetail.duration")} value={appointment.durationMinutes ? t("appointmentDetail.minutes", { count: appointment.durationMinutes }) : "-"} />
        </div>
      </SectionCard>

      <SectionCard title={isMedic ? t("appointmentDetail.patientTitle") : t("appointmentDetail.medicTitle")}>
        <div className="grid gap-4 md:grid-cols-2">
          {isMedic ? (
            <>
              <InfoBlock label={t("appointmentDetail.name")} value={patient ? `${patient.firstName} ${patient.lastName}` : appointment.patientName ?? "-"} />
              <InfoBlock label={t("appointmentDetail.email")} value={patient?.email ?? "-"} />
              <InfoBlock label={t("appointmentDetail.mobile")} value={patient?.mobile ?? "-"} />
              <InfoBlock label={t("appointmentDetail.coverage")} value={patient?.coverageName ?? "-"} />
            </>
          ) : (
            <>
              <InfoBlock label={t("appointmentDetail.name")} value={medic ? `${medic.firstName} ${medic.lastName}` : appointment.medicName ?? "-"} />
              <InfoBlock label={t("appointmentDetail.email")} value={medic?.email ?? "-"} />
              <InfoBlock label={t("appointmentDetail.mobile")} value={medic?.mobile ?? "-"} />
              <InfoBlock label={t("appointmentDetail.specialty")} value={medic?.specialty ?? "-"} />
            </>
          )}
        </div>
      </SectionCard>

      <SectionCard title={t("appointmentDetail.examsTitle")}>
        {exams.length === 0 ? (
          <EmptyText>{t("appointmentDetail.emptyExams")}</EmptyText>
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
                    {t("appointmentDetail.viewDetails")}
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </SectionCard>

      <SectionCard title={t("appointmentDetail.prescriptionsTitle")}>
        {prescriptions.length === 0 ? (
          <EmptyText>{t("appointmentDetail.emptyPrescriptions")}</EmptyText>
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
                    {t("appointmentDetail.viewDetails")}
                  </Link>
                </div>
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
