CREATE TABLE sys_role (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    code varchar(40) NOT NULL UNIQUE,
    name varchar(80) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

INSERT INTO sys_role (code, name) VALUES
    ('ADMIN', 'Administrator'),
    ('RESEARCHER', 'Researcher'),
    ('ALGORITHM_RESEARCHER', 'Algorithm researcher'),
    ('REVIEWER', 'Reviewer'),
    ('AUDIT_ADMIN', 'Audit administrator');
