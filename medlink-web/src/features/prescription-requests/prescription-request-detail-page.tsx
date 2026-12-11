"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useEffect, useMemo, useRef, useState, type ChangeEvent, type FormEvent } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { DownloadButton } from "@/src/components/files/download-button";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getPrescriptionRequest, updatePrescriptionRequest } from "@/src/lib/api/prescription-requests";
import {
  fetchBlobFromFile,
  getMedic,
  getPatient,
  getPrescription,
  listPrescriptionFiles,
  uploadPrescriptionFile,
} from "@/src/lib/api/prescriptions";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import type { StoredFile } from "@/src/types/file";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";
import type { Prescription } from "@/src/types/prescription";
import type { RequestPrescription } from "@/src/types/request-prescription";

import { FeedbackBanner, PageStatusCard, SectionCard, formatDateTime, formatFileSize } from "@/src/features/prescriptions/ui";

const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;

type ApprovalFormState = {
  description: string;
  frequency: string;
  doctorNotes: string;
};

export function PrescriptionRequestDetailPage({ requestId }: { requestId: string }) {
  const router = useRouter();
  const searchParams = useSearchParams();
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [request, setRequest] = useState<RequestPrescription | null>(null);
  const [patient, setPatient] = useState<Patient | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [oldPrescription, setOldPrescription] = useState<Prescription | null>(null);
  const [newPrescription, setNewPrescription] = useState<Prescription | null>(null);
  const [oldFiles, setOldFiles] = useState<StoredFile[]>([]);
  const [newFiles, setNewFiles] = useState<StoredFile[]>([]);
  const [selectedFiles, setSelectedFiles] = useState<File[]>([]);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [form, setForm] = useState<ApprovalFormState>({
    description: "",
    frequency: "",
    doctorNotes: "",
  });
  const [mode, setMode] = useState<"approve" | "reject" | null>(null);
  const decisionFormRef = useRef<HTMLFormElement>(null);
  const decisionButtonRef = useRef<HTMLButtonElement>(null);
  const [isLoading, setIsLoading] = useState(true);
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();
  const [busyFileId, setBusyFileId] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [relatedErrorMessage, setRelatedErrorMessage] = useState<string | null>(null);

  const oversizedFiles = useMemo(() => selectedFiles.filter((file) => file.size > MAX_FILE_SIZE_BYTES), [selectedFiles]);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      setIsLoading(true);
      setErrorMessage(null);
      setRelatedErrorMessage(null);

      try {
        const nextRequest = await getPrescriptionRequest(requestId);
        if (cancelled) return;
        setRequest(nextRequest);

        const [patientResult, medicResult, oldPrescriptionResult, newPrescriptionResult] = await Promise.allSettled([
          nextRequest.links.patient ? getPatient(nextRequest.links.patient) : Promise.resolve(null),
          nextRequest.links.medic ? getMedic(nextRequest.links.medic) : Promise.resolve(null),
          nextRequest.links.oldPrescription ? getPrescription(nextRequest.links.oldPrescription) : Promise.resolve(null),
          nextRequest.links.newPrescription ? getPrescription(nextRequest.links.newPrescription) : Promise.resolve(null),
        ]);

        const nextPatient = patientResult.status === "fulfilled" ? patientResult.value : null;
        const nextMedic = medicResult.status === "fulfilled" ? medicResult.value : null;
        const nextOldPrescription = oldPrescriptionResult.status === "fulfilled" ? oldPrescriptionResult.value : null;
        const nextNewPrescription = newPrescriptionResult.status === "fulfilled" ? newPrescriptionResult.value : null;
        const [oldFilesResult, newFilesResult] = await Promise.allSettled([
          nextOldPrescription ? listPrescriptionFiles(nextOldPrescription.id, nextOldPrescription.links.files) : Promise.resolve([]),
          nextNewPrescription ? listPrescriptionFiles(nextNewPrescription.id, nextNewPrescription.links.files) : Promise.resolve([]),
        ]);

        if (cancelled) {
          return;
        }

        setPatient(nextPatient);
        setMedic(nextMedic);
        setOldPrescription(nextOldPrescription);
        setNewPrescription(nextNewPrescription);
        setOldFiles(oldFilesResult.status === "fulfilled" ? oldFilesResult.value : []);
        setNewFiles(newFilesResult.status === "fulfilled" ? newFilesResult.value : []);
        setForm({
          description: nextOldPrescription?.description ?? "",
          frequency: nextOldPrescription?.frequency ?? "",
          doctorNotes: nextRequest.doctorNotes ?? "",
        });
        if ([patientResult, medicResult, oldPrescriptionResult, newPrescriptionResult, oldFilesResult, newFilesResult]
          .some((result) => result.status === "rejected")) {
          setRelatedErrorMessage(t("prescriptionRequestDetail.relatedUnavailable"));
        }
      } catch {
        if (!cancelled) {
          setRequest(null);
          setErrorMessage(t("prescriptionRequestDetail.unavailableDescription"));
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
  }, [requestId, t]);

  useEffect(() => {
    const decisionForm = decisionFormRef.current;
    if (!mode || !decisionForm) return;

    decisionForm.querySelector<HTMLElement>("input, textarea")?.focus({ preventScroll: true });
    const reduceMotion = window.matchMedia?.("(prefers-reduced-motion: reduce)")?.matches;
    decisionForm.scrollIntoView?.({ behavior: reduceMotion ? "instant" : "smooth", block: "start" });
  }, [mode]);

  function openDecision(nextMode: "approve" | "reject", button: HTMLButtonElement) {
    decisionButtonRef.current = button;
    if (mode === nextMode) {
      decisionFormRef.current?.querySelector<HTMLElement>("input, textarea")?.focus();
      return;
    }
    setSelectedFiles([]);
    setFieldErrors({});
    setErrorMessage(null);
    setMode(nextMode);
  }

  function closeDecision() {
    setMode(null);
    setSelectedFiles([]);
    setFieldErrors({});
    setErrorMessage(null);
    decisionButtonRef.current?.focus();
  }

  function setField<K extends keyof ApprovalFormState>(field: K, value: ApprovalFormState[K]) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function handleFilesChange(event: ChangeEvent<HTMLInputElement>) {
    setSelectedFiles(Array.from(event.target.files ?? []));
  }

  async function handleDecision(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    if (!request || !mode) {
      return;
    }

    const clientErrors: Record<string, string> = {};
    if (mode === "approve") {
      if (!form.description.trim()) clientErrors.description = t("validation.required");
      if (!form.frequency.trim()) clientErrors.frequency = t("validation.required");
      if (oversizedFiles.length > 0) clientErrors.fileIds = t("prescriptionRequestDetail.fileSizeError");
    } else if (!form.doctorNotes.trim()) {
      clientErrors.doctorNotes = t("validation.required");
    }
    if (Object.keys(clientErrors).length > 0) {
      setFieldErrors(clientErrors);
      return;
    }

    if (!startSubmission()) return;
    setFieldErrors({});
    setErrorMessage(null);

    try {
      const uploadedFiles = mode === "approve"
        ? await Promise.all(selectedFiles.map((file) => uploadPrescriptionFile(file)))
        : [];

      await updatePrescriptionRequest(request.links.self, {
        description: mode === "approve" ? form.description.trim() : undefined,
        doctorNotes: form.doctorNotes.trim() || undefined,
        fileIds: uploadedFiles.map((file) => file.id),
        frequency: mode === "approve" ? form.frequency.trim() : undefined,
        status: mode === "approve" ? "APPROVED" : "REJECTED",
      }, request.etag);

      setMode(null);
      setSelectedFiles([]);
      router.refresh();
      const refreshed = await getPrescriptionRequest(request.id);
      setRequest(refreshed);
      if (refreshed.links.newPrescription) {
        const prescription = await getPrescription(refreshed.links.newPrescription);
        setNewPrescription(prescription);
        setNewFiles(await listPrescriptionFiles(prescription.id, prescription.links.files));
      }
      setErrorMessage(null);
    } catch (error) {
      const { form, ...nextFieldErrors } = translateApiFieldErrors(getApiFieldErrors(error), t);
      setFieldErrors(nextFieldErrors);
      setErrorMessage(form ?? (Object.keys(nextFieldErrors).length === 0
        ? getApiFormMessage(error, t, "prescriptionRequestDetail.saveError") : null));
    } finally {
      finishSubmission();
    }
  }

  async function handleDownload(file: StoredFile) {
    setBusyFileId(file.id);

    try {
      const { blob, headers } = await fetchBlobFromFile(file.links.content);
      const fileUrl = URL.createObjectURL(blob);
      const disposition = headers.get("content-disposition") ?? "";
      const match = disposition.match(/filename="([^"]+)"/);
      const filename = match?.[1] ?? file.filename;
      const anchor = document.createElement("a");
      anchor.href = fileUrl;
      anchor.download = filename;
      document.body.appendChild(anchor);
      anchor.click();
      anchor.remove();
      window.setTimeout(() => URL.revokeObjectURL(fileUrl), 60_000);
    } finally {
      setBusyFileId(null);
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("prescriptionRequestDetail.loading")}>{t("prescriptionRequestDetail.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !request) {
    return (
      <PageStatusCard title={t("prescriptionRequestDetail.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  if (!request) {
    return (
      <PageStatusCard title={t("prescriptionRequestDetail.unavailable")}>
        <span className="text-red-600">{t("prescriptionRequestDetail.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  const canResolve = currentUser?.role === "MEDIC" && request.status === "PENDING";

  return (
    <div className="grid gap-6">
      <div>
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/prescription-requests">
          {t("prescriptionRequestDetail.back")}
        </Link>
      </div>

      <FeedbackBanner errorMessage={(mode ? null : errorMessage) ?? relatedErrorMessage} successMessage={searchParams.get("created") ? t("common.createdSuccess") : null} />

      <SectionCard title={oldPrescription?.description ?? t("prescriptionRequestDetail.requestTitle")}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("prescriptionRequestDetail.status")} value={request.status} />
          <InfoBlock label={t("prescriptionRequestDetail.requestDate")} value={formatDateTime(request.createdAt, locale)} />
          <InfoBlock label={t("prescriptionRequestDetail.patient")} value={patient ? `${patient.firstName} ${patient.lastName}` : "-"} />
          <InfoBlock label={t("prescriptionRequestDetail.medic")} value={medic ? `${medic.firstName} ${medic.lastName}` : "-"} />
        </div>
        <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("prescriptionRequestDetail.patientReason")}</p>
          <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">{request.patientReason}</p>
        </div>
        <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("prescriptionRequestDetail.doctorNotes")}</p>
          <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">{request.doctorNotes || t("prescriptionRequestDetail.emptyDoctorNotes")}</p>
        </div>
      </SectionCard>

      {oldPrescription ? (
        <SectionCard title={t("prescriptionRequestDetail.originalPrescription")}>
          <div className="grid gap-4 md:grid-cols-2">
            <InfoBlock label={t("prescriptionRequestDetail.frequency")} value={oldPrescription.frequency} />
          </div>
          <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("prescriptionRequestDetail.description")}</p>
            <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">{oldPrescription.description}</p>
          </div>
        </SectionCard>
      ) : null}

      <FilesSection
        busyFileId={busyFileId}
        files={oldFiles}
        onDownload={handleDownload}
        t={t}
        title={t("prescriptionRequestDetail.originalFiles")}
      />

      {newPrescription ? (
        <>
          <SectionCard title={t("prescriptionRequestDetail.newPrescription")}>
            <div className="grid gap-4 md:grid-cols-2">
              <InfoBlock label={t("prescriptionRequestDetail.frequency")} value={newPrescription.frequency} />
            </div>
            <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
              <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("prescriptionRequestDetail.description")}</p>
              <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">{newPrescription.description}</p>
            </div>
          </SectionCard>

          <FilesSection
            busyFileId={busyFileId}
            files={newFiles}
            onDownload={handleDownload}
            t={t}
            title={t("prescriptionRequestDetail.newFiles")}
          />
        </>
      ) : null}

      {canResolve ? (
        <SectionCard title={t("prescriptionRequestDetail.resolveTitle")}>
          <div className="flex flex-wrap gap-2">
            <button
              aria-controls={mode ? "request-decision-form" : undefined}
              aria-expanded={mode === "approve"}
              className="inline-flex items-center justify-center rounded-xl bg-emerald-700 px-4 py-2.5 text-sm font-medium text-white transition hover:bg-emerald-800 disabled:opacity-60"
              disabled={isSubmitting}
              onClick={(event) => openDecision("approve", event.currentTarget)}
              type="button"
            >
              {t("prescriptionRequestDetail.approve")}
            </button>
            <button
              aria-controls={mode ? "request-decision-form" : undefined}
              aria-expanded={mode === "reject"}
              className="inline-flex items-center justify-center rounded-xl border border-red-200 px-4 py-2.5 text-sm font-medium text-red-700 transition hover:bg-red-50 disabled:opacity-60"
              disabled={isSubmitting}
              onClick={(event) => openDecision("reject", event.currentTarget)}
              type="button"
            >
              {t("prescriptionRequestDetail.reject")}
            </button>
          </div>
        </SectionCard>
      ) : null}

      {canResolve && mode ? (
        <form className="grid scroll-mt-6 gap-4" id="request-decision-form" onSubmit={handleDecision} ref={decisionFormRef}>
          <FeedbackBanner errorMessage={errorMessage} />
          <SectionCard title={mode === "approve" ? t("prescriptionRequestDetail.approveTitle") : t("prescriptionRequestDetail.rejectTitle")}>
            {mode === "approve" ? (
              <>
                <div className="grid gap-4 md:grid-cols-2">
                  <TextField
                    error={fieldErrors.description}
                    label={t("prescriptionRequestDetail.description")}
                    name="description"
                    onChange={(value) => setField("description", value)}
                    value={form.description}
                  />
                  <TextField
                    error={fieldErrors.frequency}
                    label={t("prescriptionRequestDetail.frequency")}
                    name="frequency"
                    onChange={(value) => setField("frequency", value)}
                    value={form.frequency}
                  />
                </div>
                <div className="mt-4">
                  <TextAreaField
                    error={fieldErrors.doctorNotes}
                    label={t("prescriptionRequestDetail.doctorNotes")}
                    name="doctorNotes"
                    onChange={(value) => setField("doctorNotes", value)}
                    value={form.doctorNotes}
                  />
                </div>
                <div className="mt-4">
                  <label className="flex flex-col gap-2">
                    <span className="text-sm font-medium text-slate-900">{t("prescriptionRequestDetail.filesLabel")}</span>
                    <input
                      accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
                      className="block w-full rounded-2xl border border-slate-200 bg-white px-3 py-3 text-sm text-slate-700 file:mr-3 file:rounded-xl file:border-0 file:bg-[#e8f1ff] file:px-4 file:py-2 file:text-sm file:font-semibold file:text-[#0d47a1] hover:file:bg-[#dbeafe]"
                      multiple
                      name="fileIds"
                      onChange={handleFilesChange}
                      type="file"
                    />
                    <span className="text-xs text-slate-500">{t("prescriptionRequestDetail.filesHelp")}</span>
                    {fieldErrors.fileIds ? <span className="text-xs text-red-600">{fieldErrors.fileIds}</span> : null}
                  </label>
                  {oversizedFiles.length > 0 ? (
                    <div className="mt-4 rounded-2xl border border-red-200 bg-red-50 px-4 py-4">
                      <p className="text-sm font-semibold text-red-700">{t("prescriptionRequestDetail.fileSizeTitle")}</p>
                      <ul className="mt-2 space-y-1 text-sm text-red-700">
                        {oversizedFiles.map((file) => (
                          <li key={file.name}>
                            {file.name} · {formatFileSize(file.size, locale)}
                          </li>
                        ))}
                      </ul>
                    </div>
                  ) : null}
                </div>
              </>
            ) : (
              <TextAreaField
                error={fieldErrors.doctorNotes}
                label={t("prescriptionRequestDetail.doctorNotes")}
                name="doctorNotes"
                onChange={(value) => setField("doctorNotes", value)}
                value={form.doctorNotes}
              />
            )}

            <div className="mt-5 flex flex-wrap gap-3">
              <button
                className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
                disabled={isSubmitting}
                type="submit"
              >
                {isSubmitting ? t("prescriptionRequestDetail.submitting") : mode === "approve" ? t("prescriptionRequestDetail.confirmApprove") : t("prescriptionRequestDetail.confirmReject")}
              </button>
              <button
                className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
                disabled={isSubmitting}
                onClick={closeDecision}
                type="button"
              >
                {t("prescriptionRequestDetail.cancelAction")}
              </button>
            </div>
          </SectionCard>
        </form>
      ) : null}
    </div>
  );
}

function FilesSection({
  busyFileId,
  files,
  onDownload,
  t,
  title,
}: {
  busyFileId: string | null;
  files: StoredFile[];
  onDownload: (file: StoredFile) => Promise<void>;
  t: (key: string, values?: Record<string, string | number>) => string;
  title: string;
}) {
  return (
    <SectionCard title={title}>
      {files.length === 0 ? (
        <p className="text-sm text-slate-500">{t("prescriptionRequestDetail.emptyFiles")}</p>
      ) : (
        <div className="grid gap-3">
          {files.map((file) => (
            <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={file.id}>
              <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
                <p className="text-sm font-semibold text-slate-900">{file.filename}</p>
                <DownloadButton
                  className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
                  disabled={busyFileId === file.id}
                  onDownload={() => onDownload(file)}
                >
                  {t("prescriptionRequestDetail.download")}
                </DownloadButton>
              </div>
            </div>
          ))}
        </div>
      )}
    </SectionCard>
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

function TextField({
  error,
  label,
  name,
  onChange,
  value,
}: {
  error?: string;
  label: string;
  name: string;
  onChange: (value: string) => void;
  value: string;
}) {
  return (
    <label className="grid gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <input
        className={`h-11 rounded-xl border bg-white px-3 text-sm text-slate-900 outline-none transition ${
          error ? "border-red-300" : "border-slate-200 focus:border-[#0d47a1]"
        }`}
        name={name}
        onChange={(event) => onChange(event.target.value)}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}

function TextAreaField({
  error,
  label,
  name,
  onChange,
  value,
}: {
  error?: string;
  label: string;
  name: string;
  onChange: (value: string) => void;
  value: string;
}) {
  return (
    <label className="grid gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <textarea
        className={`min-h-32 rounded-2xl border bg-white px-3 py-3 text-sm text-slate-900 outline-none transition ${
          error ? "border-red-300" : "border-slate-200 focus:border-[#0d47a1]"
        }`}
        maxLength={2000}
        name={name}
        onChange={(event) => onChange(event.target.value)}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}
