-- Government School Guidance: schema (MySQL 8+)
-- Database name: government_school_guidance
-- Flyway runs this automatically when the backend starts.
-- For manual use: CREATE DATABASE government_school_guidance CHARACTER SET utf8mb4; USE government_school_guidance;

CREATE TABLE students (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  name          VARCHAR(120) NOT NULL,
  college       VARCHAR(200) NULL,
  achievement   VARCHAR(255) NULL,
  description   TEXT         NULL,
  image_url     VARCHAR(500) NOT NULL,
  display_order INT          NOT NULL DEFAULT 0,
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_students_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE resources (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  title         VARCHAR(200) NOT NULL,
  description   TEXT         NULL,
  category      VARCHAR(30)  NOT NULL,
  resource_type VARCHAR(30)  NOT NULL,
  resource_url  VARCHAR(600) NOT NULL,
  active        BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_resources_url (resource_url),
  KEY idx_resources_category_active (category, active),
  CONSTRAINT chk_resources_category CHECK (category IN ('ENTRANCE_PDF','APP','YOUTUBE','INSTAGRAM','OTHER')),
  CONSTRAINT chk_resources_type CHECK (resource_type IN ('PDF','APP','YOUTUBE_CHANNEL','INSTAGRAM','LINK'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- One resource (for example one YouTube channel) can belong to many subjects.
-- This replaces a single "subject" column so a channel is stored only once.
CREATE TABLE resource_subjects (
  resource_id BIGINT      NOT NULL,
  subject     VARCHAR(30) NOT NULL,
  PRIMARY KEY (resource_id, subject),
  KEY idx_resource_subjects_subject (subject),
  CONSTRAINT fk_resource_subjects_resource FOREIGN KEY (resource_id) REFERENCES resources (id) ON DELETE CASCADE,
  CONSTRAINT chk_resource_subjects_subject CHECK (subject IN ('MATHEMATICS','PHYSICS','CHEMISTRY','GENERAL'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE study_content (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  section_title VARCHAR(200) NOT NULL,
  content       TEXT         NOT NULL,
  display_order INT          NOT NULL DEFAULT 0,
  active        BOOLEAN      NOT NULL DEFAULT TRUE,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_study_content_title (section_title),
  KEY idx_study_content_order (active, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE feedback (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  student_name VARCHAR(120) NOT NULL,
  email        VARCHAR(190) NULL,
  message      TEXT         NOT NULL,
  rating       TINYINT      NULL,
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_feedback_created (created_at),
  CONSTRAINT chk_feedback_rating CHECK (rating IS NULL OR rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE contact_messages (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  name       VARCHAR(120) NOT NULL,
  email      VARCHAR(190) NOT NULL,
  subject    VARCHAR(200) NOT NULL,
  message    TEXT         NOT NULL,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_contact_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE admin_users (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  username      VARCHAR(60) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  role          VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
  created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_admin_username (username),
  CONSTRAINT chk_admin_role CHECK (role IN ('ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Editable Google Meet and social media links (admin can change or deactivate them)
CREATE TABLE site_links (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  link_key   VARCHAR(50)  NOT NULL,
  label      VARCHAR(100) NOT NULL,
  url        VARCHAR(600) NOT NULL,
  active     BOOLEAN      NOT NULL DEFAULT TRUE,
  updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_site_links_key (link_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
