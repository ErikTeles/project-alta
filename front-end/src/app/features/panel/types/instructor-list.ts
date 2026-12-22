import { InstructorSummary } from './instructor-summary';

export interface InstructorListParams {
  q?: string;
  page?: number;
  size?: number;
  sort?: string;
}

export interface InstructorPageResponse {
  content: InstructorSummary[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
