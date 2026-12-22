export interface TrainingCreateRequest {
  name: string;
  description?: string;
  workload: number;
  validityPeriod?: number;
  active?: boolean;
  recordTypeId: string;
}
