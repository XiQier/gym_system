-- 数据库设计（MySQL 8）

CREATE DATABASE IF NOT EXISTS gym_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

ALTER DATABASE gym_db
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

USE gym_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  phone VARCHAR(32) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(16) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'active',
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS members (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  coach_id BIGINT,
  name VARCHAR(64) NOT NULL,
  phone VARCHAR(32) NOT NULL,
  gender VARCHAR(8) NOT NULL,
  birthday DATE NOT NULL,
  level VARCHAR(32) NOT NULL,
  source VARCHAR(64),
  goal VARCHAR(255),
  target_body_fat DOUBLE,
  height DOUBLE,
  status VARCHAR(16) NOT NULL DEFAULT 'NORMAL',
  created_at DATETIME NOT NULL,
  INDEX idx_members_user_id (user_id),
  INDEX idx_members_coach_id (coach_id),
  CONSTRAINT fk_members_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_members_coach FOREIGN KEY (coach_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS member_coaches (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_id BIGINT NOT NULL,
  coach_id BIGINT NOT NULL,
  assigned_at DATETIME NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'active',
  INDEX idx_member_coaches_member (member_id),
  INDEX idx_member_coaches_coach_status (coach_id, status),
  CONSTRAINT fk_member_coaches_member FOREIGN KEY (member_id) REFERENCES members(id),
  CONSTRAINT fk_member_coaches_coach FOREIGN KEY (coach_id) REFERENCES users(id),
  CONSTRAINT uk_member_coaches_member_coach UNIQUE (member_id, coach_id)
);

CREATE TABLE IF NOT EXISTS measurements (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_id BIGINT NOT NULL,
  date DATE NOT NULL,
  weight DOUBLE NOT NULL,
  body_fat DOUBLE NOT NULL,
  muscle_mass DOUBLE NOT NULL,
  bmi DOUBLE,
  waistline DOUBLE,
  created_by BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  INDEX idx_measurements_member_date (member_id, date),
  INDEX idx_measurements_date (date),
  INDEX idx_measurements_creator (created_by),
  CONSTRAINT fk_measurements_member FOREIGN KEY (member_id) REFERENCES members(id),
  CONSTRAINT fk_measurements_creator FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS training_plans (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_id BIGINT NOT NULL,
  coach_id BIGINT NOT NULL,
  title VARCHAR(128) NOT NULL,
  goal VARCHAR(255),
  status VARCHAR(16) NOT NULL,
  total_weeks INT NOT NULL,
  progress_week INT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE,
  note VARCHAR(255),
  reference_measurement_date DATE,
  reference_weight DOUBLE,
  reference_body_fat DOUBLE,
  reference_muscle_mass DOUBLE,
  created_at DATETIME NOT NULL,
  INDEX idx_plans_member_status (member_id, status),
  INDEX idx_plans_coach_status (coach_id, status),
  CONSTRAINT fk_plans_member FOREIGN KEY (member_id) REFERENCES members(id),
  CONSTRAINT fk_plans_coach FOREIGN KEY (coach_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS plan_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  plan_id BIGINT NOT NULL,
  exercise VARCHAR(128) NOT NULL,
  sets INT NOT NULL,
  reps INT NOT NULL,
  intensity VARCHAR(64),
  note VARCHAR(255),
  created_at DATETIME NOT NULL,
  INDEX idx_plan_items_plan (plan_id),
  CONSTRAINT fk_plan_items_plan FOREIGN KEY (plan_id) REFERENCES training_plans(id)
);
SET NAMES utf8mb4;
