export interface AppointmentAvailabilitySlot {
  startTime: string | null;
  endTime: string | null;
  available: boolean;
  reason: string | null;
}

export interface AppointmentAvailabilityDay {
  date: string;
  slots: AppointmentAvailabilitySlot[];
}
