-- Initial data of the VIBE database (previously delivered from JSON files / test data in sprint 06).

USE vibe;

INSERT INTO statistic (name, iso3166, world_rank, total, male, female)
VALUES ('Austria', 'AT', 118, 25.4, 26.5, 24.4),
       ('Belgium', 'BE', 113, 25.5, 26.2, 24.7),
       ('Czechia', 'CZ', 55, 26.9, 27.8, 26.0),
       ('France', 'FR', 123, 25.3, 26.1, 24.6),
       ('Germany', 'DE', 79, 26.3, 27.0, 25.6),
       ('Hong Kong', 'HK', NULL, NULL, NULL, NULL),
       ('Italy', 'IT', 124, 25.3, 26.1, 24.5),
       ('Liechtenstein', 'LI', NULL, NULL, NULL, NULL),
       ('Spain', 'ES', 63, 26.7, 27.4, 26.0),
       ('Sweden', 'SE', 105, 25.8, 26.7, 24.9),
       ('Switzerland', 'CH', 125, 25.3, 26.7, 23.8),
       ('Taiwan', 'TW', NULL, NULL, NULL, NULL),
       ('Turkey', 'TR', 31, 27.8, 27.1, 28.5),
       ('United Kingdom', 'GB', 40, 27.3, 27.5, 27.1),
       ('United States', 'US', 20, 28.8, 28.8, 28.8),
       ('Vatican City', 'VA', NULL, NULL, NULL, NULL);

INSERT INTO category (name, subcategory, minimal, maximal, sort_order)
VALUES ('Underweight', 'very severely', NULL, 15.0, 1),
       ('Underweight', 'severely', 15.0, 16.0, 2),
       ('Underweight', 'moderately', 16.0, 17.0, 3),
       ('Underweight', 'slightly', 17.0, 18.5, 4),
       ('Normal', NULL, 18.5, 25.0, 5),
       ('Overweight', NULL, 25.0, 30.0, 6),
       ('Obese', 'moderately (class I)', 30.0, 35.0, 7),
       ('Obese', 'severely (class II)', 35.0, 40.0, 8),
       ('Obese', 'very severely (class III)', 40.0, NULL, 9);

INSERT INTO measurement (date, login, height, weight)
VALUES ('2025-12-01', 'felix', 180.0, 80.0),
       ('2025-12-01', 'beate', 150.0, 50.0),
       ('2025-12-08', 'felix', 180.0, 78.5),
       ('2025-12-08', 'beate', 150.0, 51.2),
       ('2025-12-15', 'chris', 172.5, 95.3),
       ('2025-12-22', 'felix', 180.0, 77.0),
       ('2025-12-22', 'dana', 165.0, 47.8);
