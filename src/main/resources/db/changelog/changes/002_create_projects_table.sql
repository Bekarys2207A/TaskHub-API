--liquibase formatted sql

--changeset bekarys:002-create-projects-table
CREATE TABLE projects (
    id BIGSERIAL PRIMARY KEY,

    name VARCHAR(150) NOT NULL,
    description TEXT,

    owner_id BIGINT NOT NULL,

    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_projects_owner
        FOREIGN KEY (owner_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_projects_owner_id ON projects(owner_id);

--rollback DROP TABLE projects;