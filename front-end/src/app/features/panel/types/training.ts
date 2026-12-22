export interface TrainingResponse {
  id: string;
  name: string;
  description: string | null;
  workload: number;
  validityPeriod: number | null;
  active: boolean;
  recordTypeId: string;
  recordTypeName: string;
}
