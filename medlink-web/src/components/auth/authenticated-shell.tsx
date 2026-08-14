"use client";

import { useEffect, useState, type ReactNode } from "react";
import Image from "next/image";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";

import { SessionProvider } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { LocaleSwitcher } from "@/src/components/i18n/locale-switcher";
import { getCurrentUser } from "@/src/lib/api/auth";
import { ApiError } from "@/src/lib/api/http";
import { getAccessToken } from "@/src/lib/auth/access-token";
import { logout } from "@/src/lib/auth/logout";
import type { CurrentUser } from "@/src/types/auth";

function isUnauthorized(error: unknown): boolean {
  return error instanceof ApiError && error.status === 401;
}

export function AuthenticatedShell({ children }: { children: ReactNode }) {
  const { t } = useI18n();
  const router = useRouter();
  const pathname = usePathname();
  const [currentUser, setCurrentUser] = useState<CurrentUser | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    const accessToken = getAccessToken();

    if (!accessToken) {
      router.replace("/login");
      return;
    }

    let isMounted = true;

    async function bootstrapSession() {
      try {
        const user = await getCurrentUser();

        if (!isMounted) {
          return;
        }

        setCurrentUser(user);
        setErrorMessage(null);
      } catch (error) {
        if (!isMounted) {
          return;
        }

        if (isUnauthorized(error)) {
          logout();
          router.replace("/login");
          return;
        }

        setErrorMessage(t("shell.sessionUnavailableDescription"));
      } finally {
        if (isMounted) {
          setIsLoading(false);
        }
      }
    }

    void bootstrapSession();

    return () => {
      isMounted = false;
    };
  }, [pathname, router, t]);

  function handleLogout() {
    logout();
    router.replace("/login");
  }

  const pageCopy = pathname.startsWith("/profile")
    ? {
        title: t("shell.profileTitle"),
        subtitle: t("shell.profileSubtitle"),
      }
    : pathname.startsWith("/schedules")
      ? {
          title: t("shell.schedulesTitle"),
          subtitle: t("shell.schedulesSubtitle"),
        }
    : pathname.startsWith("/prescription-requests/new")
      ? {
          title: t("shell.prescriptionRequestsCreateTitle"),
          subtitle: t("shell.prescriptionRequestsCreateSubtitle"),
        }
      : pathname.startsWith("/prescription-requests/")
        ? {
            title: t("shell.prescriptionRequestsDetailTitle"),
            subtitle: t("shell.prescriptionRequestsDetailSubtitle"),
          }
        : pathname.startsWith("/prescription-requests")
          ? {
              title: t("shell.prescriptionRequestsTitle"),
              subtitle: t("shell.prescriptionRequestsSubtitle"),
            }
      : pathname.startsWith("/appointments/new")
      ? {
          title: t("shell.appointmentsCreateTitle"),
          subtitle: t("shell.appointmentsCreateSubtitle"),
        }
      : pathname.startsWith("/appointments/")
      ? {
          title: t("shell.appointmentDetailTitle"),
          subtitle: t("shell.appointmentDetailSubtitle"),
        }
      : pathname.startsWith("/appointments")
        ? {
            title: t("shell.appointmentsTitle"),
            subtitle: t("shell.appointmentsSubtitle"),
          }
    : pathname.startsWith("/prescriptions/new")
      ? {
          title: t("shell.prescriptionsCreateTitle"),
          subtitle: t("shell.prescriptionsCreateSubtitle"),
        }
      : pathname.startsWith("/patients/")
        ? {
            title: t("shell.patientDetailTitle"),
            subtitle: t("shell.patientDetailSubtitle"),
          }
        : pathname.startsWith("/patients")
          ? {
              title: t("shell.patientsTitle"),
              subtitle: t("shell.patientsSubtitle"),
            }
          : pathname.startsWith("/medics/")
            ? {
                title: t("shell.medicDetailTitle"),
                subtitle: t("shell.medicDetailSubtitle"),
              }
            : pathname.startsWith("/medics")
              ? {
                  title: t("shell.medicsTitle"),
                  subtitle: t("shell.medicsSubtitle"),
                }
      : pathname.startsWith("/exams/new")
        ? {
            title: t("shell.examsCreateTitle"),
            subtitle: t("shell.examsCreateSubtitle"),
          }
        : pathname.startsWith("/exams/") && pathname.endsWith("/upload")
          ? {
              title: t("shell.examsUploadTitle"),
              subtitle: t("shell.examsUploadSubtitle"),
            }
          : pathname.startsWith("/exams/") && pathname.endsWith("/comment")
            ? {
                title: t("shell.examsCommentTitle"),
                subtitle: t("shell.examsCommentSubtitle"),
              }
            : pathname.startsWith("/exams/")
              ? {
                  title: t("shell.examsDetailTitle"),
                  subtitle: t("shell.examsDetailSubtitle"),
                }
      : pathname.startsWith("/prescriptions/")
        ? {
            title: t("shell.prescriptionsDetailTitle"),
            subtitle: t("shell.prescriptionsDetailSubtitle"),
          }
        : pathname.startsWith("/exams")
          ? {
              title: t("shell.examsTitle"),
              subtitle: t("shell.examsSubtitle"),
            }
        : pathname.startsWith("/prescriptions")
          ? {
              title: t("shell.prescriptionsTitle"),
              subtitle: t("shell.prescriptionsSubtitle"),
            }
          : {
              title: t("common.home"),
              subtitle: t("shell.homeSubtitle"),
            };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-stone-100 px-6 py-8 text-stone-900">
        <div className="mx-auto flex w-full max-w-6xl flex-col gap-6">
          <div className="rounded-[24px] border border-stone-200 bg-white px-6 py-4 shadow-[0_12px_40px_rgba(120,94,61,0.08)]">
            <p className="text-sm font-semibold uppercase tracking-[0.24em] text-amber-700">
              {t("common.appName")}
            </p>
            <p className="mt-2 text-sm text-stone-600">{t("shell.rebuildingSession")}</p>
          </div>
        </div>
      </div>
    );
  }

  if (errorMessage) {
    return (
      <div className="min-h-screen bg-stone-100 px-6 py-8 text-stone-900">
        <div className="mx-auto flex w-full max-w-4xl flex-col gap-6">
          <div className="rounded-[24px] border border-red-200 bg-white px-6 py-6 shadow-[0_12px_40px_rgba(120,94,61,0.08)]">
            <p className="text-lg font-semibold text-stone-950">{t("shell.sessionUnavailable")}</p>
            <p className="mt-2 text-sm leading-6 text-stone-600">{errorMessage}</p>
            <button
              className="mt-4 inline-flex h-11 items-center justify-center rounded-full bg-stone-950 px-5 text-sm font-semibold text-white transition hover:bg-stone-800"
              onClick={handleLogout}
              type="button"
            >
              {t("common.backToLogin")}
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <SessionProvider currentUser={currentUser}>
      <div className="min-h-screen bg-[#f5f7fb] text-slate-900">
        <div className="flex min-h-screen">
          <aside className="hidden w-64 shrink-0 border-r border-slate-200 bg-white lg:sticky lg:top-0 lg:flex lg:h-screen lg:flex-col">
            <div className="border-b border-slate-200 px-6 py-6">
              <Link className="flex items-center gap-3" href="/dashboard">
                <Image alt="Medlink logo" className="h-9 w-9" height={36} src="/logo.png" width={36} />
                <span className="text-xl font-semibold text-slate-950">{t("common.appName")}</span>
              </Link>
            </div>

            <nav className="min-h-0 flex-1 space-y-1 overflow-y-auto px-4 py-5">
              <NavLink href="/dashboard" isActive={pathname === "/dashboard"}>
                {t("common.home")}
              </NavLink>
              {currentUser?.role === "MEDIC" ? (
                <NavLink href="/patients" isActive={pathname.startsWith("/patients")}>
                  {t("common.patients")}
                </NavLink>
              ) : null}
              {currentUser?.role === "MEDIC" ? (
                <NavLink href="/schedules" isActive={pathname.startsWith("/schedules")}>
                  {t("common.schedules")}
                </NavLink>
              ) : null}
              {currentUser?.role === "PATIENT" ? (
                <NavLink href="/medics" isActive={pathname.startsWith("/medics")}>
                  {t("common.medics")}
                </NavLink>
              ) : null}
              <NavLink href="/exams" isActive={pathname.startsWith("/exams")}>
                {t("common.exams")}
              </NavLink>
              <NavLink href="/appointments" isActive={pathname.startsWith("/appointments")}>
                {t("common.appointments")}
              </NavLink>
              <NavLink href="/prescription-requests" isActive={pathname.startsWith("/prescription-requests")}>
                {t("common.prescriptionRequests")}
              </NavLink>
              <NavLink href="/prescriptions" isActive={pathname.startsWith("/prescriptions")}>
                {t("common.prescriptions")}
              </NavLink>
            </nav>

            <div className="shrink-0 space-y-1 border-t border-slate-200 px-4 py-4">
              <NavLink href="/profile" isActive={pathname.startsWith("/profile")}>
                {t("common.profile")}
              </NavLink>
              <button
                className="flex w-full items-center gap-3 rounded-lg px-3 py-2.5 text-left text-sm font-medium text-slate-700 transition hover:bg-red-50 hover:text-red-600"
                onClick={handleLogout}
                type="button"
              >
                {t("common.logout")}
              </button>
            </div>
          </aside>

          <div className="flex flex-1 flex-col">
            <header className="border-b border-slate-200 bg-white px-6 py-4 md:px-10">
              <div className="flex items-center justify-between gap-4">
                <div className="min-w-0">
                  <h1 className="text-xl font-semibold text-slate-950 md:text-2xl">{pageCopy.title}</h1>
                  <p className="mt-0.5 text-sm text-slate-500">{pageCopy.subtitle}</p>
                </div>

                <div className="flex items-center gap-3">
                  <LocaleSwitcher />
                  {currentUser ? (
                    <>
                      <div className="hidden text-right sm:block">
                        <p className="text-sm font-medium text-slate-950">
                          {currentUser.firstName} {currentUser.lastName}
                        </p>
                        <p className="text-sm text-slate-500">{currentUser.email}</p>
                      </div>
                      <div className="flex h-10 w-10 items-center justify-center rounded-full bg-[#0d47a1] text-sm font-semibold text-white">
                        {currentUser.firstName.slice(0, 1)}
                      </div>
                    </>
                  ) : null}
                </div>
              </div>
            </header>

            <main className="flex-1 overflow-y-auto p-6 md:p-8">
              <div className="mx-auto w-full max-w-6xl">{children}</div>
            </main>
          </div>
        </div>
      </div>
    </SessionProvider>
  );
}

function NavLink({
  children,
  href,
  isActive,
}: {
  children: ReactNode;
  href: string;
  isActive: boolean;
}) {
  return (
    <Link
      className={`flex items-center gap-2 rounded-lg px-3 py-2 text-sm transition ${
        isActive
          ? "bg-[#0d47a1] text-white"
          : "text-slate-800 hover:bg-[#e8f1ff] hover:text-slate-950"
      }`}
      href={href}
    >
      {children}
    </Link>
  );
}
