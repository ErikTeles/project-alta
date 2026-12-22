export type TrainingStatus = 'CANCELLED' | 'SCHEDULED' | 'PENDING' | 'EXECUTED';

export interface TrainingRef {
  id: string;
  name: string;
}

export interface InstructorRef {
  id: string;
  name: string;
}

export interface TrainingSessionSummary {
  id: string;
  date: string;
  startTime: string;
  endTime: string;
  location: string | null;
  capacity: number | null;
  status: TrainingStatus;
  training: TrainingRef;
  instructors: InstructorRef[];
}

export interface TrainingSessionCreateRequest {
  trainingId: string;
  date: string;
  startTime: string;
  endTime: string;
  location?: string;
  capacity?: number;
  status?: TrainingStatus;
  instructorIds?: string[];
}
