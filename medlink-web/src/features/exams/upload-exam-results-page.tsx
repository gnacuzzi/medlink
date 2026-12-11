"use client";

import { useEffect, useMemo, useState, type ChangeEvent, type FormEvent } from "react";
import { useRouter } from "next/navigation";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getExam, updateExam } from "@/src/lib/api/exams";
import { uploadPrescriptionFile, getMedic, getPatient } from "@/src/lib/api/prescriptions";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import type { Exam } from "@/src/types/exam";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

import { FeedbackBanner, PageStatusCard, SectionCard, SecondaryLink, formatFileSize } from "@/src/features/prescriptions/ui";

const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;

export function UploadExamResultsPage({ examId }: { examId: string }) {
  const router = useRouter();
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [exam, setExam] = useState<Exam | null>(null);
  const [patient, setPatient] = useState<Patient | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [selectedFiles, setSelectedFiles] = useState<File[]>([]);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();

  const oversizedFiles = useMemo(() => selectedFiles.filter((file) => file.size > MAX_FILE_SIZE_BYTES), [selectedFiles]);

  useEffect(() => {
    if (currentUser?.role !== "PATIENT") {
      setIsLoading(false);
      setErrorMessage(t("examUpload.forbidden"));
      return;
    }

    let cancelled = false;

    async function load() {
      try {
        const nextExam = await getExam(examId);
        const [nextPatient, nextMedic] = await Promise.all([
          nextExam.links.patient ? getPatient(nextExam.links.patient) : Promise.resolve(null),
          nextExam.links.medic ? getMedic(nextExam.links.medic) : Promise.resolve(null),
        ]);
        if (cancelled) return;
        setExam(nextExam);
        setPatient(nextPatient);
        setMedic(nextMedic);
        setErrorMessage(null);
      } catch {
        if (!cancelled) setErrorMessage(t("examUpload.unavailableDescription"));
      } finally {
        if (!cancelled) setIsLoading(false);
      }
    }

    void load();

    return () => {
      cancelled = true;
    };
  }, [currentUser, examId, t]);

  function handleFilesChange(event: ChangeEvent<HTMLInputElement>) {
    setSelectedFiles(Array.from(event.target.files ?? []));
    setFieldErrors({});
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setFieldErrors({});

    if (!exam) return;

    if (oversizedFiles.length > 0) {
      setFieldErrors({ resultFiles: t("examUpload.fileSizeError") });
      return;
    }

    if (!startSubmission()) return;

    try {
      const uploadedFiles = await Promise.all(selectedFiles.map((file) => uploadPrescriptionFile(file)));
      await updateExam(exam.links.self, {
        resultFileIds: uploadedFiles.map((file) => file.id),
      }, exam.etag);
      router.push(`/exams/detail?id=${exam.id}`);
    } catch (error) {
      const { form, ...nextFieldErrors } = translateApiFieldErrors(getApiFieldErrors(error), t);
      if (Object.keys(nextFieldErrors).length > 0) {
        setFieldErrors(nextFieldErrors);
        setErrorMessage(form ?? null);
      } else {
        setErrorMessage(form ?? getApiFormMessage(error, t, "examUpload.saveError"));
      }
    } finally {
      finishSubmission();
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("examUpload.loading")}>{t("examUpload.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !exam) {
    return (
      <PageStatusCard title={t("examUpload.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  return (
    <form className="grid gap-6" onSubmit={handleSubmit}>
      <FeedbackBanner errorMessage={errorMessage} />
      <SectionCard title={t("examUpload.infoTitle")}>
        <div className="grid gap-4 md:grid-cols-3">
          <StaticField label={t("examUpload.patient")} value={patient ? `${patient.firstName} ${patient.lastName}` : "-"} />
          <StaticField label={t("examUpload.requestedBy")} value={medic ? `${medic.firstName} ${medic.lastName}` : "-"} />
          <StaticField label={t("examUpload.type")} value={exam?.type ?? "-"} />
        </div>
      </SectionCard>

      <SectionCard title={t("examUpload.filesSection")}>
        <label className="flex flex-col gap-2">
          <span className="text-sm font-medium text-slate-900">{t("examUpload.filesLabel")}</span>
          <input
            accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
            className="block w-full rounded-2xl border border-slate-200 bg-white px-3 py-3 text-sm text-slate-700 file:mr-3 file:rounded-xl file:border-0 file:bg-[#e8f1ff] file:px-4 file:py-2 file:text-sm file:font-semibold file:text-[#0d47a1] hover:file:bg-[#dbeafe]"
            multiple
            name="resultFiles"
            onChange={handleFilesChange}
            type="file"
          />
          <span className="text-xs text-slate-500">{t("examUpload.filesHelp")}</span>
          {fieldErrors.resultFiles || fieldErrors.resultFileIds ? (
            <span className="text-xs text-red-600">{fieldErrors.resultFiles ?? fieldErrors.resultFileIds}</span>
          ) : null}
        </label>

        {oversizedFiles.length > 0 ? (
          <div className="mt-4 rounded-2xl border border-red-200 bg-red-50 px-4 py-4">
            <p className="text-sm font-semibold text-red-700">{t("examUpload.fileSizeTitle")}</p>
            <ul className="mt-2 space-y-1 text-sm text-red-700">
              {oversizedFiles.map((file) => (
                <li key={file.name}>
                  {file.name} · {formatFileSize(file.size, locale)}
                </li>
              ))}
            </ul>
          </div>
        ) : null}
      </SectionCard>

      <div className="flex flex-col gap-3 sm:flex-row sm:justify-end">
        <SecondaryLink href={`/exams/detail?id=${exam?.id ?? examId}`}>{t("examUpload.cancel")}</SecondaryLink>
        <button
          className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-5 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
          disabled={isSubmitting}
          type="submit"
        >
          {isSubmitting ? t("examUpload.saving") : t("examUpload.submit")}
        </button>
      </div>
    </form>
  );
}

function StaticField({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{label}</p>
      <p className="mt-2 text-sm text-slate-900">{value}</p>
    </div>
  );
}
