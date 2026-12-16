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

INSERT INTO category (id, name, sort_order)
VALUES (1, 'Underweight', 1),
       (2, 'Normal', 2),
       (3, 'Overweight', 3),
       (4, 'Obese', 4);

INSERT INTO category_range (category_id, subcategory, minimal, maximal, sort_order)
VALUES (1, 'very severely', NULL, 15.0, 1),
       (1, 'severely', 15.0, 16.0, 2),
       (1, 'moderately', 16.0, 17.0, 3),
       (1, 'slightly', 17.0, 18.5, 4),
       (2, NULL, 18.5, 25.0, 5),
       (3, NULL, 25.0, 30.0, 6),
       (4, 'moderately (class I)', 30.0, 35.0, 7),
       (4, 'severely (class II)', 35.0, 40.0, 8),
       (4, 'very severely (class III)', 40.0, NULL, 9);

-- Test users, all with the password "vibe2026" (hashed with PBKDF2-HMAC-SHA256, 600'000 iterations,
-- each with its own random 16 byte salt).
INSERT INTO user (id, firstname, lastname, login, password, salt)
VALUES (1, 'Felix', 'Muster', 'felix', UNHEX('BDD22487416342687F098D97F70815598F9FC4D7B4A90936DBE19D4BA4EADC68'), UNHEX('822C114E40BE16B468A96AA076C2BE1F')),
       (2, 'Beate', 'Beispiel', 'beate', UNHEX('944976C42486AB22C0C6870886C92DA1261BFF27A4776E392979440DC8FD2B27'), UNHEX('AB103915A7DC319025684F4704CC0C64')),
       (3, 'Chris', 'Meier', 'chris', UNHEX('CA1EDA800F89FFBD64A3C55CAFF5D90A2AF7F760AD8CB447D415DB435675B833'), UNHEX('57157C8B7E64DE3CAAF886B74F1DB9F6')),
       (4, 'Dana', 'Keller', 'dana', UNHEX('FD96780451F2FB510C980B1281FB4304A33910D08D099132FF2A4ED120FA60EE'), UNHEX('B90261EC6781DF6B97063227380078C5'));

INSERT INTO measurement (date, user_id, height, weight)
VALUES ('2025-12-01', 1, 180.0, 80.0),
       ('2025-12-01', 2, 150.0, 50.0),
       ('2025-12-08', 1, 180.0, 78.5),
       ('2025-12-08', 2, 150.0, 51.2),
       ('2025-12-15', 3, 172.5, 95.3),
       ('2025-12-22', 1, 180.0, 77.0),
       ('2025-12-22', 4, 165.0, 47.8);
