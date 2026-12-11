"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";

import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getAccessToken } from "@/src/lib/auth/access-token";

export default function Home() {
  const router = useRouter();
  const { t } = useI18n();

  useEffect(() => {
    const accessToken = getAccessToken();
    router.replace(accessToken ? "/dashboard" : "/login");
  }, [router]);

  return (
    <main className="min-h-screen bg-[linear-gradient(180deg,#f7f3eb_0%,#fffdfa_45%,#ffffff_100%)] px-6 py-16 text-stone-900">
      <div className="mx-auto flex w-full max-w-3xl flex-col gap-6 rounded-[28px] border border-stone-200 bg-white/90 px-8 py-10 shadow-[0_24px_80px_rgba(120,94,61,0.08)] backdrop-blur">
        <p className="text-sm font-semibold uppercase tracking-[0.24em] text-amber-700">
          {t("common.appName")}
        </p>
        <h1 className="text-3xl font-semibold tracking-tight text-stone-950">
          {t("home.redirecting")}
        </h1>
        <p className="text-sm leading-6 text-stone-600">
          {t("home.redirectingDescription")}
        </p>
      </div>
    </main>
  );
}
