export interface ScheduleLinks {
  self: string;
  medic?: string;
}

export interface Schedule {
  id: string;
  medicId: string | null;
  weekday: string | null;
  startTime: string | null;
  endTime: string | null;
  createdAt: string | null;
  updatedAt: string | null;
  links: ScheduleLinks;
}
