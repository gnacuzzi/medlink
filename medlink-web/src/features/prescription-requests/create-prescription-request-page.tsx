"use client";

import { useRouter, useSearchParams } from "next/navigation";
import { useEffect, useRef, useState, type FormEvent } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { ApiError } from "@/src/lib/api/http";
import { createPrescriptionRequest } from "@/src/lib/api/prescription-requests";
import { getMedic, getPrescription, listPrescriptionFiles } from "@/src/lib/api/prescriptions";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import type { Medic } from "@/src/types/medic";
import type { Prescription } from "@/src/types/prescription";

import { FeedbackBanner, PageStatusCard, SectionCard } from "@/src/features/prescriptions/ui";

export function CreatePrescriptionRequestPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const currentUser = useCurrentUser();
  const { t } = useI18n();
  const oldPrescriptionId = searchParams.get("oldPrescriptionId") ?? "";
  const [prescription, setPrescription] = useState<Prescription | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [filesCount, setFilesCount] = useState(0);
  const [patientReason, setPatientReason] = useState("");
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const errorBannerRef = useRef<HTMLDivElement>(null);
  const [isLoading, setIsLoading] = useState(true);
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();

  useEffect(() => {
    if (currentUser?.role !== "PATIENT") {
      setIsLoading(false);
      setErrorMessage(t("prescriptionRequestForm.forbidden"));
      return;
    }

    if (!oldPrescriptionId) {
      setIsLoading(false);
      setErrorMessage(t("prescriptionRequestForm.unavailableDescription"));
      return;
    }

    let cancelled = false;

    async function load() {
      try {
        const nextPrescription = await getPrescription(oldPrescriptionId);
        const [nextMedic, nextFiles] = await Promise.all([
          nextPrescription.links.medic ? getMedic(nextPrescription.links.medic) : Promise.resolve(null),
          listPrescriptionFiles(nextPrescription.id, nextPrescription.links.files),
        ]);

        if (cancelled) {
          return;
        }

        setPrescription(nextPrescription);
        setMedic(nextMedic);
        setFilesCount(nextFiles.length);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("prescriptionRequestForm.unavailableDescription"));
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
  }, [currentUser, oldPrescriptionId, t]);

  useEffect(() => {
    const banner = errorBannerRef.current;
    if (!errorMessage || !banner) return;

    banner.focus({ preventScroll: true });
    const reduceMotion = window.matchMedia?.("(prefers-reduced-motion: reduce)")?.matches;
    banner.scrollIntoView?.({ behavior: reduceMotion ? "instant" : "smooth", block: "start" });
  }, [errorMessage]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFieldErrors({});
    setErrorMessage(null);
    if (!patientReason.trim()) {
      setFieldErrors({ patientReason: t("validation.required") });
      return;
    }
    if (!startSubmission()) return;

    try {
      const created = await createPrescriptionRequest({
        oldPrescriptionId,
        patientReason: patientReason.trim(),
      });
      router.push(`/prescription-requests/detail?id=${created.id}&created=1`);
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) {
        setErrorMessage(t("prescriptionRequestForm.alreadyPending"));
        return;
      }

      const { form, ...nextFieldErrors } = translateApiFieldErrors(getApiFieldErrors(error), t);
      setFieldErrors(nextFieldErrors);
      setErrorMessage(form ?? (Object.keys(nextFieldErrors).length === 0
        ? getApiFormMessage(error, t, "prescriptionRequestForm.saveError") : null));
    } finally {
      finishSubmission();
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("prescriptionRequestForm.loading")}>{t("prescriptionRequestForm.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !prescription) {
    return (
      <PageStatusCard title={t("prescriptionRequestForm.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  if (!prescription) {
    return (
      <PageStatusCard title={t("prescriptionRequestForm.unavailable")}>
        <span className="text-red-600">{t("prescriptionRequestForm.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  return (
    <form className="grid gap-6" onSubmit={handleSubmit}>
      {errorMessage && (
        <div className="scroll-mt-6 rounded-2xl" ref={errorBannerRef} role="alert" tabIndex={-1}>
          <FeedbackBanner errorMessage={errorMessage} />
        </div>
      )}

      <SectionCard title={t("prescriptionRequestForm.originalPrescription")}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("prescriptionRequestForm.medic")} value={medic ? `${medic.firstName} ${medic.lastName}` : "-"} />
          <InfoBlock label={t("prescriptionRequestForm.frequency")} value={prescription.frequency} />
          <InfoBlock label={t("prescriptionRequestForm.filesCount")} value={String(filesCount)} />
        </div>
        <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("prescriptionRequestForm.description")}</p>
          <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">{prescription.description}</p>
        </div>
      </SectionCard>

      <SectionCard title={t("prescriptionRequestForm.requestReasonTitle")}>
        <label className="grid gap-2">
          <span className="text-sm font-medium text-slate-900">{t("prescriptionRequestForm.patientReason")}</span>
          <textarea
            className={`min-h-36 rounded-2xl border bg-white px-3 py-3 text-sm text-slate-900 outline-none transition ${
              fieldErrors.patientReason ? "border-red-300" : "border-slate-200 focus:border-[#0d47a1]"
            }`}
            maxLength={2000}
            name="patientReason"
            onChange={(event) => setPatientReason(event.target.value)}
            placeholder={t("prescriptionRequestForm.patientReasonPlaceholder")}
            value={patientReason}
          />
          {fieldErrors.patientReason ? <span className="text-xs text-red-600">{fieldErrors.patientReason}</span> : null}
        </label>
      </SectionCard>

      <div className="flex flex-wrap gap-3">
        <button
          className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
          disabled={isSubmitting}
          type="submit"
        >
          {isSubmitting ? t("prescriptionRequestForm.submitting") : t("prescriptionRequestForm.submit")}
        </button>
      </div>
    </form>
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
