
    create table departments (
        active boolean not null,
        id uuid not null,
        name varchar(255) not null,
        primary key (id)
    );

    create table employee_trainings (
        expiration_date date,
        completion_date timestamp(6),
        enrollment_date timestamp(6),
        employee_id uuid not null,
        id uuid not null,
        training_session_id uuid not null,
        status varchar(255) not null check ((status in ('SCHEDULED','CANCELLED','COMPLETED','FAILED'))),
        primary key (id),
        constraint uk_employee_training_session unique (employee_id, training_session_id)
    );

    create table employees (
        active boolean not null,
        admission_date date not null,
        termination_date date,
        department_id uuid not null,
        id uuid not null,
        job_position_id uuid not null,
        user_id uuid not null,
        primary key (id)
    );

    create table file (
        id uuid not null,
        occupational_record_id uuid not null,
        content_type varchar(255),
        name varchar(255),
        storage_key varchar(255),
        primary key (id)
    );

    create table instructors (
        cpf varchar(11) not null unique,
        phone_number varchar(11),
        id uuid not null,
        email varchar(255) not null unique,
        name varchar(255) not null,
        specialization varchar(255) not null,
        primary key (id)
    );

    create table job_position_requirements (
        is_mandatory boolean not null,
        job_position_id uuid not null,
        requirement_id uuid not null,
        primary key (job_position_id, requirement_id)
    );

    create table job_positions (
        id uuid not null,
        description varchar(2000),
        name varchar(255) not null,
        primary key (id)
    );

    create table occupational_records (
        expiration_date date,
        performed_at date not null,
        employee_id uuid not null,
        employee_training_id uuid unique,
        id uuid not null,
        requirement_id uuid,
        training_id uuid,
        record_type varchar(255) not null check ((record_type in ('EXAM','TRAINING','ASO'))),
        title varchar(255) not null,
        primary key (id)
    );

    create table requirements (
        id uuid not null,
        description varchar(2000),
        name varchar(255) not null,
        type varchar(255) not null check ((type in ('EXAM','TRAINING','ASO'))),
        primary key (id)
    );

    create table schedule_entries (
        week_start date not null,
        work_date date not null,
        created_by uuid,
        employee_id uuid not null,
        id uuid not null,
        shift_id uuid,
        entry_type varchar(255) not null check ((entry_type in ('WORK','DAY_OFF','VACATION','LEAVE'))),
        status varchar(255) not null check ((status in ('DRAFT','PUBLISHED'))),
        primary key (id),
        constraint uk_schedule_entry_employee_date unique (employee_id, work_date)
    );

    create table schedule_entry_changes (
        changed_at timestamp(6) not null,
        changed_by uuid,
        id uuid not null,
        old_shift_id uuid,
        schedule_entry_id uuid not null,
        old_entry_type varchar(255) check ((old_entry_type in ('WORK','DAY_OFF','VACATION','LEAVE'))),
        reason varchar(255),
        primary key (id)
    );

    create table shifts (
        active boolean not null,
        crosses_midnight boolean not null,
        end_time time(0) not null,
        start_time time(0) not null,
        id uuid not null,
        name varchar(255) not null,
        primary key (id)
    );

    create table training_requirements (
        requirement_id uuid not null,
        training_id uuid not null,
        primary key (requirement_id, training_id)
    );

    create table training_session_instructors (
        instructor_id uuid not null,
        training_session_id uuid not null,
        constraint uk_training_session_instructors unique (training_session_id, instructor_id)
    );

    create table training_sessions (
        capacity integer,
        date date,
        end_time time(0),
        start_time time(0),
        id uuid not null,
        training_id uuid not null,
        location varchar(255),
        status varchar(255) check ((status in ('CANCELLED','SCHEDULED','PENDING','EXECUTED'))),
        primary key (id)
    );

    create table trainings (
        active boolean not null,
        validity_period integer,
        workload integer not null,
        id uuid not null,
        description varchar(2000),
        name varchar(255) not null,
        primary key (id)
    );

    create table users (
        birth_date date,
        cpf varchar(11) not null,
        phone_number varchar(11),
        id uuid not null,
        email varchar(255) not null,
        name varchar(255) not null,
        password varchar(255) not null,
        role varchar(255) not null check ((role in ('ADMIN','HR','EMPLOYEE'))),
        primary key (id),
        constraint uk_user_cpf unique (cpf),
        constraint uk_user_email unique (email)
    );

    create index idx_occupational_record_requirement
       on occupational_records (requirement_id);

    create index idx_schedule_entry_week_employee 
       on schedule_entries (week_start, employee_id);

    alter table if exists employee_trainings 
       add constraint fk_employee_training_employee 
       foreign key (employee_id) 
       references employees;

    alter table if exists employee_trainings 
       add constraint fk_employee_training_training_session 
       foreign key (training_session_id) 
       references training_sessions;

    alter table if exists employees 
       add constraint fk_employee_department 
       foreign key (department_id) 
       references departments;

    alter table if exists employees 
       add constraint fk_employee_job_position 
       foreign key (job_position_id) 
       references job_positions;

    alter table if exists employees 
       add constraint fk_employee_user 
       foreign key (user_id) 
       references users;

    alter table if exists file 
       add constraint fk_file_occupational_record 
       foreign key (occupational_record_id) 
       references occupational_records;

    alter table if exists job_position_requirements 
       add constraint fk_job_position_requirement_job_position 
       foreign key (job_position_id) 
       references job_positions;

    alter table if exists job_position_requirements 
       add constraint fk_job_position_requirement_requirement 
       foreign key (requirement_id) 
       references requirements;

    alter table if exists occupational_records 
       add constraint fk_occupational_record_employee 
       foreign key (employee_id) 
       references employees;

    alter table if exists occupational_records 
       add constraint fk_occupational_record_employee_training 
       foreign key (employee_training_id) 
       references employee_trainings;

    alter table if exists occupational_records
       add constraint fk_occupational_record_requirement
       foreign key (requirement_id)
       references requirements;

    alter table if exists occupational_records 
       add constraint fk_occupational_record_training 
       foreign key (training_id) 
       references trainings;

    alter table if exists schedule_entries 
       add constraint fk_schedule_entry_created_by 
       foreign key (created_by) 
       references users;

    alter table if exists schedule_entries 
       add constraint fk_schedule_entry_employee 
       foreign key (employee_id) 
       references employees;

    alter table if exists schedule_entries 
       add constraint fk_schedule_entry_shift 
       foreign key (shift_id) 
       references shifts;

    alter table if exists schedule_entry_changes 
       add constraint fk_schedule_entry_change_changed_by 
       foreign key (changed_by) 
       references users;

    alter table if exists schedule_entry_changes 
       add constraint fk_schedule_entry_change_old_shift 
       foreign key (old_shift_id) 
       references shifts;

    alter table if exists schedule_entry_changes 
       add constraint fk_schedule_entry_change_entry 
       foreign key (schedule_entry_id) 
       references schedule_entries;

    alter table if exists training_requirements 
       add constraint fk_training_requirement_requirement 
       foreign key (requirement_id) 
       references requirements;

    alter table if exists training_requirements 
       add constraint fk_training_requirement_training 
       foreign key (training_id) 
       references trainings;

    alter table if exists training_session_instructors 
       add constraint fk_training_session_instructors_instructor 
       foreign key (instructor_id) 
       references instructors;

    alter table if exists training_session_instructors 
       add constraint fk_training_session_instructors_session 
       foreign key (training_session_id) 
       references training_sessions;

    alter table if exists training_sessions 
       add constraint fk_training_session_training 
       foreign key (training_id) 
       references trainings;
