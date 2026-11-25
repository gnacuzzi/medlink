"use client";

import Image from "next/image";
import logo from "@/public/logo.png";
import { Suspense } from "react";
import { useSearchParams } from "next/navigation";

import { PasswordResetConfirmationForm } from "@/src/components/auth/password-reset-forms";
import { useI18n } from "@/src/components/i18n/i18n-provider";

function ResetPasswordContent() {
  const { t } = useI18n();
  const token = useSearchParams().get("token") ?? "";
  return (
    <main className="min-h-screen bg-[#f5f7fb] px-4 py-12 text-slate-950">
      <div className="mx-auto flex min-h-[calc(100vh-6rem)] max-w-md items-center">
        <div className="w-full space-y-6">
          <header className="text-center">
            <Image alt="" className="mx-auto h-20 w-auto" height={80} priority src={logo} width={87} />
            <h1 className="mt-4 text-3xl font-bold">{t("passwordReset.confirmTitle")}</h1>
            <p className="mt-2 text-sm text-slate-500">{t("passwordReset.confirmDescription")}</p>
          </header>
          <section className="rounded-[22px] border border-slate-200 bg-white p-8 shadow-[0_24px_60px_rgba(13,71,161,0.08)]">
            <PasswordResetConfirmationForm token={token} />
          </section>
        </div>
      </div>
    </main>
  );
}

export default function ResetPasswordPage() {
  return <Suspense><ResetPasswordContent /></Suspense>;
}
