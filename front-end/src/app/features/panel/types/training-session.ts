export type TrainingStatus = 'CANCELLED' | 'SCHEDULED' | 'PENDING' | 'EXECUTED';

export type EmployeeTrainingStatus = 'SCHEDULED' | 'CANCELLED' | 'COMPLETED' | 'FAILED';

export interface TrainingRef {
  id: string;
  name: string;
}

export interface InstructorRef {
  id: string;
  name: string;
}

export interface ParticipantRef {
  employeeId: string;
  name: string;
  departmentName: string;
  status: EmployeeTrainingStatus;
  attendanceAt: string | null;
  active: boolean;
}

export interface TrainingSessionSummary {
  id: string;
  date: string;
  startTime: string;
  endTime: string;
  workload: number;
  location: string | null;
  capacity: number | null;
  status: TrainingStatus;
  training: TrainingRef;
  instructors: InstructorRef[];
  participants: ParticipantRef[];
}

export interface TrainingSessionCreateRequest {
  trainingId: string;
  date: string;
  startTime: string;
  endTime: string;
  workload: number;
  location?: string;
  capacity?: number;
  status?: TrainingStatus;
  instructorIds?: string[];
  employeeIds?: string[];
}
