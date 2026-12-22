import { EmployeeSituation } from './employee-situation';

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
