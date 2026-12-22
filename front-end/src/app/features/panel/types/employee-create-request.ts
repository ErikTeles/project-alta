export interface EmployeeCreateUserRequest {
  name: string;
  email: string;
  password: string;
  cpf: string;
  birthDate?: string;
  phoneNumber?: string;
}

export interface EmployeeCreateRequest {
  user: EmployeeCreateUserRequest;
  admissionDate: string;
  jobPositionId: string;
  departmentId: string;
}
