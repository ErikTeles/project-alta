export interface DepartmentAttendance {
  departmentId: string;
  departmentName: string;
  rate: number | null;
  present: number;
  absent: number;
  total: number;
}

export interface AttendanceSummary {
  rate: number | null;
  present: number;
  absent: number;
  total: number;
  previousRate: number | null;
  byDepartment: DepartmentAttendance[];
}
