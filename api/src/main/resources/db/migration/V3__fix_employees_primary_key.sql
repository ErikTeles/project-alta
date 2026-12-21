-- A V1__init_schema.sql foi gerada a partir do modelo antigo de Employee (@MapsId, PK em user_id).
-- O domínio evoluiu para um registro histórico por vínculo (PK própria em id, N registros por usuário),
-- então esta migration reconcilia o schema com a entidade atual.
--
-- Não há dados em employees: a tabela nunca funcionou com o modelo atual (ddl-auto=validate aborta o boot).
-- Por isso a recriação é segura e portátil entre H2 (dev) e PostgreSQL (dev-postgres/prod).

alter table employee_trainings drop constraint fk_employee_training_employee;
alter table occupational_records drop constraint fk_occupational_record_employee;
alter table schedule_entries drop constraint fk_schedule_entry_employee;

drop table employees;

create table employees (
    id uuid not null,
    user_id uuid not null,
    admission_date date not null,
    termination_date date,
    active boolean not null,
    department_id uuid not null,
    job_position_id uuid not null,
    primary key (id)
);

-- user_id não é único: o histórico de cargos permite vários registros por pessoa.
-- A unicidade do registro ativo é garantida na camada de serviço.
create index idx_employees_user on employees (user_id);

alter table employees add constraint fk_employee_user
    foreign key (user_id) references users;

alter table employees add constraint fk_employee_department
    foreign key (department_id) references departments;

alter table employees add constraint fk_employee_job_position
    foreign key (job_position_id) references job_positions;

alter table employee_trainings add constraint fk_employee_training_employee
    foreign key (employee_id) references employees (id);

alter table occupational_records add constraint fk_occupational_record_employee
    foreign key (employee_id) references employees (id);

alter table schedule_entries add constraint fk_schedule_entry_employee
    foreign key (employee_id) references employees (id);
