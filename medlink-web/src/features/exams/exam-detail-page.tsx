"use client";

import Image from "next/image";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { DownloadButton } from "@/src/components/files/download-button";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getAppointmentStatusLabel } from "@/src/features/appointments/ui";
import { canCommentOnExam } from "@/src/features/exams/exam-observations";
import { getExam, listExamFiles } from "@/src/lib/api/exams";
import { fetchBlobFromFile, getAppointment, getMedic, getPatient } from "@/src/lib/api/prescriptions";
import type { Appointment } from "@/src/types/appointment";
import type { Exam } from "@/src/types/exam";
import type { StoredFile } from "@/src/types/file";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

import { FeedbackBanner, PageStatusCard, PrimaryLink, SectionCard, formatDateTime, formatFileSize } from "@/src/features/prescriptions/ui";

function isPreviewable(contentType: string) {
  return contentType === "application/pdf" || contentType.startsWith("image/");
}

function fileNameFromHeaders(headers: Headers, fallback: string) {
  const disposition = headers.get("content-disposition") ?? "";
  const match = disposition.match(/filename="([^"]+)"/);
  return match?.[1] ?? fallback;
}

function getStatusCopy(status: string | null, role: string | undefined, t: (key: string) => string) {
  if (!status) {
    return t("examsPage.statusUnknown");
  }
  const normalized = status.toUpperCase();
  if (role === "PATIENT") {
    if (normalized === "PENDING_PATIENT") return t("examsPage.statusPatientPendingPatient");
    if (normalized === "PENDING_DOCTOR") return t("examsPage.statusPatientPendingDoctor");
  } else {
    if (normalized === "PENDING_PATIENT") return t("examsPage.statusMedicPendingPatient");
    if (normalized === "PENDING_DOCTOR") return t("examsPage.statusMedicPendingDoctor");
  }
  if (normalized === "COMPLETED") return t("examsPage.statusCompleted");
  return status;
}

export function ExamDetailPage({ examId }: { examId: string }) {
  const currentUser = useCurrentUser();
  const searchParams = useSearchParams();
  const { locale, t } = useI18n();
  const [exam, setExam] = useState<Exam | null>(null);
  const [patient, setPatient] = useState<Patient | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [appointment, setAppointment] = useState<Appointment | null>(null);
  const [orderFiles, setOrderFiles] = useState<StoredFile[]>([]);
  const [resultFiles, setResultFiles] = useState<StoredFile[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [relatedErrorMessage, setRelatedErrorMessage] = useState<string | null>(null);
  const [resultFilesLoaded, setResultFilesLoaded] = useState(false);
  const [busyFileId, setBusyFileId] = useState<string | null>(null);
  const [selectedFileId, setSelectedFileId] = useState<string | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [previewContentType, setPreviewContentType] = useState<string | null>(null);
  const [previewName, setPreviewName] = useState<string | null>(null);
  const [previewError, setPreviewError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function loadExam() {
      setErrorMessage(null);
      setRelatedErrorMessage(null);
      setResultFilesLoaded(false);
      try {
        const nextExam = await getExam(examId);
        if (cancelled) return;
        setExam(nextExam);

        const [patientResult, medicResult, appointmentResult, orderFilesResult, resultFilesResult] = await Promise.allSettled([
          nextExam.links.patient ? getPatient(nextExam.links.patient) : Promise.resolve(null),
          nextExam.links.medic ? getMedic(nextExam.links.medic) : Promise.resolve(null),
          nextExam.links.appointment ? getAppointment(nextExam.links.appointment) : Promise.resolve(null),
          listExamFiles(nextExam.id, "order", nextExam.links.orderFiles),
          listExamFiles(nextExam.id, "result", nextExam.links.resultFiles),
        ]);

        if (cancelled) return;

        setPatient(patientResult.status === "fulfilled" ? patientResult.value : null);
        setMedic(medicResult.status === "fulfilled" ? medicResult.value : null);
        setAppointment(appointmentResult.status === "fulfilled" ? appointmentResult.value : null);
        setOrderFiles(orderFilesResult.status === "fulfilled" ? orderFilesResult.value : []);
        setResultFiles(resultFilesResult.status === "fulfilled" ? resultFilesResult.value : []);
        setResultFilesLoaded(resultFilesResult.status === "fulfilled");
        if ([patientResult, medicResult, appointmentResult, orderFilesResult, resultFilesResult]
          .some((result) => result.status === "rejected")) {
          setRelatedErrorMessage(t("examDetail.relatedUnavailable"));
        }
      } catch {
        if (!cancelled) {
          setExam(null);
          setErrorMessage(t("examDetail.unavailableDescription"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void loadExam();

    return () => {
      cancelled = true;
    };
  }, [examId, t]);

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
        if (previewUrl) URL.revokeObjectURL(previewUrl);
        setPreviewUrl(null);
        setPreviewContentType(file.contentType);
        setPreviewName(file.filename);
        setPreviewError(t("examDetail.previewUnavailable"));
        return;
      }

      const { blob, headers } = await fetchBlobFromFile(file.links.content);
      const fileUrl = URL.createObjectURL(blob);
      if (previewUrl) URL.revokeObjectURL(previewUrl);
      setPreviewUrl(fileUrl);
      setPreviewContentType(blob.type || file.contentType);
      setPreviewName(fileNameFromHeaders(headers, file.filename));
    } finally {
      setBusyFileId(null);
    }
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

  function handleClosePreview() {
    if (previewUrl) URL.revokeObjectURL(previewUrl);
    setSelectedFileId(null);
    setPreviewUrl(null);
    setPreviewContentType(null);
    setPreviewName(null);
    setPreviewError(null);
  }

  if (isLoading) {
    return <PageStatusCard title={t("examDetail.loading")}>{t("examDetail.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !exam) {
    return (
      <PageStatusCard title={t("examDetail.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("examDetail.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  const canUploadResults = currentUser?.role === "PATIENT" && resultFilesLoaded && resultFiles.length === 0;
  const isMedic = currentUser?.role === "MEDIC";
  const canComment = isMedic && canCommentOnExam(exam.status);

  return (
    <div className="grid gap-6">
      <FeedbackBanner errorMessage={relatedErrorMessage} successMessage={searchParams.get("created") ? t("common.createdSuccess") : null} />
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/exams">
          {t("examDetail.back")}
        </Link>
        <div className="flex gap-2">
          {canUploadResults ? (
            <Link
              className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
              href={`/exams/upload?id=${exam.id}`}
            >
              {t("examDetail.uploadResults")}
            </Link>
          ) : null}
          {canComment ? (
            <PrimaryLink href={`/exams/comment?id=${exam.id}`}>
              {exam.resultResponse ? t("examDetail.updateComment") : t("examDetail.addComment")}
            </PrimaryLink>
          ) : null}
        </div>
      </div>

      <SectionCard title={exam.type}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("examDetail.status")} value={getStatusCopy(exam.status, currentUser?.role, t)} />
          <InfoBlock
            label={currentUser?.role === "PATIENT" ? t("examDetail.medic") : t("examDetail.patient")}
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
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("examDetail.description")}</p>
          <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">{exam.description}</p>
        </div>
      </SectionCard>

      {appointment ? (
        <SectionCard title={t("examDetail.associatedAppointment")}>
          <div className="grid gap-4 md:grid-cols-2">
            <InfoBlock label={t("examDetail.appointmentDate")} value={formatDateTime(appointment.appointmentAt, locale)} />
            <InfoBlock label={t("examDetail.appointmentStatus")} value={getAppointmentStatusLabel(appointment.status, t)} />
          </div>
          <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("examDetail.appointmentReason")}</p>
            <p className="mt-3 text-sm leading-7 text-slate-700">{appointment.reason}</p>
          </div>
        </SectionCard>
      ) : null}

      <SectionCard title={t("examDetail.orderFiles")}>
        <FileSection
          busyFileId={busyFileId}
          files={orderFiles}
          onClosePreview={handleClosePreview}
          onDownload={handleDownload}
          onPreview={handlePreview}
          previewContentType={previewContentType}
          previewError={previewError}
          previewName={previewName}
          previewUrl={previewUrl}
          selectedFileId={selectedFileId}
          t={t}
          emptyLabel={t("examDetail.emptyOrderFiles")}
        />
      </SectionCard>

      <SectionCard title={t("examDetail.resultFiles")}>
        <FileSection
          busyFileId={busyFileId}
          files={resultFiles}
          onClosePreview={handleClosePreview}
          onDownload={handleDownload}
          onPreview={handlePreview}
          previewContentType={previewContentType}
          previewError={previewError}
          previewName={previewName}
          previewUrl={previewUrl}
          selectedFileId={selectedFileId}
          t={t}
          emptyLabel={t("examDetail.emptyResultFiles")}
        />
      </SectionCard>

      {(exam.resultResponse || isMedic) ? (
        <SectionCard title={t("examDetail.commentTitle")}>
          <p className="whitespace-pre-wrap text-sm leading-7 text-slate-700">
            {exam.resultResponse?.trim()
              ? exam.resultResponse
              : t(canComment ? "examDetail.commentEmpty" : "examComment.awaitingResults")}
          </p>
        </SectionCard>
      ) : null}
    </div>
  );
}

function FileSection({
  busyFileId,
  emptyLabel,
  files,
  onClosePreview,
  onDownload,
  onPreview,
  previewContentType,
  previewError,
  previewName,
  previewUrl,
  selectedFileId,
  t,
}: {
  busyFileId: string | null;
  emptyLabel: string;
  files: StoredFile[];
  onClosePreview: () => void;
  onDownload: (file: StoredFile) => Promise<void>;
  onPreview: (file: StoredFile) => Promise<void>;
  previewContentType: string | null;
  previewError: string | null;
  previewName: string | null;
  previewUrl: string | null;
  selectedFileId: string | null;
  t: (key: string) => string;
}) {
  const { locale } = useI18n();

  if (files.length === 0) {
    return <p className="text-sm text-slate-500">{emptyLabel}</p>;
  }

  return (
    <div className="grid gap-3">
      {files.map((file) => {
        const isSelected = selectedFileId === file.id;

        return (
          <div
            className={`rounded-2xl border px-4 py-4 transition ${
              isSelected ? "border-[#0d47a1] bg-[#eef5ff]" : "border-slate-200 bg-slate-50"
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
                  onClick={() => (isSelected ? onClosePreview() : void onPreview(file))}
                  type="button"
                >
                  {isSelected ? t("examDetail.hidePreview") : t("examDetail.showPreview")}
                </button>
                <DownloadButton
                  className="rounded-xl bg-[#0d47a1] px-3 py-2 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-50"
                  disabled={busyFileId === file.id}
                  onDownload={() => onDownload(file)}
                >
                  {t("examDetail.downloadFile")}
                </DownloadButton>
              </div>
            </div>

            {isSelected ? (
              <div className="mt-4 rounded-2xl border border-slate-200 bg-white p-4">
                <div className="border-b border-slate-200 pb-4">
                  <p className="text-sm font-semibold text-slate-900">{previewName ?? t("examDetail.previewTitle")}</p>
                  <p className="mt-1 text-sm text-slate-500">{previewContentType ?? t("examDetail.previewEmpty")}</p>
                </div>
                <div className="mt-4 overflow-hidden rounded-2xl border border-slate-200 bg-white">
                  {busyFileId === selectedFileId ? (
                    <div className="flex min-h-[420px] items-center justify-center px-6 text-sm text-slate-500">
                      {t("examDetail.previewLoading")}
                    </div>
                  ) : previewError ? (
                    <div className="flex min-h-[420px] flex-col items-center justify-center px-6 text-center">
                      <p className="text-sm font-medium text-slate-700">{previewError}</p>
                      <p className="mt-2 text-sm text-slate-500">{t("examDetail.previewFallback")}</p>
                    </div>
                  ) : previewUrl && previewContentType?.startsWith("image/") ? (
                    <div className="flex min-h-[420px] items-center justify-center bg-slate-50 p-4">
                      <Image
                        alt={previewName ?? t("examDetail.previewTitle")}
                        className="max-h-[720px] w-auto max-w-full rounded-xl object-contain shadow-sm"
                        height={1200}
                        src={previewUrl}
                        unoptimized
                        width={900}
                      />
                    </div>
                  ) : previewUrl && previewContentType === "application/pdf" ? (
                    <iframe className="h-[720px] w-full" src={previewUrl} title={previewName ?? t("examDetail.previewTitle")} />
                  ) : (
                    <div className="flex min-h-[420px] items-center justify-center px-6 text-sm text-slate-500">
                      {t("examDetail.previewEmpty")}
                    </div>
                  )}
                </div>
              </div>
            ) : null}
          </div>
        );
      })}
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
