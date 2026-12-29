export interface TrainingResponse {
  id: string;
  name: string;
  description: string | null;
  validityPeriod: number | null;
  active: boolean;
}
