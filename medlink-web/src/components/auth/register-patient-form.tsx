"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { useI18n } from "@/src/components/i18n/i18n-provider";
import { loginAfterRegistration } from "@/src/lib/api/auth";
import { ApiError } from "@/src/lib/api/http";
import { registerPatient } from "@/src/lib/api/registration";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";

export function RegisterPatientForm() {
  const { t } = useI18n();
  const router = useRouter();
  const [form, setForm] = useState({
    firstName: "",
    lastName: "",
    email: "",
    mobile: "",
    password: "",
    confirmPassword: "",
    dateOfBirth: "",
    idNumber: "",
    coverageName: "",
    coveragePlan: "",
    affiliateNumber: "",
  });
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();

  function setField<K extends keyof typeof form>(field: K, value: (typeof form)[K]) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setFieldErrors({});

    if (!startSubmission()) return;

    try {
      await registerPatient({
        idNumber: form.idNumber.trim(),
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        dateOfBirth: form.dateOfBirth,
        email: form.email.trim(),
        mobile: form.mobile.trim(),
        coverageName: form.coverageName.trim(),
        coveragePlan: form.coveragePlan.trim(),
        affiliateNumber: form.affiliateNumber.trim(),
        password: form.password,
        repeatPassword: form.confirmPassword,
      });

      const signedIn = await loginAfterRegistration({ email: form.email.trim(), password: form.password });
      router.replace(signedIn ? "/dashboard" : "/login?registered=patient");
    } catch (error) {
      const nextFieldErrors = translateApiFieldErrors(getApiFieldErrors(error), t);
      if (nextFieldErrors.repeatPassword && !nextFieldErrors.confirmPassword) {
        nextFieldErrors.confirmPassword = nextFieldErrors.repeatPassword;
        delete nextFieldErrors.repeatPassword;
      }
      if (nextFieldErrors.passwordConfirmed && !nextFieldErrors.confirmPassword) {
        nextFieldErrors.confirmPassword = nextFieldErrors.passwordConfirmed;
        delete nextFieldErrors.passwordConfirmed;
      }
      const formError = nextFieldErrors.form;
      delete nextFieldErrors.form;
      if (Object.keys(nextFieldErrors).length > 0) {
        setFieldErrors(nextFieldErrors);
        setErrorMessage(formError ?? null);
        return;
      }

      setErrorMessage(formError ?? getApiFormMessage(error, t,
        error instanceof ApiError && error.status === 400
          ? "registerPatient.validationError" : "registerPatient.genericError"));
    } finally {
      finishSubmission();
    }
  }

  return (
    <form className="space-y-6" noValidate onSubmit={handleSubmit}>
      {errorMessage ? (
        <div className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {errorMessage}
        </div>
      ) : null}

      <section className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6">
        <h2 className="text-base font-semibold text-slate-950">{t("registerPatient.sectionPatient")}</h2>
        <div className="grid gap-4 md:grid-cols-2">
          <Input error={fieldErrors.firstName} label={t("registerPatient.firstName")} value={form.firstName} onChange={(value) => setField("firstName", value)} />
          <Input error={fieldErrors.lastName} label={t("registerPatient.lastName")} value={form.lastName} onChange={(value) => setField("lastName", value)} />
          <Input error={fieldErrors.email} label={t("registerPatient.email")} type="email" value={form.email} onChange={(value) => setField("email", value)} />
          <Input error={fieldErrors.mobile} label={t("registerPatient.mobile")} value={form.mobile} onChange={(value) => setField("mobile", value)} />
          <Input error={fieldErrors.password} label={t("registerPatient.password")} type="password" value={form.password} onChange={(value) => setField("password", value)} />
          <Input error={fieldErrors.confirmPassword} label={t("registerPatient.confirmPassword")} type="password" value={form.confirmPassword} onChange={(value) => setField("confirmPassword", value)} />
          <Input error={fieldErrors.dateOfBirth} label={t("registerPatient.dateOfBirth")} type="date" value={form.dateOfBirth} onChange={(value) => setField("dateOfBirth", value)} />
          <Input error={fieldErrors.idNumber} label={t("registerPatient.idNumber")} value={form.idNumber} onChange={(value) => setField("idNumber", value)} />
        </div>
      </section>

      <section className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6">
        <h2 className="text-base font-semibold text-slate-950">{t("registerPatient.sectionCoverage")}</h2>
        <div className="grid gap-4 md:grid-cols-2">
          <Input error={fieldErrors.coverageName} label={t("registerPatient.coverageName")} value={form.coverageName} onChange={(value) => setField("coverageName", value)} />
          <Input error={fieldErrors.coveragePlan} label={t("registerPatient.coveragePlan")} value={form.coveragePlan} onChange={(value) => setField("coveragePlan", value)} />
          <Input error={fieldErrors.affiliateNumber} label={t("registerPatient.affiliateNumber")} value={form.affiliateNumber} onChange={(value) => setField("affiliateNumber", value)} />
        </div>
      </section>

      <div className="flex flex-col items-center justify-center gap-3 sm:flex-row">
        <Link
          className="inline-flex rounded-xl border border-slate-200 bg-white px-6 py-2 text-sm text-slate-700 transition hover:bg-slate-50"
          href="/login"
        >
          {t("common.backToLogin")}
        </Link>
        <button
          className="inline-flex rounded-xl bg-[#0d47a1] px-6 py-2 text-sm text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
          disabled={isSubmitting}
          type="submit"
        >
          {isSubmitting ? t("registerPatient.submitting") : t("common.register")}
        </button>
      </div>

      <div className="text-center text-sm text-slate-500">
        <Link className="font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/medics/new">
          {t("login.registerMedic")}
        </Link>
      </div>
    </form>
  );
}

function Input({
  error,
  label,
  onChange,
  type = "text",
  value,
}: {
  error?: string;
  label: string;
  onChange: (value: string) => void;
  type?: string;
  value: string;
}) {
  return (
    <label className="flex flex-col gap-2">
      <span className="text-sm font-medium text-slate-900">{label}</span>
      <input
        className={`w-full rounded-xl border bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition ${
          error
            ? "border-red-300 focus:border-red-500 focus:ring-2 focus:ring-red-500/15"
            : "border-slate-200 focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
        }`}
        onChange={(event) => onChange(event.target.value)}
        type={type}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}
