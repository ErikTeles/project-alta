export type ExpirationType = 'TRAINING' | 'EXAM' | 'ASO';

export type ExpirationStatus = 'EXPIRED' | 'NO_RECORD' | 'DUE_30' | 'DUE_60' | 'OK';

export type ExpirationFilter = 'ALL' | 'EXPIRED' | 'NO_RECORD' | 'DUE_30' | 'DUE_60';

export interface ExpirationSummary {
  expired: number;
  noRecord: number;
  due30: number;
  due60: number;
  ok: number;
}

export interface ExpirationItem {
  employeeId: string;
  employeeName: string;
  departmentName: string;
  jobPositionName: string;
  requirementId: string;
  requirementName: string;
  isMandatory: boolean;
  status: ExpirationStatus;
  expirationDate: string | null;
}

export interface RequirementAdherence {
  requirementId: string;
  requirementName: string;
  validEmployees: number;
  totalEmployees: number;
  percentage: number;
}

export interface ExpirationPage {
  size: number;
  totalElements: number;
  totalPages: number;
  number: number;
}

export interface ExpirationResponse {
  generatedAt: string;
  totalEmployees: number;
  summary: ExpirationSummary;
  content: ExpirationItem[];
  page: ExpirationPage;
  adherence: RequirementAdherence[];
}

export interface ExpirationParams {
  type: ExpirationType;
  q?: string;
  status?: ExpirationFilter;
  page?: number;
  size?: number;
}
