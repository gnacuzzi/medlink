"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getAppointmentStatusLabel } from "@/src/features/appointments/ui";
import { listAppointments } from "@/src/lib/api/appointments";
import { listExams } from "@/src/lib/api/exams";
import { getPatientOverview, listPrescriptions } from "@/src/lib/api/prescriptions";
import type { Appointment } from "@/src/types/appointment";
import type { Exam } from "@/src/types/exam";
import type { Patient, PatientSummary } from "@/src/types/patient";
import type { Prescription } from "@/src/types/prescription";

import { PageStatusCard, PrimaryLink, SectionCard, formatDateTime } from "@/src/features/prescriptions/ui";

export function PatientDetailPage({ patientId }: { patientId: string }) {
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [patient, setPatient] = useState<Patient | PatientSummary | null>(null);
  const [exams, setExams] = useState<Exam[]>([]);
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([]);
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (currentUser?.role !== "MEDIC") {
      setIsLoading(false);
      setErrorMessage(t("patientDetail.forbidden"));
      return;
    }

    let cancelled = false;

    async function load() {
      try {
        const nextPatient = await getPatientOverview(patientId);
        if (!isPatientDetail(nextPatient)) {
          if (!cancelled) {
            setPatient(nextPatient);
            setExams([]);
            setPrescriptions([]);
            setAppointments([]);
            setErrorMessage(null);
          }
          return;
        }

        const [examsResult, prescriptionsResult, appointmentsResult] = await Promise.all([
          listExams({ patientId, page: 1, pageSize: 5 }, nextPatient.links.exams),
          listPrescriptions({ patientId, page: 1, pageSize: 5 }, nextPatient.links.prescriptions),
          listAppointments({ patientId, page: 1, pageSize: 5 }, nextPatient.links.appointments),
        ]);

        if (cancelled) {
          return;
        }

        setPatient(nextPatient);
        setExams(examsResult.items);
        setPrescriptions(prescriptionsResult.items);
        setAppointments(appointmentsResult.items);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("patientDetail.unavailableDescription"));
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
  }, [currentUser, patientId, t]);

  if (isLoading) {
    return <PageStatusCard title={t("patientDetail.loading")}>{t("patientDetail.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !patient) {
    return (
      <PageStatusCard title={t("patientDetail.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("patientDetail.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  const hasSensitiveData = isPatientDetail(patient);

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/patients">
          {t("patientDetail.back")}
        </Link>
        <div className="flex flex-wrap gap-2">
          {hasSensitiveData ? (
            <>
              <PrimaryLink href={`/exams/new?patientId=${patient.id}`}>{t("patientDetail.newExam")}</PrimaryLink>
              <PrimaryLink href={`/prescriptions/new?patientId=${patient.id}`}>{t("patientDetail.newPrescription")}</PrimaryLink>
            </>
          ) : null}
          <Link
            className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
            href={`/appointments/new?patientId=${patient.id}`}
          >
            {t("patientDetail.newAppointment")}
          </Link>
        </div>
      </div>

      <SectionCard title={`${patient.firstName} ${patient.lastName}`}>
        {hasSensitiveData ? (
          <div className="grid gap-4 md:grid-cols-2">
            <InfoBlock label={t("patientDetail.ageLabel")} value={patient.age ? String(patient.age) : "-"} />
            <InfoBlock label={t("patientDetail.idNumber")} value={patient.idNumber} />
            <InfoBlock label={t("patientDetail.mobile")} value={patient.mobile} />
            <InfoBlock label={t("patientDetail.email")} value={patient.email} />
            <InfoBlock label={t("patientDetail.coverage")} value={patient.coverageName} />
            <InfoBlock label={t("patientDetail.plan")} value={patient.coveragePlan} />
            <InfoBlock label={t("patientDetail.affiliateNumber")} value={patient.affiliateNumber} />
          </div>
        ) : (
          <p className="text-sm leading-7 text-slate-600">{t("patientDetail.limitedDescription")}</p>
        )}
      </SectionCard>

      {hasSensitiveData ? (
        <>
          <SectionCard title={t("patientDetail.examsTitle")}>
            {exams.length === 0 ? (
              <EmptyText>{t("patientDetail.emptyExams")}</EmptyText>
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
                        {t("patientDetail.viewDetails")}
                      </Link>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </SectionCard>

          <SectionCard title={t("patientDetail.prescriptionsTitle")}>
            {prescriptions.length === 0 ? (
              <EmptyText>{t("patientDetail.emptyPrescriptions")}</EmptyText>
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
                        {t("patientDetail.viewDetails")}
                      </Link>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </SectionCard>

          <SectionCard title={t("patientDetail.appointmentsTitle")}>
            {appointments.length === 0 ? (
              <EmptyText>{t("patientDetail.emptyAppointments")}</EmptyText>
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
        </>
      ) : null}
    </div>
  );
}

function isPatientDetail(patient: Patient | PatientSummary): patient is Patient {
  return "email" in patient;
}

function InfoBlock({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{label}</p>
      <p className="mt-2 text-sm text-slate-900">{value}</p>
    </div>
  );
}

function EmptyText({ children }: { children: React.ReactNode }) {
  return <p className="text-sm text-slate-500">{children}</p>;
}
