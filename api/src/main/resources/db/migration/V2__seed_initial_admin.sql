insert into users (id, name, email, password, cpf, role)
select
    '00000000-0000-0000-0000-000000000001',
    'Administrador',
    'admin@alta.local',
    '$2b$10$hOypsDadfR4THQpfyUx.NeSAGHWaKX8Uk9ZhBrI5k77fKRt9dhcvC',
    '11144477735',
    'ADMIN'
where not exists (
    select 1 from users where email = 'admin@alta.local'
);
