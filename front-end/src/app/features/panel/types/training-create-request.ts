export interface TrainingCreateRequest {
  name: string;
  description?: string;
  validityPeriod?: number;
  active?: boolean;
}
