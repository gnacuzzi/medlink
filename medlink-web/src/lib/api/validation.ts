import { ApiError } from "@/src/lib/api/http";

export type ApiFieldErrors = Record<string, string>;

type ApiErrorPayload = {
  detail?: string;
  fieldErrors?: Record<string, string>;
};

export function getApiFieldErrors(error: unknown): ApiFieldErrors {
  if (!(error instanceof ApiError) || typeof error.payload !== "object" || error.payload === null) {
    return {};
  }

  const payload = error.payload as ApiErrorPayload;
  return payload.fieldErrors ?? {};
}

export function getApiDetail(error: unknown): string | null {
  if (!(error instanceof ApiError) || typeof error.payload !== "object" || error.payload === null) {
    return null;
  }

  const payload = error.payload as ApiErrorPayload;
  return payload.detail ?? null;
}
