"use client";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";

export default function DashboardPage() {
  const { t } = useI18n();
  const currentUser = useCurrentUser();

  return (
    <div className="grid gap-6">
      <section className="rounded-2xl border border-slate-200 bg-white px-8 py-10 shadow-sm">
        <h2 className="text-3xl font-semibold tracking-tight text-slate-950">
          {t("dashboard.welcome", { name: currentUser?.firstName ?? "usuario" })}
        </h2>
        <p className="mt-4 max-w-2xl text-sm leading-7 text-slate-600">
          {t("dashboard.description")}
        </p>
      </section>

      <div className="grid gap-6 md:grid-cols-3">
        <StatCard
          label={currentUser?.role === "MEDIC" ? t("dashboard.patientCount") : t("dashboard.medicCount")}
          value="--"
          description={t("dashboard.notConnected")}
        />
        <StatCard label={t("dashboard.pendingExams")} value="--" description={t("dashboard.nextVertical")} />
        <StatCard
          label={t("dashboard.pendingAppointments")}
          value="--"
          description={t("dashboard.nextVertical")}
        />
      </div>
    </div>
  );
}

function StatCard({
  description,
  label,
  value,
}: {
  description: string;
  label: string;
  value: string;
}) {
  return (
    <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{label}</p>
      <p className="mt-4 text-3xl font-semibold text-slate-950">{value}</p>
      <p className="mt-2 text-sm text-slate-500">{description}</p>
    </section>
  );
}
