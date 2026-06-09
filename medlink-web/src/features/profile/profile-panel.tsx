"use client";

import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { getCurrentMedic, getCurrentPatient } from "@/src/lib/api/resources";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

export function ProfilePanel() {
  const { t } = useI18n();
  const currentUser = useCurrentUser();
  const [patient, setPatient] = useState<Patient | null>(null);
  const [medic, setMedic] = useState<Medic | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("profilePage.currentResourceError"));
      return;
    }

    let isMounted = true;

    async function loadProfile() {
      try {
        if (currentUser.role === "PATIENT") {
          const nextPatient = await getCurrentPatient(currentUser.links.resource);
          if (!isMounted) {
            return;
          }
          setPatient(nextPatient);
          setMedic(null);
        } else {
          const nextMedic = await getCurrentMedic(currentUser.links.resource);
          if (!isMounted) {
            return;
          }
          setMedic(nextMedic);
          setPatient(null);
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

  if (isLoading) {
    return <ProfileCard title={t("profilePage.loading")}>{t("profilePage.loadingDescription")}</ProfileCard>;
  }

  if (errorMessage) {
    return (
      <ProfileCard title={t("profilePage.unavailable")}>
        <p className="text-sm text-red-600">{errorMessage}</p>
      </ProfileCard>
    );
  }

  if (patient) {
    return (
      <div className="grid gap-6">
        <ProfileCard title={t("profilePage.personal")}>
          <ProfileGrid
            items={[
              [t("profilePage.firstName"), patient.firstName],
              [t("profilePage.lastName"), patient.lastName],
              [t("profilePage.email"), patient.email],
              [t("profilePage.mobile"), patient.mobile],
              [t("profilePage.idNumber"), patient.idNumber],
              [t("profilePage.dateOfBirth"), patient.dateOfBirth],
            ]}
          />
        </ProfileCard>
        <ProfileCard title={t("profilePage.medical")}>
          <ProfileGrid
            items={[
              [t("profilePage.coverageName"), patient.coverageName],
              [t("profilePage.coveragePlan"), patient.coveragePlan],
              [t("profilePage.affiliateNumber"), patient.affiliateNumber],
              [t("profilePage.age"), patient.age ? String(patient.age) : "-"],
            ]}
          />
        </ProfileCard>
      </div>
    );
  }

  if (medic) {
    return (
      <div className="grid gap-6">
        <ProfileCard title={t("profilePage.personal")}>
          <ProfileGrid
            items={[
              [t("profilePage.firstName"), medic.firstName],
              [t("profilePage.lastName"), medic.lastName],
              [t("profilePage.email"), medic.email],
              [t("profilePage.specialty"), medic.specialty],
              [t("profilePage.licenseNumber"), medic.licenseNumber],
            ]}
          />
        </ProfileCard>
        <ProfileCard title={t("profilePage.professional")}>
          <ProfileGrid
            items={[
              [t("profilePage.officeName"), medic.name || "-"],
              [t("profilePage.address"), medic.address],
              [t("profilePage.city"), medic.city],
              [t("profilePage.postalCode"), medic.postalCode],
              [t("profilePage.country"), medic.country],
              [
                t("profilePage.appointmentDuration"),
                medic.appointmentDurationMinutes
                  ? t("profilePage.minutes", { count: medic.appointmentDurationMinutes })
                  : "-",
              ],
            ]}
          />
        </ProfileCard>
      </div>
    );
  }

  return <ProfileCard title={t("profilePage.empty")}>{t("profilePage.emptyDescription")}</ProfileCard>;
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

function ProfileGrid({ items }: { items: Array<[string, string]> }) {
  return (
    <div className="grid gap-4 md:grid-cols-2">
      {items.map(([label, value]) => (
        <div key={label} className="rounded-xl border border-slate-200 bg-slate-50 px-4 py-3">
          <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">
            {label}
          </p>
          <p className="mt-2 text-sm text-slate-900">{value}</p>
        </div>
      ))}
    </div>
  );
}
