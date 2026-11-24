"use client";

import { RegisterPatientForm } from "@/src/components/auth/register-patient-form";
import { useI18n } from "@/src/components/i18n/i18n-provider";

export default function NewPatientPage() {
  const { t } = useI18n();

  return (
    <main className="min-h-screen bg-[#f5f7fb] px-4 py-8 text-slate-950">
      <div className="mx-auto max-w-4xl">
        <div className="mb-8 text-left">
          <div className="text-left">
            <h1 className="text-2xl font-bold text-slate-950">{t("registerPatient.title")}</h1>
            <p className="mt-2 text-sm text-slate-500">{t("registerPatient.subtitle")}</p>
          </div>
        </div>
        <RegisterPatientForm />
      </div>
    </main>
  );
}
