import { apiFetch } from "@/src/lib/api/http";
import type { ConsultationPayload } from "@/src/lib/consultation-details";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

export type UpdatePatientPayload = {
  firstName: string;
  lastName: string;
  email: string;
  mobile: string;
  coverageName: string;
  coveragePlan: string;
  affiliateNumber: string;
};

export type UpdateMedicPayload = ConsultationPayload & {
  firstName: string;
  lastName: string;
  email: string;
  mobile: string;
  specialty: string;
  licenseNumber: string;
  name: string;
  address: string;
  city: string;
  postalCode: string;
  country: string;
  appointmentDurationMinutes: number;
};

export function toApiPath(resourceHref: string): string {
  let pathname = resourceHref;
  let search = "";

  if (resourceHref.startsWith("http://") || resourceHref.startsWith("https://")) {
    const url = new URL(resourceHref);
    pathname = url.pathname;
    search = url.search;
  }

  // El backend puede estar montado en la raíz (Jetty: /api/...) o bajo un context path
  // (Tomcat: /paw2025b-09/api/...). Tomamos todo lo que sigue al segmento "/api" para que
  // el path resultante sea agnóstico a dónde esté montado el backend.
  const apiIndex = pathname.indexOf("/api/");
  if (apiIndex !== -1) {
    return `${pathname.slice(apiIndex + "/api".length)}${search}`;
  }

  return pathname.startsWith("/") ? `${pathname}${search}` : `/${pathname}${search}`;
}

export function withCollectionQuery(path: string, query: string, href?: string): string {
  if (!href) {
    return `${path}${query}`;
  }

  const url = new URL(toApiPath(href), "http://localhost");
  for (const [key, value] of new URLSearchParams(query)) {
    if (!url.searchParams.has(key) || key === "page" || key === "pageSize") {
      url.searchParams.set(key, value);
    }
  }
  return `${url.pathname}${url.search}`;
}

export async function getResourceByHref<T>(resourceHref: string): Promise<T> {
  return apiFetch<T>(toApiPath(resourceHref));
}

export async function getCurrentPatient(resourceHref: string): Promise<Patient> {
  return getResourceByHref<Patient>(resourceHref);
}

export async function getCurrentMedic(resourceHref: string): Promise<Medic> {
  return getResourceByHref<Medic>(resourceHref);
}

export async function updateCurrentPatient(resourceHref: string, payload: UpdatePatientPayload): Promise<Patient> {
  return apiFetch<Patient>(toApiPath(resourceHref), {
    method: "PATCH",
    bodyJson: payload,
  });
}

export async function updateCurrentMedic(resourceHref: string, payload: UpdateMedicPayload): Promise<Medic> {
  return apiFetch<Medic>(toApiPath(resourceHref), {
    method: "PATCH",
    bodyJson: payload,
  });
}
