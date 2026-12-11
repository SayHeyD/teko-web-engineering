-- Schema of the VIBE database (REQ 0024).
-- Executed automatically by the MySQL container on its first start (empty data volume).

CREATE DATABASE IF NOT EXISTS vibe CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vibe;

-- Average BMI figures per country. Numeric values are NULL when no data is available.
-- "rank" is a reserved word in MySQL, hence the column name world_rank.
CREATE TABLE statistic
(
    id         INT          NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    iso3166    CHAR(2)      NOT NULL,
    world_rank INT          NULL,
    total      DECIMAL(4, 1) NULL,
    male       DECIMAL(4, 1) NULL,
    female     DECIMAL(4, 1) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_statistic_iso3166 (iso3166)
);

-- One row per specific BMI range. Rows sharing the same name form one general category.
-- "specific" is a reserved word in MySQL, hence the column name subcategory.
-- minimal is inclusive, maximal exclusive; NULL means unbounded.
CREATE TABLE category
(
    id         INT          NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50)  NOT NULL,
    subcategory VARCHAR(50) NULL,
    minimal    DECIMAL(4, 1) NULL,
    maximal    DECIMAL(4, 1) NULL,
    sort_order INT          NOT NULL,
    PRIMARY KEY (id)
);

-- Measurements stored on request of a user (REQ 0021).
CREATE TABLE measurement
(
    id     INT          NOT NULL AUTO_INCREMENT,
    date   DATE         NOT NULL,
    login  VARCHAR(50)  NOT NULL,
    height DECIMAL(5, 1) NOT NULL COMMENT 'body height in cm',
    weight DECIMAL(5, 1) NOT NULL COMMENT 'body mass in kg',
    PRIMARY KEY (id),
    KEY idx_measurement_login (login)
);
