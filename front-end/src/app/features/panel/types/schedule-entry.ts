export type ScheduleEntryType = 'WORK' | 'DAY_OFF' | 'VACATION' | 'LEAVE';

export type ScheduleStatus = 'DRAFT' | 'PUBLISHED';

export interface ScheduleEntryResponse {
  id: string;
  employeeId: string;
  userId: string | null;
  employeeName: string;
  workDate: string;
  weekStart: string;
  entryType: ScheduleEntryType;
  shiftId: string | null;
  shiftName: string | null;
  status: ScheduleStatus;
  createdBy: string | null;
}

export interface ScheduleEntryCreateRequest {
  employeeId: string;
  workDate: string;
  entryType: ScheduleEntryType;
  shiftId?: string;
}

export interface ScheduleEntryUpdateRequest {
  entryType: ScheduleEntryType;
  shiftId?: string;
  reason?: string;
}
