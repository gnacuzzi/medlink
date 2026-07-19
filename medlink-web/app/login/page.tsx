"use client";

import { Suspense } from "react";
import { useSearchParams } from "next/navigation";

import { LoginForm } from "@/src/components/auth/login-form";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { LocaleSwitcher } from "@/src/components/i18n/locale-switcher";

function LoginPageContent() {
  const { t } = useI18n();
  const searchParams = useSearchParams();
  const registrationMessage =
    searchParams.get("registered") === "patient" || searchParams.get("registered") === "medic"
      ? t("login.registrationSuccess")
      : null;

  return (
    <main className="min-h-screen bg-[#f5f7fb] px-4 py-12 text-slate-950 sm:px-6 lg:px-8">
      <div className="flex min-h-[calc(100vh-6rem)] items-center justify-center">
        <div className="w-full max-w-md space-y-6">
          <div className="flex items-start justify-between gap-3 text-left">
            <div>
              <p className="text-2xl font-bold text-slate-950">{t("login.title")}</p>
              <p className="mt-2 text-sm text-slate-500">{t("login.subtitle")}</p>
            </div>
            <LocaleSwitcher />
          </div>

          <section className="rounded-[22px] border border-slate-200 bg-white p-8 shadow-[0_24px_60px_rgba(13,71,161,0.08)]">
            {registrationMessage ? (
              <div className="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-700">
                {registrationMessage}
              </div>
            ) : null}
            <LoginForm />
          </section>
        </div>
      </div>
    </main>
  );
}

export default function LoginPage() {
  return (
    <Suspense>
      <LoginPageContent />
    </Suspense>
  );
}
