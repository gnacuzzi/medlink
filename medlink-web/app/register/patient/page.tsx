"use client";

import { RegisterPatientForm } from "@/src/components/auth/register-patient-form";
import { LocaleSwitcher } from "@/src/components/i18n/locale-switcher";
import { useI18n } from "@/src/components/i18n/i18n-provider";

export default function RegisterPatientPage() {
  const { t } = useI18n();

  return (
    <main className="min-h-screen bg-[#f5f7fb] px-4 py-8 text-slate-950">
      <div className="mx-auto max-w-4xl">
        <div className="mb-8 flex items-start justify-between gap-4">
          <div className="text-left">
            <h1 className="text-2xl font-bold text-slate-950">{t("registerPatient.title")}</h1>
            <p className="mt-2 text-sm text-slate-500">{t("registerPatient.subtitle")}</p>
          </div>
          <LocaleSwitcher />
        </div>
        <RegisterPatientForm />
      </div>
    </main>
  );
}
