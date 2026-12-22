alter table trainings drop constraint fk_training_record_type;
alter table trainings drop column record_type_id;

alter table occupational_records drop constraint fk_occupational_record_record_type;
alter table occupational_records add column record_type varchar(255);

update occupational_records o
set record_type = upper(rt.name)
from record_types rt
where o.record_type_id = rt.id
  and upper(rt.name) in ('ASO', 'EXAM', 'TRAINING');

update occupational_records set record_type = 'EXAM' where record_type is null;

alter table occupational_records alter column record_type set not null;
alter table occupational_records drop column record_type_id;
alter table occupational_records
    add constraint ck_occupational_record_record_type
    check (record_type in ('ASO', 'EXAM', 'TRAINING'));

drop table record_types;
