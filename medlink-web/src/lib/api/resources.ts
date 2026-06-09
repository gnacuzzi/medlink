import { apiFetch } from "@/src/lib/api/http";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

function toApiPath(resourceHref: string): string {
  if (resourceHref.startsWith("/api/")) {
    return resourceHref.slice("/api".length);
  }

  if (resourceHref.startsWith("http://") || resourceHref.startsWith("https://")) {
    const url = new URL(resourceHref);

    if (url.pathname.startsWith("/api/")) {
      return `${url.pathname.slice("/api".length)}${url.search}`;
    }

    return `${url.pathname}${url.search}`;
  }

  return resourceHref.startsWith("/") ? resourceHref : `/${resourceHref}`;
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

