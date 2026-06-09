import { apiFetch } from "@/src/lib/api/http";
import type { CreateMedicPayload, CreatePatientPayload } from "@/src/types/registration";

export async function registerPatient(payload: CreatePatientPayload) {
  return apiFetch("/patients", {
    method: "POST",
    auth: false,
    bodyJson: payload,
  });
}

export async function registerMedic(payload: CreateMedicPayload) {
  return apiFetch("/medics", {
    method: "POST",
    auth: false,
    bodyJson: payload,
  });
}

