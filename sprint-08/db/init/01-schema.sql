-- Schema of the VIBE database (REQ 0024).
-- Executed automatically by the MySQL container on its first start (empty data volume).
--
-- All tables are in the third normal form (3NF):
-- - every column holds a single (atomic) value                                   (1NF)
-- - every non-key column depends on the whole primary key (all keys are single-column) (2NF)
-- - no non-key column depends on another non-key column                          (3NF)
--   * the general BMI category is stored once in "category" and referenced by its ranges
--   * a measurement references its user by foreign key instead of repeating the login

CREATE DATABASE IF NOT EXISTS vibe CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vibe;

-- Average BMI figures per country. Numeric values are NULL when no data is available.
-- "rank" is a reserved word in MySQL, hence the column name world_rank.
CREATE TABLE statistic
(
    id         INT           NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100)  NOT NULL,
    iso3166    CHAR(2)       NOT NULL,
    world_rank INT           NULL,
    total      DECIMAL(4, 1) NULL,
    male       DECIMAL(4, 1) NULL,
    female     DECIMAL(4, 1) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_statistic_iso3166 (iso3166)
);

-- General BMI categories, e.g. "Underweight".
CREATE TABLE category
(
    id         INT         NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL,
    sort_order INT         NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_category_name (name)
);

-- Specific BMI ranges of a general category, e.g. "severely" underweight from 15.0 to < 16.0.
-- minimal is inclusive, maximal exclusive; NULL means unbounded.
CREATE TABLE category_range
(
    id          INT           NOT NULL AUTO_INCREMENT,
    category_id INT           NOT NULL,
    subcategory VARCHAR(50)   NULL,
    minimal     DECIMAL(4, 1) NULL,
    maximal     DECIMAL(4, 1) NULL,
    sort_order  INT           NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_category_range_category FOREIGN KEY (category_id) REFERENCES category (id)
);

-- Registered users (REQ 0052 - 0054).
-- password holds the PBKDF2-HMAC-SHA256 hash (32 bytes) of the password combined with salt,
-- a cryptographically random value (16 bytes) that is regenerated on every password change.
-- The plain text password is never stored.
CREATE TABLE user
(
    id        INT          NOT NULL AUTO_INCREMENT,
    firstname VARCHAR(100) NOT NULL,
    lastname  VARCHAR(100) NOT NULL,
    login     VARCHAR(50)  NOT NULL,
    password  BINARY(32)   NOT NULL,
    salt      BINARY(16)   NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_login (login)
);

-- Measurements stored on request of a user (REQ 0021).
CREATE TABLE measurement
(
    id      INT           NOT NULL AUTO_INCREMENT,
    date    DATE          NOT NULL,
    user_id INT           NOT NULL,
    height  DECIMAL(5, 1) NOT NULL COMMENT 'body height in cm',
    weight  DECIMAL(5, 1) NOT NULL COMMENT 'body mass in kg',
    PRIMARY KEY (id),
    CONSTRAINT fk_measurement_user FOREIGN KEY (user_id) REFERENCES user (id)
);
