export interface JobPositionOption {
  id: string;
  name: string;
  description: string;
}

export interface JobPositionRequest {
  name: string;
  description?: string;
}
