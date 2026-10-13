"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";

import { useI18n } from "@/src/components/i18n/i18n-provider";
import { confirmPasswordReset, requestPasswordReset } from "@/src/lib/api/auth";
import { ApiError } from "@/src/lib/api/http";
import { getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";
import { clearRefreshToken, setAccessToken, setRefreshToken } from "@/src/lib/auth/access-token";

const inputClass = "w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm text-slate-950 outline-none transition focus:border-[#0d47a1] focus:ring-2 focus:ring-[#0d47a1]/15";
const buttonClass = "inline-flex w-full items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-3 text-sm font-medium text-white transition hover:bg-[#1565c0] disabled:cursor-not-allowed disabled:opacity-60";

export function PasswordResetRequestForm() {
  const { t } = useI18n();
  const [email, setEmail] = useState("");
  const [fieldError, setFieldError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFieldError(null);
    setMessage(null);
    setIsSubmitting(true);
    try {
      await requestPasswordReset(email.trim());
      setMessage(t("passwordReset.requestSuccess"));
    } catch (error) {
      const fields = translateApiFieldErrors(getApiFieldErrors(error), t);
      setFieldError(fields.email ?? null);
      if (!fields.email) setMessage(getApiFormMessage(error, t, "passwordReset.requestError"));
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <form className="space-y-5" onSubmit={handleSubmit}>
      <label className="flex flex-col gap-2">
        <span className="text-sm font-medium text-slate-900">{t("passwordReset.email")}</span>
        <input
          autoComplete="email"
          className={inputClass}
          name="email"
          onChange={(event) => setEmail(event.target.value)}
          type="email"
          value={email}
        />
        {fieldError ? <span className="text-xs text-red-600">{fieldError}</span> : null}
      </label>
      {message ? <p className="text-sm text-slate-600" role="status">{message}</p> : null}
      <button className={buttonClass} disabled={isSubmitting} type="submit">
        {isSubmitting ? t("passwordReset.sending") : t("passwordReset.send")}
      </button>
      <Link className="block text-center text-sm font-medium text-[#0d47a1]" href="/login">
        {t("common.backToLogin")}
      </Link>
    </form>
  );
}

export function PasswordResetConfirmationForm({ token }: { token: string }) {
  const { t } = useI18n();
  const router = useRouter();
  const [password, setPassword] = useState("");
  const [repeatPassword, setRepeatPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    if (password !== repeatPassword) {
      setError(t("validation.passwordMismatch"));
      return;
    }
    if (!token) {
      setError(t("passwordReset.invalidToken"));
      return;
    }
    setIsSubmitting(true);
    try {
      const session = await confirmPasswordReset(token, password, repeatPassword);
      if (session?.accessToken) {
        setAccessToken(session.accessToken);
        if (session.refreshToken) setRefreshToken(session.refreshToken);
        else clearRefreshToken();
        router.replace("/dashboard");
      } else {
        router.replace("/login?reset=success");
      }
    } catch (caught) {
      if (caught instanceof ApiError && caught.status === 400) {
        setError(t("passwordReset.invalidToken"));
      } else {
        const fields = translateApiFieldErrors(getApiFieldErrors(caught), t);
        setError(fields.repeatPassword ?? getApiFormMessage(caught, t, "passwordReset.confirmError"));
      }
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <form className="space-y-5" onSubmit={handleSubmit}>
      <label className="flex flex-col gap-2">
        <span className="text-sm font-medium text-slate-900">{t("passwordReset.newPassword")}</span>
        <input autoComplete="new-password" className={inputClass} name="password" onChange={(event) => setPassword(event.target.value)} required type="password" value={password} />
      </label>
      <label className="flex flex-col gap-2">
        <span className="text-sm font-medium text-slate-900">{t("passwordReset.repeatPassword")}</span>
        <input autoComplete="new-password" className={inputClass} name="repeatPassword" onChange={(event) => setRepeatPassword(event.target.value)} required type="password" value={repeatPassword} />
      </label>
      {error ? <p className="text-sm text-red-600" role="alert">{error}</p> : null}
      <button className={buttonClass} disabled={isSubmitting} type="submit">
        {isSubmitting ? t("passwordReset.confirming") : t("passwordReset.confirm")}
      </button>
      <Link className="block text-center text-sm font-medium text-[#0d47a1]" href="/forgot-password">
        {t("passwordReset.requestAnother")}
      </Link>
    </form>
  );
}
