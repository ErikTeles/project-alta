import { EmployeeSituation } from './employee-situation';
import { EmployeeSummary } from './employee-summary';

export type EmployeeSort = 'name' | 'department' | 'nextDue';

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
