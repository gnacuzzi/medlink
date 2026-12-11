"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { canCommentOnExam } from "@/src/features/exams/exam-observations";
import { getExam, updateExam } from "@/src/lib/api/exams";
import { getPatient } from "@/src/lib/api/prescriptions";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import type { Exam } from "@/src/types/exam";
import type { Patient } from "@/src/types/patient";

import { FeedbackBanner, PageStatusCard, SectionCard, SecondaryLink } from "@/src/features/prescriptions/ui";

export function ExamCommentPage({ examId }: { examId: string }) {
  const router = useRouter();
  const currentUser = useCurrentUser();
  const { t } = useI18n();
  const [exam, setExam] = useState<Exam | null>(null);
  const [patient, setPatient] = useState<Patient | null>(null);
  const [comment, setComment] = useState("");
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();

  useEffect(() => {
    if (currentUser?.role !== "MEDIC") {
      setIsLoading(false);
      setErrorMessage(t("examComment.forbidden"));
      return;
    }

    let cancelled = false;

    async function load() {
      try {
        const nextExam = await getExam(examId);
        const nextPatient = nextExam.links.patient ? await getPatient(nextExam.links.patient) : null;
        if (cancelled) return;
        setExam(nextExam);
        setPatient(nextPatient);
        setComment(nextExam.resultResponse ?? "");
        setErrorMessage(null);
      } catch {
        if (!cancelled) setErrorMessage(t("examComment.unavailableDescription"));
      } finally {
        if (!cancelled) setIsLoading(false);
      }
    }

    void load();

    return () => {
      cancelled = true;
    };
  }, [currentUser, examId, t]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setFieldErrors({});

    if (!exam || !canCommentOnExam(exam.status)) return;

    if (!startSubmission()) return;
    try {
      await updateExam(exam.links.self, {
        resultComment: comment,
      }, exam.etag);
      router.push(`/exams/detail?id=${exam.id}`);
    } catch (error) {
      const { form, ...nextFieldErrors } = translateApiFieldErrors(getApiFieldErrors(error), t);
      if (Object.keys(nextFieldErrors).length > 0) {
        setFieldErrors(nextFieldErrors);
        setErrorMessage(form ?? null);
      } else {
        setErrorMessage(form ?? getApiFormMessage(error, t, "examComment.saveError"));
      }
    } finally {
      finishSubmission();
    }
  }

  if (isLoading) {
    return <PageStatusCard title={t("examComment.loading")}>{t("examComment.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage && !exam) {
    return (
      <PageStatusCard title={t("examComment.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  if (exam && !canCommentOnExam(exam.status)) {
    return (
      <PageStatusCard title={t("examComment.commentLabel")}>
        <p>{t("examComment.awaitingResults")}</p>
        <div className="mt-4">
          <SecondaryLink href={`/exams/detail?id=${exam.id}`}>{t("examComment.backToExam")}</SecondaryLink>
        </div>
      </PageStatusCard>
    );
  }

  return (
    <form className="grid gap-6" onSubmit={handleSubmit}>
      <FeedbackBanner errorMessage={errorMessage} />
      <SectionCard title={t("examComment.infoTitle")}>
        <div className="grid gap-4 md:grid-cols-2">
          <StaticField label={t("examComment.patient")} value={patient ? `${patient.firstName} ${patient.lastName}` : "-"} />
          <StaticField label={t("examComment.type")} value={exam?.type ?? "-"} />
        </div>
        {exam?.description ? (
          <div className="mt-5 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{t("examComment.description")}</p>
            <p className="mt-2 text-sm text-slate-700">{exam.description}</p>
          </div>
        ) : null}
      </SectionCard>

      <SectionCard title={t("examComment.commentLabel")}>
        <label className="flex flex-col gap-2">
          <textarea
            className={`min-h-40 w-full rounded-2xl border bg-white px-3 py-3 text-sm text-slate-950 outline-none transition ${
              fieldErrors.resultComment ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15" : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
            }`}
            maxLength={2000}
            name="resultComment"
            onChange={(event) => setComment(event.target.value)}
            placeholder={t("examComment.placeholder")}
            value={comment}
          />
          {fieldErrors.resultComment ? <span className="text-xs text-red-600">{fieldErrors.resultComment}</span> : null}
        </label>
      </SectionCard>

      <div className="flex flex-col gap-3 sm:flex-row sm:justify-end">
        <SecondaryLink href={`/exams/detail?id=${exam?.id ?? examId}`}>{t("examComment.cancel")}</SecondaryLink>
        <button
          className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-5 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
          disabled={isSubmitting}
          type="submit"
        >
          {isSubmitting ? t("examComment.saving") : t("examComment.submit")}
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
