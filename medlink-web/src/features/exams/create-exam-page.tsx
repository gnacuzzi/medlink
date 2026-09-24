"use client";

import { useEffect, useMemo, useRef, useState, type ChangeEvent, type FormEvent, type ReactNode } from "react";
import { useRouter, useSearchParams } from "next/navigation";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getAppointment, listMedicPatients } from "@/src/lib/api/prescriptions";
import { createExam } from "@/src/lib/api/exams";
import { getCurrentMedic } from "@/src/lib/api/resources";
import { uploadPrescriptionFile } from "@/src/lib/api/prescriptions";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import type { Appointment } from "@/src/types/appointment";
import type { Medic } from "@/src/types/medic";
import type { PatientSummary } from "@/src/types/patient";

import { FeedbackBanner, PageStatusCard, SectionCard, SecondaryLink, formatDateTime, formatFileSize } from "@/src/features/prescriptions/ui";

const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;

type FormState = {
  patientId: string;
  type: string;
  description: string;
};

export function CreateExamPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [medic, setMedic] = useState<Medic | null>(null);
  const [patients, setPatients] = useState<PatientSummary[]>([]);
  const [appointment, setAppointment] = useState<Appointment | null>(null);
  const [form, setForm] = useState<FormState>({
    patientId: searchParams.get("patientId") ?? "",
    type: "",
    description: "",
  });
  const [selectedFiles, setSelectedFiles] = useState<File[]>([]);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const submissionLock = useRef(false);

  const appointmentId = searchParams.get("appointmentId") ?? "";
  const oversizedFiles = useMemo(() => selectedFiles.filter((file) => file.size > MAX_FILE_SIZE_BYTES), [selectedFiles]);

  function focusField(fieldName: string) {
    if (typeof document === "undefined") return;
    const input = document.querySelector<HTMLElement>(`[name="${fieldName}"]`);
    if (!input) return;
    input.scrollIntoView({ behavior: "smooth", block: "center" });
    input.focus();
  }

  useEffect(() => {
    if (currentUser?.role !== "MEDIC") {
      setIsLoading(false);
      setErrorMessage(t("examForm.forbidden"));
      return;
    }

    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("examForm.unavailableDescription"));
      return;
    }

    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function loadForm() {
      try {
        const nextMedic = await getCurrentMedic(resourceHref);
        const [nextPatients, nextAppointment] = await Promise.all([
          listMedicPatients(nextMedic.id),
          appointmentId ? getAppointment(appointmentId) : Promise.resolve(null),
        ]);

        if (cancelled) return;

        setMedic(nextMedic);
        setPatients(nextPatients);
        setAppointment(nextAppointment);
        setForm((current) => ({
          ...current,
          patientId: nextAppointment?.patientId ?? current.patientId,
        }));
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("examForm.unavailableDescription"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void loadForm();

    return () => {
      cancelled = true;
    };
  }, [appointmentId, currentUser, t]);

  function setField<K extends keyof FormState>(field: K, value: FormState[K]) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function handleFilesChange(event: ChangeEvent<HTMLInputElement>) {
    setSelectedFiles(Array.from(event.target.files ?? []));
    setFieldErrors((current) => {
      const nextErrors = { ...current };
      delete nextErrors.orderFiles;
      delete nextErrors.orderFileIds;
      return nextErrors;
    });
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (submissionLock.current) return;
    setErrorMessage(null);
    setFieldErrors({});

    if (!medic) return;

    const clientErrors: Record<string, string> = {};
    if (!appointmentId && !form.patientId) clientErrors.patientId = t("validation.required");
    if (!form.type.trim()) clientErrors.type = t("validation.required");
    if (!form.description.trim()) clientErrors.description = t("validation.required");
    if (oversizedFiles.length > 0) clientErrors.orderFiles = t("examForm.fileSizeError");
    if (Object.keys(clientErrors).length > 0) {
      setFieldErrors(clientErrors);
      const firstField = ["patientId", "type", "description", "orderFiles"].find((field) => clientErrors[field]);
      if (firstField) focusField(firstField);
      return;
    }

    submissionLock.current = true;
    setIsSubmitting(true);

    try {
      const uploadedFiles = await Promise.all(selectedFiles.map((file) => uploadPrescriptionFile(file)));
      const created = await createExam({
        appointmentId: appointmentId || undefined,
        description: form.description.trim(),
        medicId: medic.id,
        patientId: form.patientId || undefined,
        type: form.type.trim(),
        orderFileIds: uploadedFiles.map((file) => file.id),
      });

      router.push(`/exams/detail?id=${created.id}&created=1`);
    } catch (error) {
      const { form, ...nextFieldErrors } = translateApiFieldErrors(getApiFieldErrors(error), t);
      if (Object.keys(nextFieldErrors).length > 0) {
        setFieldErrors(nextFieldErrors);
        const firstField =
          ["patientId", "type", "description", "orderFiles", "orderFileIds"].find((fieldName) => nextFieldErrors[fieldName]) ??
          Object.keys(nextFieldErrors)[0];
        if (firstField) focusField(firstField);
        setErrorMessage(form ?? null);
      } else {
        setErrorMessage(form ?? getApiFormMessage(error, t, "examForm.saveError"));
      }
    } finally {
      submissionLock.current = false;
      setIsSubmitting(false);
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("examForm.loading")}>{t("examForm.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !medic) {
    return (
      <PageStatusCard title={t("examForm.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  return (
    <form className="grid gap-6" onSubmit={handleSubmit}>
      <FeedbackBanner errorMessage={errorMessage} />

      {appointment ? (
        <SectionCard title={t("examForm.associatedAppointment")}>
          <div className="grid gap-4 md:grid-cols-2">
            <StaticField label={t("examForm.appointmentDate")} value={formatDateTime(appointment.appointmentAt, locale)} />
            <StaticField label={t("examForm.patient")} value={appointment.patientName ?? "-"} />
          </div>
          <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("examForm.appointmentReason")}</p>
            <p className="mt-2 text-sm text-slate-700">{appointment.reason}</p>
          </div>
        </SectionCard>
      ) : null}

      <SectionCard title={t("examForm.details")}>
        <div className="grid gap-4 md:grid-cols-2">
          <SelectField
            disabled={Boolean(appointment)}
            error={fieldErrors.patientId}
            label={t("examForm.patient")}
            name="patientId"
            onChange={(value) => setField("patientId", value)}
            value={form.patientId}
          >
            <option value="">{t("examForm.patientPlaceholder")}</option>
            {patients.map((patient) => (
              <option key={patient.id} value={patient.id}>
                {patient.firstName} {patient.lastName}
              </option>
            ))}
          </SelectField>
          <InputField
            error={fieldErrors.type}
            label={t("examForm.type")}
            name="type"
            onChange={(value) => setField("type", value)}
            value={form.type}
          />
        </div>
        <div className="mt-4">
          <TextAreaField
            error={fieldErrors.description}
            label={t("examForm.description")}
            name="description"
            onChange={(value) => setField("description", value)}
            value={form.description}
          />
          <p className="mt-2 text-xs text-slate-500">{t("examForm.descriptionHelp")}</p>
        </div>
      </SectionCard>

      <SectionCard title={t("examForm.filesSection")}>
        <label className="flex flex-col gap-2">
          <span className="text-sm font-medium text-slate-900">{t("examForm.filesLabel")}</span>
          <input
            accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
            className="block w-full rounded-2xl border border-slate-200 bg-white px-3 py-3 text-sm text-slate-700 file:mr-3 file:rounded-xl file:border-0 file:bg-[#e8f1ff] file:px-4 file:py-2 file:text-sm file:font-semibold file:text-[#0d47a1] hover:file:bg-[#dbeafe]"
            multiple
            name="orderFiles"
            onChange={handleFilesChange}
            type="file"
          />
          <span className="text-xs text-slate-500">{t("examForm.filesHelp")}</span>
          {fieldErrors.orderFiles || fieldErrors.orderFileIds ? (
            <span className="text-xs text-red-600">{fieldErrors.orderFiles ?? fieldErrors.orderFileIds}</span>
          ) : null}
        </label>

        {oversizedFiles.length > 0 ? (
          <div className="mt-4 rounded-2xl border border-red-200 bg-red-50 px-4 py-4">
            <p className="text-sm font-semibold text-red-700">{t("examForm.fileSizeTitle")}</p>
            <ul className="mt-2 space-y-1 text-sm text-red-700">
              {oversizedFiles.map((file) => (
                <li key={file.name}>
                  {file.name} · {formatFileSize(file.size, locale)}
                </li>
              ))}
            </ul>
          </div>
        ) : null}

        {selectedFiles.length > 0 ? (
          <div className="mt-4 grid gap-3">
            {selectedFiles.map((file) => (
              <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3" key={`${file.name}-${file.size}-${file.lastModified}`}>
                <div>
                  <p className="text-sm font-medium text-slate-900">{file.name}</p>
                  <p className="mt-1 text-xs text-slate-500">{formatFileSize(file.size, locale)}</p>
                </div>
              </div>
            ))}
          </div>
        ) : null}
      </SectionCard>

      <div className="flex flex-col gap-3 sm:flex-row sm:justify-end">
        <SecondaryLink href="/exams">{t("examForm.cancel")}</SecondaryLink>
        <button
          className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-5 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
          disabled={isSubmitting}
          type="submit"
        >
          {isSubmitting ? t("examForm.saving") : t("examForm.submit")}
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

function InputField({ error, label, name, onChange, value }: { error?: string; label: string; name: string; onChange: (value: string) => void; value: string; }) {
  return (
    <label className="flex flex-col gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <input
        className={`w-full rounded-2xl border bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition ${
          error ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15" : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        }`}
        name={name}
        onChange={(event) => onChange(event.target.value)}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}

function TextAreaField({ error, label, name, onChange, value }: { error?: string; label: string; name: string; onChange: (value: string) => void; value: string; }) {
  return (
    <label className="flex flex-col gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <textarea
        className={`min-h-36 w-full rounded-2xl border bg-white px-3 py-3 text-sm text-slate-950 outline-none transition ${
          error ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15" : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        }`}
        name={name}
        maxLength={2000}
        onChange={(event) => onChange(event.target.value)}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}

function SelectField({
  children,
  disabled,
  error,
  label,
  name,
  onChange,
  value,
}: {
  children: ReactNode;
  disabled?: boolean;
  error?: string;
  label: string;
  name: string;
  onChange: (value: string) => void;
  value: string;
}) {
  return (
    <label className="flex flex-col gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <select
        className={`w-full rounded-2xl border bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition ${
          error ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15" : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        }`}
        disabled={disabled}
        name={name}
        onChange={(event) => onChange(event.target.value)}
        value={value}
      >
        {children}
      </select>
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}
