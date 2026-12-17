export type TrainingMatrixStatus =
  | 'EM_DIA'
  | 'PENDENTE'
  | 'VENCIDO'
  | 'PROXIMO_VENCIMENTO'
  | 'NAO_APLICAVEL';

export type TrainingAlertType = 'VENCIDO' | 'PROXIMO_VENCIMENTO' | 'PENDENTE';

export interface TrainingMatrixEntry {
  employeeId: string;
  employeeName: string;
  registration: string;
  jobPosition: string;
  unit: string | null;
  department: string;
  area: string | null;
  mandatoryTrainingId: string;
  trainingName: string;
  lastCompletionDate: string | null;
  expirationDate: string | null;
  nextRecyclingDate: string | null;
  status: TrainingMatrixStatus;
  source: string;
}

export interface TrainingMatrixDashboard {
  totalMandatoryTrainings: number;
  activeEmployees: number;
  employeesWithPending: number;
  expiredTrainings: number;
  expiringSoonTrainings: number;
  employeesWithRequirements: number;
  compliantEmployees: number;
  compliancePercentage: number;
}

export interface TrainingMatrixAlert {
  type: TrainingAlertType;
  employeeName: string;
  trainingName: string;
  referenceDate: string | null;
  message: string;
}

export interface MandatoryTraining {
  id: string;
  trainingId: string;
  trainingName: string;
  objective: string | null;
  audience: string | null;
  unit: string | null;
  area: string | null;
  departmentId: string | null;
  departmentName: string | null;
  jobPositionId: string | null;
  jobPositionName: string | null;
  appliesToAll: boolean;
  validityMonths: number | null;
  recyclingMonths: number | null;
  minWorkloadHours: number | null;
  responsibleId: string | null;
  responsibleName: string | null;
  alertDaysBefore: number;
  active: boolean;
}

export interface MandatoryTrainingPayload {
  trainingId: string;
  objective: string | null;
  audience: string | null;
  unit: string | null;
  area: string | null;
  departmentId: string | null;
  jobPositionId: string | null;
  appliesToAll: boolean;
  validityMonths: number | null;
  recyclingMonths: number | null;
  minWorkloadHours: number | null;
  responsibleUserId: string | null;
  alertDaysBefore: number;
  active: boolean;
}

export interface TrainingSummary {
  id: string;
  name: string;
  description: string | null;
  workload: number;
  validityPeriod: number | null;
  active: boolean;
  recordTypeId: string;
  recordTypeName: string;
}

export interface DepartmentSummary {
  id: string;
  name: string;
  active: boolean;
}

export interface JobPositionSummary {
  id: string;
  name: string;
  description: string | null;
}

export interface TrainingMatrixFilters {
  unit?: string;
  area?: string;
  departmentId?: string;
  jobPositionId?: string;
  expirationFrom?: string;
  expirationTo?: string;
}
