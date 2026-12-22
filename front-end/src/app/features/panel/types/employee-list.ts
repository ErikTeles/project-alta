import { EmployeeSituation } from './employee-situation';
import { EmployeeSummary } from './employee-summary';

export interface EmployeeListParams {
  q?: string;
  departmentId?: string;
  situation?: Exclude<EmployeeSituation, 'NONE'> | 'NONE';
  page?: number;
  size?: number;
  sort?: string;
}

export interface EmployeePageResponse {
  content: EmployeeSummary[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export interface EmployeeListSummary {
  totalEmployees: number;
  totalDepartments: number;
}
