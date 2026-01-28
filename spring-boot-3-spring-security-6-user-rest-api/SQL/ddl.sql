create database sp_directory;

use sp_directory;

CREATE TABLE sp_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  external_id VARCHAR(128) NOT NULL,
  username VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  first_name VARCHAR(255),
  last_name VARCHAR(255),
  date_of_birth DATE,
  ssn_token VARCHAR(255),          -- DO NOT store raw SSN; store token/hashed/encrypted form
  phone VARCHAR(50),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sp_user_external_id (external_id),
  UNIQUE KEY uk_sp_user_email (email),
  UNIQUE KEY uk_sp_user_username (username)
);

CREATE TABLE sp_address (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  line1 VARCHAR(255),
  line2 VARCHAR(255),
  city VARCHAR(120),
  state VARCHAR(120),
  postal_code VARCHAR(30),
  country VARCHAR(120),
  CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES sp_user(id) ON DELETE CASCADE
);

CREATE TABLE sp_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  UNIQUE KEY uk_role_name (name)
);

CREATE TABLE sp_group (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  UNIQUE KEY uk_group_name (name)
);

CREATE TABLE sp_user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sp_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sp_role(id) ON DELETE CASCADE
);

CREATE TABLE sp_user_groups (
  user_id BIGINT NOT NULL,
  group_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, group_id),
  CONSTRAINT fk_ug_user FOREIGN KEY (user_id) REFERENCES sp_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_ug_group FOREIGN KEY (group_id) REFERENCES sp_group(id) ON DELETE CASCADE
);
