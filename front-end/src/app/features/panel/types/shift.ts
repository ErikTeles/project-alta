export interface ShiftResponse {
  id: string;
  name: string;
  startTime: string;
  endTime: string;
  crossesMidnight: boolean;
  active: boolean;
}

export interface ShiftRequest {
  name: string;
  startTime: string;
  endTime: string;
  crossesMidnight: boolean;
  active: boolean;
}
