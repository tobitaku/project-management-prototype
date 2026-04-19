-- V1: Initial schema for the project and task management prototype.
-- Tables: users, projects, project_members, tasks.

CREATE TABLE users (
    id             UUID         PRIMARY KEY,
    email          VARCHAR(255) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100) NOT NULL,
    role           VARCHAR(32)  NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'PROJECT_LEAD', 'EMPLOYEE'))
);

CREATE INDEX idx_users_email ON users (email);

CREATE TABLE projects (
    id           UUID         PRIMARY KEY,
    name         VARCHAR(200) NOT NULL,
    description  TEXT,
    status       VARCHAR(32)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    created_by   UUID         NOT NULL,
    CONSTRAINT fk_projects_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT ck_projects_status CHECK (status IN ('ACTIVE', 'ARCHIVED'))
);

CREATE INDEX idx_projects_created_by ON projects (created_by);
CREATE INDEX idx_projects_status ON projects (status);

CREATE TABLE project_members (
    id            UUID         PRIMARY KEY,
    project_id    UUID         NOT NULL,
    user_id       UUID         NOT NULL,
    project_role  VARCHAR(32)  NOT NULL,
    CONSTRAINT fk_project_members_project FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_members_user    FOREIGN KEY (user_id)    REFERENCES users (id),
    CONSTRAINT uk_project_members_project_user UNIQUE (project_id, user_id),
    CONSTRAINT ck_project_members_role CHECK (project_role IN ('LEAD', 'MEMBER'))
);

CREATE INDEX idx_project_members_user ON project_members (user_id);

CREATE TABLE tasks (
    id           UUID         PRIMARY KEY,
    project_id   UUID         NOT NULL,
    title        VARCHAR(200) NOT NULL,
    description  TEXT,
    status       VARCHAR(32)  NOT NULL,
    assignee_id  UUID,
    created_at   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT fk_tasks_project  FOREIGN KEY (project_id)  REFERENCES projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_tasks_assignee FOREIGN KEY (assignee_id) REFERENCES users (id),
    CONSTRAINT ck_tasks_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'DONE'))
);

CREATE INDEX idx_tasks_project  ON tasks (project_id);
CREATE INDEX idx_tasks_assignee ON tasks (assignee_id);
CREATE INDEX idx_tasks_status   ON tasks (status);
