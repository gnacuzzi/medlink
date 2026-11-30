"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { AppointmentDurationField } from "@/src/components/forms/appointment-duration-field";
import { ConsultationFields } from "@/src/components/forms/consultation-fields";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { loginAfterRegistration } from "@/src/lib/api/auth";
import { ApiError } from "@/src/lib/api/http";
import { registerMedic } from "@/src/lib/api/registration";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import { parseConsultationForm, type ConsultationForm } from "@/src/lib/consultation-details";

export function RegisterMedicForm() {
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
    specialty: "",
    licenseNumber: "",
    address: "",
    city: "",
    postalCode: "",
    country: "",
    appointmentDurationMinutes: "30",
  });
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [consultation, setConsultation] = useState<ConsultationForm>({ price: "", coverages: "" });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();

  function setField<K extends keyof typeof form>(field: K, value: (typeof form)[K]) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setFieldErrors({});

    const details = parseConsultationForm(consultation);
    if (details.invalidPrice || details.invalidCoverages) {
      setFieldErrors({
        ...(details.invalidPrice ? { appointmentPrice: t("consultation.invalidPrice") } : {}),
        ...(details.invalidCoverages ? { acceptedCoverageNames: t("consultation.invalidCoverages") } : {}),
      });
      return;
    }
    if (!startSubmission()) return;

    try {
      await registerMedic({
        idNumber: form.idNumber.trim(),
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        dateOfBirth: form.dateOfBirth,
        email: form.email.trim(),
        mobile: form.mobile.trim(),
        specialty: form.specialty.trim(),
        licenseNumber: form.licenseNumber.trim(),
        password: form.password,
        repeatPassword: form.confirmPassword,
        address: form.address.trim(),
        city: form.city.trim(),
        postalCode: form.postalCode.trim(),
        country: form.country.trim(),
        appointmentDurationMinutes: Number.parseInt(form.appointmentDurationMinutes, 10),
        ...(details.price !== undefined ? { appointmentPrice: details.price } : {}),
        ...(details.names.length > 0 ? { acceptedCoverageNames: details.names } : {}),
      });

      const signedIn = await loginAfterRegistration({ email: form.email.trim(), password: form.password });
      router.replace(signedIn ? "/dashboard" : "/login?registered=medic");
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
          ? "registerMedic.validationError" : "registerMedic.genericError"));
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
        <h2 className="text-base font-semibold text-slate-950">{t("registerMedic.sectionMedic")}</h2>
        <div className="grid gap-4 md:grid-cols-2">
          <Input error={fieldErrors.firstName} label={t("registerMedic.firstName")} value={form.firstName} onChange={(value) => setField("firstName", value)} />
          <Input error={fieldErrors.lastName} label={t("registerMedic.lastName")} value={form.lastName} onChange={(value) => setField("lastName", value)} />
          <Input error={fieldErrors.email} label={t("registerMedic.email")} type="email" value={form.email} onChange={(value) => setField("email", value)} />
          <Input error={fieldErrors.mobile} label={t("registerMedic.mobile")} value={form.mobile} onChange={(value) => setField("mobile", value)} />
          <Input error={fieldErrors.password} label={t("registerMedic.password")} type="password" value={form.password} onChange={(value) => setField("password", value)} />
          <Input error={fieldErrors.confirmPassword} label={t("registerMedic.confirmPassword")} type="password" value={form.confirmPassword} onChange={(value) => setField("confirmPassword", value)} />
          <Input error={fieldErrors.dateOfBirth} label={t("registerMedic.dateOfBirth")} type="date" value={form.dateOfBirth} onChange={(value) => setField("dateOfBirth", value)} />
          <Input error={fieldErrors.idNumber} label={t("registerMedic.idNumber")} value={form.idNumber} onChange={(value) => setField("idNumber", value)} />
        </div>
      </section>

      <section className="space-y-4 rounded-2xl border border-slate-200 bg-white p-6">
        <h2 className="text-base font-semibold text-slate-950">{t("registerMedic.sectionProfessional")}</h2>
        <div className="grid gap-4 md:grid-cols-2">
          <Input error={fieldErrors.specialty} label={t("registerMedic.specialty")} value={form.specialty} onChange={(value) => setField("specialty", value)} />
          <Input error={fieldErrors.licenseNumber} label={t("registerMedic.licenseNumber")} value={form.licenseNumber} onChange={(value) => setField("licenseNumber", value)} />
          <Input error={fieldErrors.address} label={t("registerMedic.address")} value={form.address} onChange={(value) => setField("address", value)} />
          <Input error={fieldErrors.city} label={t("registerMedic.city")} value={form.city} onChange={(value) => setField("city", value)} />
          <Input error={fieldErrors.postalCode} label={t("registerMedic.postalCode")} value={form.postalCode} onChange={(value) => setField("postalCode", value)} />
          <Input error={fieldErrors.country} label={t("registerMedic.country")} value={form.country} onChange={(value) => setField("country", value)} />
          <AppointmentDurationField
            error={fieldErrors.appointmentDurationMinutes}
            label={t("registerMedic.appointmentDurationMinutes")}
            value={form.appointmentDurationMinutes}
            onChange={(value) => setField("appointmentDurationMinutes", value)}
          />
          <ConsultationFields value={consultation} errors={fieldErrors} onChange={setConsultation} />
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
          {isSubmitting ? t("registerMedic.submitting") : t("common.register")}
        </button>
      </div>

      <div className="text-center text-sm text-slate-500">
        <Link className="font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/patients/new">
          {t("login.registerPatient")}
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
