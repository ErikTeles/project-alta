import { InstructorSummary } from './instructor-summary';
import { PageMetadata } from './page-response';

export interface InstructorListParams {
  q?: string;
  page?: number;
  size?: number;
  sort?: string;
}

export interface InstructorPageResponse {
  content: InstructorSummary[];
  page: PageMetadata;
}
