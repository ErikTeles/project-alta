export type EmployeeSituation = 'OK' | 'WARN' | 'DANGER' | 'NONE';

export type SituationFilter = 'ALL' | EmployeeSituation;

export type EmployeeSort = 'name' | 'department' | 'nextDue';

export interface EmployeeTrainingSummary {
  id: string;
  name: string;
  expirationDate: string;
  status: string;
}

export interface EmployeeDepartmentRef {
  id: string;
  name: string;
}

export interface EmployeeJobPositionRef {
  id: string;
  name: string;
}

export interface EmployeeSummary {
  id: string;
  userId: string;
  name: string;
  cpfMasked: string;
  department: EmployeeDepartmentRef;
  jobPosition: EmployeeJobPositionRef;
  trainings: EmployeeTrainingSummary[];
  nextDueDate: string | null;
  nextDueTrainingName: string | null;
  situation: EmployeeSituation;
}

export interface EmployeeListSummary {
  totalEmployees: number;
  totalDepartments: number;
}

export interface EmployeeListResponse {
  content: EmployeeSummary[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  summary: EmployeeListSummary;
}

export interface EmployeeListParams {
  q?: string;
  departmentId?: string;
  situation?: EmployeeSituation;
  sort?: EmployeeSort;
  page?: number;
  size?: number;
}

export interface DepartmentOption {
  id: string;
  name: string;
  active: boolean;
}
