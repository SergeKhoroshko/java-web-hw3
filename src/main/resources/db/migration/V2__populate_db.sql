-- ============================================================
--  V2 — наповнення таблиць тестовими даними.
--  Виконується один раз після V1, тому попереднє очищення
--  таблиць не потрібне.
--
--  Ідентифікатори задані явно, щоб зв'язки були передбачуваними.
--  Наприкінці перезапускаємо лічильники IDENTITY, інакше перший
--  же INSERT без явного id зіткнувся б з уже зайнятим ключем.
-- ============================================================

INSERT INTO client (id, name) VALUES
    (1, 'Nordwind Logistics'),
    (2, 'Kyiv Digital Bank'),
    (3, 'Aurora Retail'),
    (4, 'Helios Energy'),
    (5, 'Meridian Insurance');

INSERT INTO worker (id, name, birthday, level, salary) VALUES
    (1,  'Olena Kravets',    DATE '1988-03-14', 'Senior',  9200),
    (2,  'Andrii Bondar',    DATE '1995-11-02', 'Middle',  5400),
    (3,  'Iryna Melnyk',     DATE '2001-06-30', 'Junior',  2600),
    (4,  'Petro Shevchenko', DATE '1979-01-21', 'Senior', 11000),
    (5,  'Sofiia Tkachenko', DATE '1999-09-08', 'Middle',  5100),
    (6,  'Maksym Rudenko',   DATE '2003-04-17', 'Trainee',  1200),
    (7,  'Kateryna Lysenko', DATE '1992-12-05', 'Senior',  8700),
    (8,  'Dmytro Koval',     DATE '1997-07-23', 'Middle',  5800),
    (9,  'Nazar Hrytsenko',  DATE '2000-02-11', 'Junior',  3000),
    (10, 'Yuliia Savchenko', DATE '1985-08-19', 'Senior',  9900);

INSERT INTO project (id, name, client_id, start_date, finish_date) VALUES
    (1, 'Fleet Tracking Platform',  1, DATE '2024-01-15', DATE '2024-11-15'),
    (2, 'Warehouse Automation',     1, DATE '2024-05-01', DATE '2025-02-01'),
    (3, 'Customs Document Portal',  1, DATE '2025-03-10', DATE '2025-09-10'),
    (4, 'Mobile Banking App',       2, DATE '2024-02-01', DATE '2025-08-01'),
    (5, 'Fraud Detection Service',  2, DATE '2025-01-20', DATE '2025-07-20'),
    (6, 'Loyalty Programme',        3, DATE '2024-09-01', DATE '2025-03-01'),
    (7, 'Smart Grid Dashboard',     4, DATE '2024-06-12', DATE '2025-06-12'),
    (8, 'Claims Processing System', 5, DATE '2025-02-03', DATE '2025-10-03');

INSERT INTO project_worker (project_id, worker_id) VALUES
    (1, 1), (1, 2), (1, 3),
    (2, 2), (2, 6),
    (3, 3), (3, 5), (3, 9),
    (4, 1), (4, 4), (4, 7), (4, 8),
    (5, 4), (5, 10),
    (6, 5), (6, 8), (6, 9),
    (7, 7), (7, 10),
    (8, 2), (8, 6), (8, 9);

ALTER TABLE client ALTER COLUMN id RESTART WITH 6;
ALTER TABLE worker ALTER COLUMN id RESTART WITH 11;
ALTER TABLE project ALTER COLUMN id RESTART WITH 9;
