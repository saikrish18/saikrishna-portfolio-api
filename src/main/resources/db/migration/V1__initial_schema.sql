-- Portfolio CMS initial schema.
-- gen_random_uuid() is built into PostgreSQL core since v13 (no extension required).

CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'ADMIN' CHECK (role IN ('ADMIN')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE media (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    file_name    VARCHAR(255) NOT NULL,
    storage_key  VARCHAR(500) NOT NULL UNIQUE,
    url          VARCHAR(1000) NOT NULL,
    mime_type    VARCHAR(100) NOT NULL,
    size_bytes   BIGINT NOT NULL,
    alt_text     VARCHAR(255),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Singleton row: the public /profile endpoint always returns the single existing row.
CREATE TABLE profiles (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                 VARCHAR(255) NOT NULL,
    title                VARCHAR(255) NOT NULL,
    headline             VARCHAR(500) NOT NULL,
    short_bio            VARCHAR(1000),
    long_bio             TEXT,
    location             VARCHAR(255),
    availability         VARCHAR(255),
    relocation_status    VARCHAR(255),
    email                VARCHAR(255) NOT NULL,
    linkedin_url         VARCHAR(500),
    github_url           VARCHAR(500),
    years_of_experience  VARCHAR(50),
    resume_media_id      UUID REFERENCES media(id) ON DELETE RESTRICT,
    profile_image_media_id UUID REFERENCES media(id) ON DELETE RESTRICT,
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE technologies (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL UNIQUE,
    category      VARCHAR(100) NOT NULL,
    description   VARCHAR(500),
    icon          VARCHAR(255),
    featured      BOOLEAN NOT NULL DEFAULT false,
    display_order INTEGER NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_technologies_category ON technologies(category);

CREATE TABLE projects (
    id                        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title                     VARCHAR(255) NOT NULL,
    slug                      VARCHAR(255) NOT NULL UNIQUE,
    short_description         VARCHAR(500),
    description               TEXT,
    company                   VARCHAR(255),
    role                      VARCHAR(255),
    start_date                DATE,
    end_date                  DATE,
    project_type              VARCHAR(255),
    categories                TEXT[] NOT NULL DEFAULT '{}',
    featured                  BOOLEAN NOT NULL DEFAULT false,
    status                    VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    display_order             INTEGER NOT NULL DEFAULT 0,
    live_url                  VARCHAR(500),
    repository_url            VARCHAR(500),
    is_private                BOOLEAN NOT NULL DEFAULT false,
    case_study_challenge      TEXT,
    case_study_architecture_note TEXT,
    case_study_key_areas      TEXT[] NOT NULL DEFAULT '{}',
    case_study_diagram_key    VARCHAR(50),
    created_at                TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at                TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_featured ON projects(featured);
CREATE INDEX idx_projects_display_order ON projects(display_order);

CREATE TABLE project_highlights (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id    UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    text          VARCHAR(1000) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_project_highlights_project_id ON project_highlights(project_id);

CREATE TABLE project_images (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id    UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    media_id      UUID NOT NULL REFERENCES media(id) ON DELETE RESTRICT,
    display_order INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_project_images_project_id ON project_images(project_id);

CREATE TABLE project_technologies (
    project_id    UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    technology_id UUID NOT NULL REFERENCES technologies(id) ON DELETE CASCADE,
    PRIMARY KEY (project_id, technology_id)
);

CREATE TABLE experience (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company       VARCHAR(255) NOT NULL,
    job_title     VARCHAR(255) NOT NULL,
    start_date    DATE,
    end_date      DATE,
    current       BOOLEAN NOT NULL DEFAULT false,
    location      VARCHAR(255),
    description   TEXT,
    display_order INTEGER NOT NULL DEFAULT 0,
    status        VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_experience_status ON experience(status);
CREATE INDEX idx_experience_display_order ON experience(display_order);

CREATE TABLE experience_projects (
    experience_id UUID NOT NULL REFERENCES experience(id) ON DELETE CASCADE,
    project_id    UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    PRIMARY KEY (experience_id, project_id)
);

-- Replaces the old "Core Expertise" cards.
CREATE TABLE skills (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    category      VARCHAR(100) NOT NULL,
    description   VARCHAR(500),
    featured      BOOLEAN NOT NULL DEFAULT false,
    display_order INTEGER NOT NULL DEFAULT 0,
    status        VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_skills_status ON skills(status);

CREATE TABLE engineering_focus (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title         VARCHAR(255) NOT NULL,
    description   VARCHAR(1000),
    icon          VARCHAR(255),
    featured      BOOLEAN NOT NULL DEFAULT false,
    display_order INTEGER NOT NULL DEFAULT 0,
    status        VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_engineering_focus_status ON engineering_focus(status);

CREATE TABLE engineering_focus_technologies (
    engineering_focus_id UUID NOT NULL REFERENCES engineering_focus(id) ON DELETE CASCADE,
    technology_id        UUID NOT NULL REFERENCES technologies(id) ON DELETE CASCADE,
    PRIMARY KEY (engineering_focus_id, technology_id)
);

CREATE TABLE ai_experience (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    use_case      VARCHAR(1000),
    project_id    UUID REFERENCES projects(id) ON DELETE SET NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    status        VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_ai_experience_status ON ai_experience(status);

CREATE TABLE ai_experience_technologies (
    ai_experience_id UUID NOT NULL REFERENCES ai_experience(id) ON DELETE CASCADE,
    technology_id     UUID NOT NULL REFERENCES technologies(id) ON DELETE CASCADE,
    PRIMARY KEY (ai_experience_id, technology_id)
);

CREATE TABLE ai_experience_workflow_steps (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ai_experience_id UUID NOT NULL REFERENCES ai_experience(id) ON DELETE CASCADE,
    label            VARCHAR(255) NOT NULL,
    description      VARCHAR(500) NOT NULL,
    display_order    INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_ai_experience_workflow_steps_ai_experience_id ON ai_experience_workflow_steps(ai_experience_id);

CREATE TABLE site_features (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    feature_name  VARCHAR(100) NOT NULL UNIQUE,
    enabled       BOOLEAN NOT NULL DEFAULT true,
    display_order INTEGER NOT NULL DEFAULT 0,
    configuration JSONB NOT NULL DEFAULT '{}'::jsonb
);

CREATE TABLE audit_logs (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID REFERENCES users(id) ON DELETE SET NULL,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id   UUID,
    details     JSONB,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
