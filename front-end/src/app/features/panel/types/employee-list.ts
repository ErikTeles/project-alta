import { EmployeeSituation } from './employee-situation';
import { EmployeeSummary } from './employee-summary';
import { PageMetadata } from './page-response';

export interface EmployeeListParams {
  q?: string;
  departmentId?: string;
  active?: boolean;
  situation?: Exclude<EmployeeSituation, 'NONE'> | 'NONE';
  page?: number;
  size?: number;
  sort?: string;
}

export interface EmployeePageResponse {
  content: EmployeeSummary[];
  page: PageMetadata;
}

export interface EmployeeListSummary {
  totalEmployees: number;
  totalDepartments: number;
}
