export interface InstructorCreateRequest {
  name: string;
  cpf: string;
  email: string;
  phoneNumber?: string;
  specialization: string;
}
