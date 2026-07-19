import { describe, expect, it } from "vitest";

import { ApiError } from "@/src/lib/api/http";
import { getApiDetail, getApiFieldErrors } from "@/src/lib/api/validation";

describe("getApiFieldErrors", () => {
  it("parsea el formato RFC 7807 con errors como array de {field, message}", () => {
    const error = new ApiError("fail", 422, {
      type: "about:blank",
      title: "Unprocessable Content",
      status: 422,
      detail: "Validation failed.",
      errors: [
        { field: "email", message: "Email is required" },
        { field: "password", message: "Password is required" },
      ],
    });

    expect(getApiFieldErrors(error)).toEqual({
      email: "Email is required",
      password: "Password is required",
    });
  });

  it("parsea el formato legacy fieldErrors {entry: [{key, value}]}", () => {
    const error = new ApiError("fail", 422, {
      fieldErrors: { entry: [{ key: "weekday", value: "Weekday is invalid" }] },
    });

    expect(getApiFieldErrors(error)).toEqual({ weekday: "Weekday is invalid" });
  });

  it("devuelve objeto vacío para errores sin payload estructurado", () => {
    expect(getApiFieldErrors(new ApiError("fail", 500, "boom"))).toEqual({});
    expect(getApiFieldErrors(new Error("x"))).toEqual({});
    expect(getApiFieldErrors(null)).toEqual({});
  });
});

describe("getApiDetail", () => {
  it("extrae el detail del problem body", () => {
    const error = new ApiError("fail", 409, { detail: "Schedule overlaps" });
    expect(getApiDetail(error)).toBe("Schedule overlaps");
  });

  it("devuelve null si no hay detail", () => {
    expect(getApiDetail(new ApiError("fail", 500, {}))).toBeNull();
    expect(getApiDetail(new Error("x"))).toBeNull();
  });
});
