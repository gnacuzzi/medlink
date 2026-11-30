"use client";

import { useEffect, useState, type FormEvent } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { AppointmentDurationField } from "@/src/components/forms/appointment-duration-field";
import { ConsultationFields } from "@/src/components/forms/consultation-fields";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import {
  getCurrentMedic,
  getCurrentPatient,
  updateCurrentMedic,
  updateCurrentPatient,
  type UpdateMedicPayload,
  type UpdatePatientPayload,
} from "@/src/lib/api/resources";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { useSubmission } from "@/src/lib/hooks/use-submission";
import { parseConsultationForm, type ConsultationForm } from "@/src/lib/consultation-details";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

type PatientFormState = UpdatePatientPayload;
type MedicFormState = UpdateMedicPayload;

const PATIENT_FIELD_ORDER: Array<keyof PatientFormState> = [
  "firstName",
  "lastName",
  "email",
  "mobile",
  "coverageName",
  "coveragePlan",
  "affiliateNumber",
];

const MEDIC_FIELD_ORDER: Array<keyof MedicFormState> = [
  "firstName",
  "lastName",
  "email",
  "mobile",
  "specialty",
  "licenseNumber",
  "name",
  "address",
  "city",
  "postalCode",
  "country",
  "appointmentDurationMinutes",
  "appointmentPrice",
  "acceptedCoverageNames",
];

function consultationForm(medic: Medic): ConsultationForm {
  return {
    price: Number(medic.appointmentPrice) > 0 ? String(medic.appointmentPrice) : "",
    coverages: medic.acceptedCoverageNames?.join("\n") ?? "",
  };
}

export function ProfilePanel() {
  const { t } = useI18n();
  const currentUser = useCurrentUser();
  const [patient, setPatient] = useState<Patient | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [patientForm, setPatientForm] = useState<PatientFormState | null>(null);
  const [medicForm, setMedicForm] = useState<MedicFormState | null>(null);
  const [consultation, setConsultation] = useState<ConsultationForm>({ price: "", coverages: "" });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const { isSubmitting, startSubmission, finishSubmission } = useSubmission();

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("profilePage.currentResourceError"));
      return;
    }

    const resourceHref = currentUser.links.resource;
    let isMounted = true;

    async function loadProfile() {
      try {
        if (currentUser?.role === "PATIENT") {
          const nextPatient = await getCurrentPatient(resourceHref);
          if (!isMounted) {
            return;
          }
          setPatient(nextPatient);
          setPatientForm({
            firstName: nextPatient.firstName,
            lastName: nextPatient.lastName,
            email: nextPatient.email,
            mobile: nextPatient.mobile,
            coverageName: nextPatient.coverageName,
            coveragePlan: nextPatient.coveragePlan,
            affiliateNumber: nextPatient.affiliateNumber,
          });
          setMedic(null);
          setMedicForm(null);
        } else {
          const nextMedic = await getCurrentMedic(resourceHref);
          if (!isMounted) {
            return;
          }
          setMedic(nextMedic);
          setConsultation(consultationForm(nextMedic));
          setMedicForm({
            firstName: nextMedic.firstName,
            lastName: nextMedic.lastName,
            email: nextMedic.email,
            mobile: nextMedic.mobile,
            specialty: nextMedic.specialty,
            licenseNumber: nextMedic.licenseNumber,
            name: nextMedic.name ?? "",
            address: nextMedic.address,
            city: nextMedic.city,
            postalCode: nextMedic.postalCode,
            country: nextMedic.country,
            appointmentDurationMinutes: nextMedic.appointmentDurationMinutes ?? 30,
          });
          setPatient(null);
          setPatientForm(null);
        }
        setErrorMessage(null);
      } catch {
        if (!isMounted) {
          return;
        }
        setErrorMessage(t("profilePage.unavailableDescription"));
      } finally {
        if (isMounted) {
          setIsLoading(false);
        }
      }
    }

    void loadProfile();

    return () => {
      isMounted = false;
    };
  }, [currentUser, t]);

  function clearMessages() {
    setErrorMessage(null);
    setSuccessMessage(null);
    setFieldErrors({});
  }

  function focusField(fieldName: string) {
    if (typeof document === "undefined") {
      return;
    }

    const input = document.querySelector<HTMLElement>(`[name="${fieldName}"]`);
    if (!input) {
      return;
    }

    input.scrollIntoView({ behavior: "smooth", block: "center" });
    input.focus();
  }

  function applyValidationErrors(
    nextFieldErrors: Record<string, string>,
    fieldOrder: readonly string[],
  ) {
    const { form, ...inputErrors } = nextFieldErrors;
    setFieldErrors(inputErrors);
    if (form) {
      setErrorMessage(form);
    }

    const firstInvalidField =
      fieldOrder.find((fieldName) => inputErrors[fieldName]) ?? Object.keys(inputErrors)[0];

    if (firstInvalidField) {
      focusField(firstInvalidField);
      return;
    }

    if (!form) setErrorMessage(t("profilePage.validationError"));
  }

  async function handlePatientSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!currentUser?.links.resource || !patientForm) {
      return;
    }

    clearMessages();
    if (!startSubmission()) return;

    try {
      const updated = await updateCurrentPatient(currentUser.links.resource, patientForm, patient?.etag);
      setPatient(updated);
      setPatientForm({
        firstName: updated.firstName,
        lastName: updated.lastName,
        email: updated.email,
        mobile: updated.mobile,
        coverageName: updated.coverageName,
        coveragePlan: updated.coveragePlan,
        affiliateNumber: updated.affiliateNumber,
      });
      setSuccessMessage(t("profilePage.saveSuccess"));
    } catch (error) {
      const nextFieldErrors = translateApiFieldErrors(getApiFieldErrors(error), t);
      if (Object.keys(nextFieldErrors).length > 0) {
        applyValidationErrors(nextFieldErrors, PATIENT_FIELD_ORDER);
      } else {
        setErrorMessage(getApiFormMessage(error, t, "profilePage.saveError"));
      }
    } finally {
      finishSubmission();
    }
  }

  async function handleMedicSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!currentUser?.links.resource || !medicForm) {
      return;
    }

    clearMessages();
    const details = parseConsultationForm(consultation);
    if (details.invalidPrice || details.invalidCoverages) {
      applyValidationErrors({
        ...(details.invalidPrice ? { appointmentPrice: t("consultation.invalidPrice") } : {}),
        ...(details.invalidCoverages ? { acceptedCoverageNames: t("consultation.invalidCoverages") } : {}),
      }, MEDIC_FIELD_ORDER);
      return;
    }
    if (!startSubmission()) return;

    try {
      const updated = await updateCurrentMedic(currentUser.links.resource, {
        ...medicForm,
        appointmentPrice: details.price ?? 0,
        acceptedCoverageNames: details.names,
      }, medic?.etag);
      setMedic(updated);
      setConsultation(consultationForm(updated));
      setMedicForm({
        firstName: updated.firstName,
        lastName: updated.lastName,
        email: updated.email,
        mobile: updated.mobile,
        specialty: updated.specialty,
        licenseNumber: updated.licenseNumber,
        name: updated.name ?? "",
        address: updated.address,
        city: updated.city,
        postalCode: updated.postalCode,
        country: updated.country,
        appointmentDurationMinutes: updated.appointmentDurationMinutes ?? 30,
      });
      setSuccessMessage(t("profilePage.saveSuccess"));
    } catch (error) {
      const nextFieldErrors = translateApiFieldErrors(getApiFieldErrors(error), t);
      if (Object.keys(nextFieldErrors).length > 0) {
        applyValidationErrors(nextFieldErrors, MEDIC_FIELD_ORDER);
      } else {
        setErrorMessage(getApiFormMessage(error, t, "profilePage.saveError"));
      }
    } finally {
      finishSubmission();
    }
  }

  if (isLoading) {
    return <ProfileCard title={t("profilePage.loading")}>{t("profilePage.loadingDescription")}</ProfileCard>;
  }

  if (errorMessage && !patientForm && !medicForm) {
    return (
      <ProfileCard title={t("profilePage.unavailable")}>
        <p className="text-sm text-red-600">{errorMessage}</p>
      </ProfileCard>
    );
  }

  if (patient && patientForm) {
    return (
      <form className="grid gap-6" onSubmit={handlePatientSubmit}>
        <FeedbackBanner errorMessage={errorMessage} successMessage={successMessage} />
        <ProfileCard title={t("profilePage.personal")}>
          <div className="mb-5 grid gap-4 md:grid-cols-2">
            <ReadOnlyField label={t("profilePage.idNumber")} value={patient.idNumber} />
            <ReadOnlyField label={t("profilePage.dateOfBirth")} value={patient.dateOfBirth} />
          </div>
          <div className="grid gap-4 md:grid-cols-2">
            <InputField fieldName="firstName" label={t("profilePage.firstName")} value={patientForm.firstName} error={fieldErrors.firstName} onChange={(value) => setPatientForm((current) => current ? { ...current, firstName: value } : current)} />
            <InputField fieldName="lastName" label={t("profilePage.lastName")} value={patientForm.lastName} error={fieldErrors.lastName} onChange={(value) => setPatientForm((current) => current ? { ...current, lastName: value } : current)} />
            <InputField fieldName="email" label={t("profilePage.email")} type="email" value={patientForm.email} error={fieldErrors.email} onChange={(value) => setPatientForm((current) => current ? { ...current, email: value } : current)} />
            <InputField fieldName="mobile" label={t("profilePage.mobile")} value={patientForm.mobile} error={fieldErrors.mobile} onChange={(value) => setPatientForm((current) => current ? { ...current, mobile: value } : current)} />
          </div>
        </ProfileCard>
        <ProfileCard title={t("profilePage.medical")}>
          <div className="mb-5 grid gap-4 md:grid-cols-2">
            <ReadOnlyField label={t("profilePage.age")} value={patient.age ? String(patient.age) : "-"} />
            <ReadOnlyField label={t("profilePage.readOnly")} value={t("profilePage.idNumber")} />
          </div>
          <div className="grid gap-4 md:grid-cols-2">
            <InputField fieldName="coverageName" label={t("profilePage.coverageName")} value={patientForm.coverageName} error={fieldErrors.coverageName} onChange={(value) => setPatientForm((current) => current ? { ...current, coverageName: value } : current)} />
            <InputField fieldName="coveragePlan" label={t("profilePage.coveragePlan")} value={patientForm.coveragePlan} error={fieldErrors.coveragePlan} onChange={(value) => setPatientForm((current) => current ? { ...current, coveragePlan: value } : current)} />
            <InputField fieldName="affiliateNumber" label={t("profilePage.affiliateNumber")} value={patientForm.affiliateNumber} error={fieldErrors.affiliateNumber} onChange={(value) => setPatientForm((current) => current ? { ...current, affiliateNumber: value } : current)} />
          </div>
        </ProfileCard>
        <FormActions isSubmitting={isSubmitting} label={t("common.save")} savingLabel={t("profilePage.saving")} />
      </form>
    );
  }

  if (medic && medicForm) {
    return (
      <form className="grid gap-6" onSubmit={handleMedicSubmit}>
        <FeedbackBanner errorMessage={errorMessage} successMessage={successMessage} />
        <ProfileCard title={t("profilePage.personal")}>
          <div className="grid gap-4 md:grid-cols-2">
            <InputField fieldName="firstName" label={t("profilePage.firstName")} value={medicForm.firstName} error={fieldErrors.firstName} onChange={(value) => setMedicForm((current) => current ? { ...current, firstName: value } : current)} />
            <InputField fieldName="lastName" label={t("profilePage.lastName")} value={medicForm.lastName} error={fieldErrors.lastName} onChange={(value) => setMedicForm((current) => current ? { ...current, lastName: value } : current)} />
            <InputField fieldName="email" label={t("profilePage.email")} type="email" value={medicForm.email} error={fieldErrors.email} onChange={(value) => setMedicForm((current) => current ? { ...current, email: value } : current)} />
            <InputField fieldName="mobile" label={t("profilePage.mobile")} value={medicForm.mobile} error={fieldErrors.mobile} onChange={(value) => setMedicForm((current) => current ? { ...current, mobile: value } : current)} />
            <InputField fieldName="specialty" label={t("profilePage.specialty")} value={medicForm.specialty} error={fieldErrors.specialty} onChange={(value) => setMedicForm((current) => current ? { ...current, specialty: value } : current)} />
            <InputField fieldName="licenseNumber" label={t("profilePage.licenseNumber")} value={medicForm.licenseNumber} error={fieldErrors.licenseNumber} onChange={(value) => setMedicForm((current) => current ? { ...current, licenseNumber: value } : current)} />
          </div>
        </ProfileCard>
        <ProfileCard title={t("profilePage.professional")}>
          <div className="grid gap-4 md:grid-cols-2">
            <InputField fieldName="name" label={t("profilePage.officeName")} placeholder={t("profilePage.officeNamePlaceholder")} value={medicForm.name} error={fieldErrors.name} onChange={(value) => setMedicForm((current) => current ? { ...current, name: value } : current)} />
            <InputField fieldName="address" label={t("profilePage.address")} value={medicForm.address} error={fieldErrors.address} onChange={(value) => setMedicForm((current) => current ? { ...current, address: value } : current)} />
            <InputField fieldName="city" label={t("profilePage.city")} value={medicForm.city} error={fieldErrors.city} onChange={(value) => setMedicForm((current) => current ? { ...current, city: value } : current)} />
            <InputField fieldName="postalCode" label={t("profilePage.postalCode")} value={medicForm.postalCode} error={fieldErrors.postalCode} onChange={(value) => setMedicForm((current) => current ? { ...current, postalCode: value } : current)} />
            <InputField fieldName="country" label={t("profilePage.country")} value={medicForm.country} error={fieldErrors.country} onChange={(value) => setMedicForm((current) => current ? { ...current, country: value } : current)} />
            <AppointmentDurationField label={t("profilePage.appointmentDuration")} value={String(medicForm.appointmentDurationMinutes)} error={fieldErrors.appointmentDurationMinutes} onChange={(value) => setMedicForm((current) => current ? { ...current, appointmentDurationMinutes: Number.parseInt(value || "0", 10) } : current)} />
            <ConsultationFields value={consultation} errors={fieldErrors} onChange={setConsultation} />
          </div>
        </ProfileCard>
        <FormActions isSubmitting={isSubmitting} label={t("common.save")} savingLabel={t("profilePage.saving")} />
      </form>
    );
  }

  return <ProfileCard title={t("profilePage.empty")}>{t("profilePage.emptyDescription")}</ProfileCard>;
}

function FeedbackBanner({
  errorMessage,
  successMessage,
}: {
  errorMessage: string | null;
  successMessage: string | null;
}) {
  if (errorMessage) {
    return (
      <div className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
        {errorMessage}
      </div>
    );
  }

  if (successMessage) {
    return (
      <div className="rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-700">
        {successMessage}
      </div>
    );
  }

  return null;
}

function ProfileCard({
  children,
  title,
}: {
  children: React.ReactNode;
  title: string;
}) {
  return (
    <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h2 className="text-lg font-semibold text-slate-950">{title}</h2>
      <div className="mt-5">{children}</div>
    </section>
  );
}

function ReadOnlyField({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-xl border border-slate-200 bg-slate-50 px-4 py-3">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{label}</p>
      <p className="mt-2 text-sm text-slate-900">{value}</p>
    </div>
  );
}

function InputField({
  error,
  fieldName,
  label,
  max,
  min,
  onChange,
  placeholder,
  type = "text",
  value,
}: {
  error?: string;
  fieldName: string;
  label: string;
  max?: number;
  min?: number;
  onChange: (value: string) => void;
  placeholder?: string;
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
        aria-invalid={error ? "true" : "false"}
        max={max}
        min={min}
        name={fieldName}
        onChange={(event) => onChange(event.target.value)}
        placeholder={placeholder}
        type={type}
        value={value}
      />
      {error ? <span className="text-xs text-red-600">{error}</span> : null}
    </label>
  );
}

function FormActions({
  isSubmitting,
  label,
  savingLabel,
}: {
  isSubmitting: boolean;
  label: string;
  savingLabel: string;
}) {
  return (
    <div className="flex justify-end">
      <button
        className="inline-flex rounded-xl bg-[#0d47a1] px-6 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60"
        disabled={isSubmitting}
        type="submit"
      >
        {isSubmitting ? savingLabel : label}
      </button>
    </div>
  );
}
