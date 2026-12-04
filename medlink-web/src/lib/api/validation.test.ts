import { describe, expect, it } from "vitest";

import { ApiError } from "@/src/lib/api/http";
import { getApiDetail, getApiFieldErrors, getApiFormMessage, translateApiFieldErrors } from "@/src/lib/api/validation";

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

  it("conserva varios errores del mismo campo para mostrarlos juntos", () => {
    const error = new ApiError("fail", 422, { errors: [
      { field: "mobile", message: "Mobile is required" },
      { field: "mobile", message: "Invalid mobile format" },
    ] });

    expect(getApiFieldErrors(error)).toEqual({
      mobile: "Mobile is required\nInvalid mobile format",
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

describe("translateApiFieldErrors", () => {
  it("traduce el error de longitud para descripciones y observaciones de estudios", () => {
    const fields = { description: "examTextExceedsStorageLimit", resultComment: "examTextExceedsStorageLimit" };

    expect(translateApiFieldErrors(fields, (key) => key)).toEqual({
      description: "examForm.storageTextTooLong",
      resultComment: "examForm.storageTextTooLong",
    });
  });

  it("traduce el código de conflicto de unicidad", () => {
    const result = translateApiFieldErrors(
      { email: "alreadyExists" },
      (key) => key === "validation.alreadyExists.email" ? "Este correo electrónico ya está registrado." : key,
    );

    expect(result).toEqual({ email: "Este correo electrónico ya está registrado." });
  });

  it("no muestra mensajes internos que no son códigos traducibles", () => {
    const result = translateApiFieldErrors(
      { email: "Email is required" },
      (key) => key === "validation.required" ? "Este campo es obligatorio." : key,
    );

    expect(result).toEqual({ email: "Este campo es obligatorio." });
  });

  it("traduce el error de confirmación de contraseña", () => {
    const result = translateApiFieldErrors(
      { passwordConfirmed: "Passwords must match" },
      (key) => key === "validation.passwordMismatch" ? "Las contraseñas no coinciden." : key,
    );

    expect(result).toEqual({ passwordConfirmed: "Las contraseñas no coinciden." });
  });

  it("traduce el código estable de superposición de horarios", () => {
    const result = translateApiFieldErrors(
      { weekdays: "scheduleOverlap" },
      (key) => key === "schedulesPage.overlapError" ? "El bloque se superpone con un horario existente." : key,
    );

    expect(result).toEqual({ weekdays: "El bloque se superpone con un horario existente." });
  });

  it("explica el formato esperado cuando el código postal es inválido", () => {
    const result = translateApiFieldErrors(
      { postalCode: "Postal code must have 4 digits" },
      (key) => key === "validation.postalCodeInvalid" ? "Ingresá un código postal de 4 dígitos." : key,
    );

    expect(result).toEqual({ postalCode: "Ingresá un código postal de 4 dígitos." });
  });
});

describe("getApiFormMessage", () => {
  it("explica cuándo un registro asociado impide cancelar el turno", () => {
    const error = new ApiError("Conflict", 409, {
      errors: [{ field: "form", message: "appointmentHasLinkedRecords" }],
    });

    expect(getApiFormMessage(error, (key) => key, "appointmentDetail.cancelError"))
      .toBe("appointmentDetail.cancelLinkedRecords");
  });

  it("usa un mensaje localizado sin exponer detail interno", () => {
    const error = new ApiError("fail", 409, { detail: "Internal prescription state" });
    const t = (key: string) => key === "validation.conflict" ? "Hay un conflicto." : key;

    expect(getApiFormMessage(error, t, "saveError")).toBe("Hay un conflicto.");
  });
});
