"use client";

import { useSearchParams } from "next/navigation";
import { useEffect, useState } from "react";
import Link from "next/link";
import Image from "next/image";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { DownloadButton } from "@/src/components/files/download-button";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getAppointmentStatusLabel } from "@/src/features/appointments/ui";
import {
  fetchBlobFromFile,
  getAppointment,
  getMedic,
  getPatient,
  getPrescription,
  listPrescriptionFiles,
} from "@/src/lib/api/prescriptions";
import type { Appointment } from "@/src/types/appointment";
import type { StoredFile } from "@/src/types/file";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";
import type { Prescription } from "@/src/types/prescription";

import {
  FeedbackBanner,
  PageStatusCard,
  SectionCard,
  formatDateTime,
  formatFileSize,
} from "@/src/features/prescriptions/ui";

function fileNameFromHeaders(headers: Headers, fallback: string) {
  const disposition = headers.get("content-disposition") ?? "";
  const match = disposition.match(/filename="([^"]+)"/);
  return match?.[1] ?? fallback;
}

function isPreviewable(contentType: string) {
  return contentType === "application/pdf" || contentType.startsWith("image/");
}

export function PrescriptionDetailPage({ prescriptionId }: { prescriptionId: string }) {
  const currentUser = useCurrentUser();
  const searchParams = useSearchParams();
  const { locale, t } = useI18n();
  const [prescription, setPrescription] = useState<Prescription | null>(null);
  const [patient, setPatient] = useState<Patient | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [appointment, setAppointment] = useState<Appointment | null>(null);
  const [files, setFiles] = useState<StoredFile[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [relatedErrorMessage, setRelatedErrorMessage] = useState<string | null>(null);
  const [busyFileId, setBusyFileId] = useState<string | null>(null);
  const [selectedFileId, setSelectedFileId] = useState<string | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [previewContentType, setPreviewContentType] = useState<string | null>(null);
  const [previewName, setPreviewName] = useState<string | null>(null);
  const [previewError, setPreviewError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function loadPrescription() {
      setErrorMessage(null);
      setRelatedErrorMessage(null);
      try {
        const nextPrescription = await getPrescription(prescriptionId);
        if (cancelled) return;
        setPrescription(nextPrescription);

        const [patientResult, medicResult, appointmentResult, filesResult] = await Promise.allSettled([
          nextPrescription.links.patient ? getPatient(nextPrescription.links.patient) : Promise.resolve(null),
          nextPrescription.links.medic ? getMedic(nextPrescription.links.medic) : Promise.resolve(null),
          nextPrescription.links.appointment
            ? getAppointment(nextPrescription.links.appointment)
            : Promise.resolve(null),
          listPrescriptionFiles(nextPrescription.id, nextPrescription.links.files),
        ]);

        if (cancelled) {
          return;
        }

        setPatient(patientResult.status === "fulfilled" ? patientResult.value : null);
        setMedic(medicResult.status === "fulfilled" ? medicResult.value : null);
        setAppointment(appointmentResult.status === "fulfilled" ? appointmentResult.value : null);
        setFiles(filesResult.status === "fulfilled" ? filesResult.value : []);
        if ([patientResult, medicResult, appointmentResult, filesResult].some((result) => result.status === "rejected")) {
          setRelatedErrorMessage(t("prescriptionDetail.relatedUnavailable"));
        }
      } catch {
        if (!cancelled) {
          setPrescription(null);
          setErrorMessage(t("prescriptionDetail.unavailableDescription"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void loadPrescription();

    return () => {
      cancelled = true;
    };
  }, [prescriptionId, t]);

  useEffect(() => {
    return () => {
      if (previewUrl) {
        URL.revokeObjectURL(previewUrl);
      }
    };
  }, [previewUrl]);

  async function handlePreview(file: StoredFile) {
    setBusyFileId(file.id);

    try {
      setSelectedFileId(file.id);
      setPreviewError(null);

      if (!isPreviewable(file.contentType)) {
        if (previewUrl) {
          URL.revokeObjectURL(previewUrl);
        }
        setPreviewUrl(null);
        setPreviewContentType(file.contentType);
        setPreviewName(file.filename);
        setPreviewError(t("prescriptionDetail.previewUnavailable"));
        return;
      }

      const { blob, headers } = await fetchBlobFromFile(file.links.content);
      const fileUrl = URL.createObjectURL(blob);

      if (previewUrl) {
        URL.revokeObjectURL(previewUrl);
      }

      setPreviewUrl(fileUrl);
      setPreviewContentType(blob.type || file.contentType);
      setPreviewName(fileNameFromHeaders(headers, file.filename));
    } finally {
      setBusyFileId(null);
    }
  }

  function handleClosePreview() {
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }

    setSelectedFileId(null);
    setPreviewUrl(null);
    setPreviewContentType(null);
    setPreviewName(null);
    setPreviewError(null);
  }

  async function handleDownload(file: StoredFile) {
    setBusyFileId(file.id);

    try {
      const { blob, headers } = await fetchBlobFromFile(file.links.content);
      const fileUrl = URL.createObjectURL(blob);
      const anchor = document.createElement("a");
      anchor.href = fileUrl;
      anchor.download = fileNameFromHeaders(headers, file.filename);
      document.body.appendChild(anchor);
      anchor.click();
      anchor.remove();
      window.setTimeout(() => URL.revokeObjectURL(fileUrl), 60_000);
    } finally {
      setBusyFileId(null);
    }
  }

  if (isLoading) {
    return (
      <PageStatusCard title={t("prescriptionDetail.loading")}>
        {t("prescriptionDetail.loadingDescription")}
      </PageStatusCard>
    );
  }

  if (errorMessage || !prescription) {
    return (
      <PageStatusCard title={t("prescriptionDetail.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("prescriptionDetail.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  return (
    <div className="grid gap-6">
      <FeedbackBanner errorMessage={relatedErrorMessage} successMessage={searchParams.get("created") ? t("common.createdSuccess") : null} />
      <div className="flex items-center justify-between gap-3">
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/prescriptions">
          {t("prescriptionDetail.back")}
        </Link>
        {currentUser?.role === "PATIENT" ? (
          <Link
            className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
            href={`/prescription-requests/new?oldPrescriptionId=${prescription.id}`}
          >
            {t("prescriptionDetail.requestRenewal")}
          </Link>
        ) : null}
      </div>

      <SectionCard title={prescription.description}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("prescriptionDetail.frequency")} value={prescription.frequency} />
          <InfoBlock
            label={currentUser?.role === "PATIENT" ? t("prescriptionDetail.medic") : t("prescriptionDetail.patient")}
            value={
              currentUser?.role === "PATIENT"
                ? medic
                  ? `${medic.firstName} ${medic.lastName}`
                  : "-"
                : patient
                  ? `${patient.firstName} ${patient.lastName}`
                  : "-"
            }
          />
        </div>
        <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">
            {t("prescriptionDetail.description")}
          </p>
          <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">
            {prescription.description}
          </p>
        </div>
      </SectionCard>

      {appointment ? (
        <SectionCard title={t("prescriptionDetail.associatedAppointment")}>
          <div className="grid gap-4 md:grid-cols-2">
            <InfoBlock label={t("prescriptionDetail.appointmentDate")} value={formatDateTime(appointment.appointmentAt, locale)} />
            <InfoBlock label={t("prescriptionDetail.appointmentStatus")} value={getAppointmentStatusLabel(appointment.status, t)} />
          </div>
          <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">
              {t("prescriptionDetail.appointmentReason")}
            </p>
            <p className="mt-3 text-sm leading-7 text-slate-700">{appointment.reason}</p>
          </div>
        </SectionCard>
      ) : null}

      <SectionCard title={t("prescriptionDetail.files")}>
        {files.length === 0 ? (
          <p className="text-sm text-slate-500">{t("prescriptionDetail.emptyFiles")}</p>
        ) : (
          <div className="grid gap-3">
            {files.map((file) => {
              const isSelected = selectedFileId === file.id;

              return (
                <div
                  className={`rounded-2xl border px-4 py-4 transition ${
                    isSelected
                      ? "border-[#0d47a1] bg-[#eef5ff]"
                      : "border-slate-200 bg-slate-50"
                  }`}
                  key={file.id}
                >
                  <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
                    <div>
                      <p className="text-sm font-semibold text-slate-900">{file.filename}</p>
                      <p className="mt-1 text-sm text-slate-500">
                        {file.contentType} · {formatFileSize(file.sizeBytes, locale)}
                      </p>
                    </div>
                    <div className="flex gap-2">
                      <button
                        className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-50"
                        disabled={busyFileId === file.id}
                        onClick={() =>
                          isSelected ? handleClosePreview() : void handlePreview(file)
                        }
                        type="button"
                      >
                        {isSelected
                          ? t("prescriptionDetail.hidePreview")
                          : t("prescriptionDetail.showPreview")}
                      </button>
                      <DownloadButton
                        className="rounded-xl bg-[#0d47a1] px-3 py-2 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-50"
                        disabled={busyFileId === file.id}
                        onDownload={() => handleDownload(file)}
                      >
                        {t("prescriptionDetail.downloadFile")}
                      </DownloadButton>
                    </div>
                  </div>

                  {isSelected ? (
                    <div className="mt-4 rounded-2xl border border-slate-200 bg-white p-4">
                      <div className="flex flex-col gap-3 border-b border-slate-200 pb-4 sm:flex-row sm:items-center sm:justify-between">
                        <div>
                          <p className="text-sm font-semibold text-slate-900">
                            {previewName ?? t("prescriptionDetail.previewTitle")}
                          </p>
                          <p className="mt-1 text-sm text-slate-500">
                            {previewContentType ?? t("prescriptionDetail.previewEmpty")}
                          </p>
                        </div>
                      </div>

                      <div className="mt-4 overflow-hidden rounded-2xl border border-slate-200 bg-white">
                        {busyFileId === selectedFileId ? (
                          <div className="flex min-h-[420px] items-center justify-center px-6 text-sm text-slate-500">
                            {t("prescriptionDetail.previewLoading")}
                          </div>
                        ) : previewError ? (
                          <div className="flex min-h-[420px] flex-col items-center justify-center px-6 text-center">
                            <p className="text-sm font-medium text-slate-700">{previewError}</p>
                            <p className="mt-2 text-sm text-slate-500">
                              {t("prescriptionDetail.previewFallback")}
                            </p>
                          </div>
                        ) : previewUrl && previewContentType?.startsWith("image/") ? (
                          <div className="flex min-h-[420px] items-center justify-center bg-slate-50 p-4">
                            <Image
                              alt={previewName ?? t("prescriptionDetail.previewTitle")}
                              className="max-h-[720px] w-auto max-w-full rounded-xl object-contain shadow-sm"
                              height={1200}
                              src={previewUrl}
                              unoptimized
                              width={900}
                            />
                          </div>
                        ) : previewUrl && previewContentType === "application/pdf" ? (
                          <iframe
                            className="h-[720px] w-full"
                            src={previewUrl}
                            title={previewName ?? t("prescriptionDetail.previewTitle")}
                          />
                        ) : (
                          <div className="flex min-h-[420px] items-center justify-center px-6 text-sm text-slate-500">
                            {t("prescriptionDetail.previewEmpty")}
                          </div>
                        )}
                      </div>
                    </div>
                  ) : null}
                </div>
              );
            })}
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
