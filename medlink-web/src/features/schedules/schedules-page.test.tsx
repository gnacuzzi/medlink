import { act, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { I18nProvider } from "@/src/components/i18n/i18n-provider";
import { SchedulesPage } from "@/src/features/schedules/schedules-page";

const mocks = vi.hoisted(() => ({
  getCurrentMedic: vi.fn(),
  listSchedules: vi.fn(),
  createSchedules: vi.fn(),
  deleteSchedule: vi.fn(),
  deleteScheduleSlot: vi.fn(),
  currentUser: {
    id: "user-id",
    role: "MEDIC",
    firstName: "Ada",
    lastName: "Lovelace",
    email: "ada@example.com",
    links: { self: "/api/me", resource: "/api/medics/medic-id" },
  },
}));

vi.mock("@/src/components/auth/session-context", () => ({
  useCurrentUser: () => mocks.currentUser,
}));

vi.mock("@/src/lib/api/resources", () => ({
  getCurrentMedic: mocks.getCurrentMedic,
}));

vi.mock("@/src/lib/api/schedules", () => ({
  listSchedules: mocks.listSchedules,
  createSchedules: mocks.createSchedules,
  deleteSchedule: mocks.deleteSchedule,
  deleteScheduleSlot: mocks.deleteScheduleSlot,
}));

const medic = {
  id: "medic-id",
  appointmentDurationMinutes: 30,
  links: { self: "/api/medics/medic-id", schedules: "/api/schedules?medicId=medic-id" },
};
const originalSchedule = {
  id: "schedule-id",
  medicId: "medic-id",
  weekday: "MONDAY",
  startTime: "09:00:00",
  endTime: "17:00:00",
  createdAt: null,
  updatedAt: null,
  links: { self: "/api/schedules/schedule-id" },
};

beforeEach(() => {
  [
    mocks.getCurrentMedic,
    mocks.listSchedules,
    mocks.createSchedules,
    mocks.deleteSchedule,
    mocks.deleteScheduleSlot,
  ].forEach((mock) => mock.mockReset());
  mocks.getCurrentMedic.mockResolvedValue(medic);
  mocks.deleteScheduleSlot.mockResolvedValue(undefined);
  Object.defineProperty(window.navigator, "language", { configurable: true, value: "es-AR" });
  Object.defineProperty(window.navigator, "languages", { configurable: true, value: ["es-AR"] });
});

describe("SchedulesPage schedule creation", () => {
  it("ignores duplicate submits while saving and allows retry after an error", async () => {
    const firstSubmission = Promise.withResolvers<void>();
    mocks.listSchedules.mockResolvedValue([]);
    mocks.createSchedules.mockReturnValueOnce(firstSubmission.promise).mockResolvedValueOnce([]);
    render(<I18nProvider><SchedulesPage /></I18nProvider>);

    const user = userEvent.setup();
    await user.selectOptions(await screen.findByLabelText("Desde · Hora"), "09");
    await user.selectOptions(screen.getByLabelText("Desde · Minutos"), "07");
    await user.selectOptions(screen.getByLabelText("Hasta · Hora"), "10");

    const submit = screen.getByRole<HTMLButtonElement>("button", { name: "Agregar horario" });
    act(() => {
      fireEvent.submit(submit.form!);
      fireEvent.submit(submit.form!);
    });

    expect(mocks.createSchedules).toHaveBeenCalledTimes(1);
    expect(mocks.createSchedules).toHaveBeenCalledWith({
      medicId: "medic-id",
      weekdays: ["MONDAY"],
      startTime: "09:07",
      endTime: "10:00",
    });
    expect(submit).toBeDisabled();

    await act(async () => firstSubmission.reject(new Error("save failed")));
    expect(submit).toBeEnabled();
    await user.click(submit);

    expect(mocks.createSchedules).toHaveBeenCalledTimes(2);
    expect(await screen.findByText("El horario se agregó correctamente.")).toBeInTheDocument();
  });
});

describe("SchedulesPage appointment slot removal", () => {
  it("permite elegir y quitar exactamente un turno de la duración configurada", async () => {
    mocks.listSchedules
      .mockResolvedValueOnce([originalSchedule])
      .mockResolvedValueOnce([]);
    render(<I18nProvider><SchedulesPage /></I18nProvider>);

    const calendar = await screen.findByRole("grid", { name: "Calendario semanal de disponibilidad" });
    expect(within(calendar).getByRole("columnheader", { name: "lunes" })).toBeInTheDocument();
    await userEvent.click(within(calendar).getByRole("button", {
      name: /lunes, turno disponible 12:00 - 12:30/i,
    }));

    const dialog = screen.getByRole("dialog", { name: "Quitar un turno disponible" });
    expect(within(dialog).getByRole("button", { name: "12:00 - 12:30" })).toBeInTheDocument();
    expect(within(dialog).queryByRole("textbox")).not.toBeInTheDocument();
    expect(within(dialog).getByRole("button", { name: "12:00 - 12:30" })).toHaveAttribute("aria-pressed", "true");
    await userEvent.click(within(dialog).getByRole("button", { name: "Quitar un turno" }));

    await waitFor(() => {
      expect(mocks.deleteScheduleSlot).toHaveBeenCalledWith("schedule-id", "12:00", originalSchedule.links.self);
      expect(mocks.listSchedules).toHaveBeenCalledTimes(2);
    });
    expect(await screen.findByText("El turno disponible se quitó correctamente.")).toBeInTheDocument();
  });

  it("no permite confirmar hasta seleccionar uno de los turnos generados", async () => {
    mocks.listSchedules.mockResolvedValue([originalSchedule]);
    render(<I18nProvider><SchedulesPage /></I18nProvider>);

    await userEvent.click((await screen.findAllByRole("button", { name: "Quitar un turno" }))[0]);
    const dialog = screen.getByRole("dialog", { name: "Quitar un turno disponible" });
    expect(within(dialog).getByRole("button", { name: "Quitar un turno" })).toBeDisabled();
    expect(mocks.deleteScheduleSlot).not.toHaveBeenCalled();
  });
});

describe("SchedulesPage weekly calendar", () => {
  it("muestra las filas sin turnos que quedan entre el primer y el último horario", async () => {
    mocks.listSchedules.mockResolvedValue([
      { ...originalSchedule, id: "morning", startTime: "09:00:00", endTime: "13:00:00" },
      { ...originalSchedule, id: "afternoon", startTime: "14:00:00", endTime: "15:00:00" },
    ]);
    render(<I18nProvider><SchedulesPage /></I18nProvider>);

    const calendar = await screen.findByRole("grid", { name: "Calendario semanal de disponibilidad" });
    const rowHeaders = within(calendar).getAllByRole("rowheader").map((header) => header.textContent);
    expect(rowHeaders).toEqual([
      "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00", "12:30", "13:00", "13:30", "14:00", "14:30",
    ]);
  });
});
