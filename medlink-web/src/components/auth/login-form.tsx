"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";

import { useI18n } from "@/src/components/i18n/i18n-provider";
import { login } from "@/src/lib/api/auth";
import { ApiError } from "@/src/lib/api/http";
import { clearAccessToken, setAccessToken } from "@/src/lib/auth/access-token";

function getErrorMessage(error: unknown, t: (key: string) => string): string {
  if (error instanceof ApiError && error.status === 401) {
    return t("login.invalidCredentials");
  }

  return t("login.genericError");
}

export function LoginForm() {
  const { t } = useI18n();
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    clearAccessToken();
  }, []);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErrorMessage(null);
    setIsSubmitting(true);

    const formData = new FormData(event.currentTarget);
    const submittedEmail = String(formData.get("email") ?? "").trim();
    const submittedPassword = String(formData.get("password") ?? "");

    try {
      const response = await login({
        email: submittedEmail,
        password: submittedPassword,
      });

      setAccessToken(response.accessToken);
      router.replace("/dashboard");
      router.refresh();
    } catch (error) {
      setErrorMessage(getErrorMessage(error, t));
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="space-y-6">
      <form className="space-y-6" onSubmit={handleSubmit}>
        <label className="flex flex-col gap-2">
          <span className="text-sm font-medium text-slate-900">{t("login.email")}</span>
          <input
            autoComplete="email"
            className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
            name="email"
            onChange={(event) => setEmail(event.target.value)}
            placeholder={t("login.emailPlaceholder")}
            required
            type="email"
            value={email}
          />
        </label>

        <label className="flex flex-col gap-2">
          <span className="text-sm font-medium text-slate-900">{t("login.password")}</span>
          <input
            autoComplete="current-password"
            className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15"
            name="password"
            onChange={(event) => setPassword(event.target.value)}
            placeholder={t("login.passwordPlaceholder")}
            required
            type="password"
            value={password}
          />
        </label>

        <div className="flex items-center justify-end">
          <Link
            className="text-sm font-medium text-[#0d47a1] transition hover:text-[#1565c0]"
            href="http://localhost:8080/request-new-password"
          >
            {t("login.forgotPassword")}
          </Link>
        </div>

        {errorMessage ? (
          <p className="text-center text-xs text-red-600">{errorMessage}</p>
        ) : null}

        <button
          className="inline-flex w-full items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-3 text-sm font-medium text-white transition hover:bg-[#1565c0] focus:outline-none focus:ring-2 focus:ring-[#0d47a1] focus:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-60"
          disabled={isSubmitting}
          type="submit"
        >
          {isSubmitting ? t("login.submitting") : t("login.submit")}
        </button>
      </form>

      <div className="space-y-3 text-center">
        <p className="text-sm text-slate-500">{t("login.noAccount")}</p>
        <div className="space-y-2">
          <Link
            className="block w-full rounded-xl border border-[#0d47a1] px-4 py-2 text-sm font-medium text-[#0d47a1] transition hover:bg-[#0d47a1] hover:text-white"
            href="/medics/new"
          >
            {t("login.registerMedic")}
          </Link>
          <Link
            className="block w-full rounded-xl border border-[#0d47a1] px-4 py-2 text-sm font-medium text-[#0d47a1] transition hover:bg-[#0d47a1] hover:text-white"
            href="/patients/new"
          >
            {t("login.registerPatient")}
          </Link>
        </div>
      </div>
    </div>
  );
}
