-- Проєкти конкретного клієнта. Параметр: назва клієнта.
SELECT p.name        AS name,
       p.start_date  AS start_date,
       p.finish_date AS finish_date
FROM project p
         JOIN client c ON c.id = p.client_id
WHERE c.name = ?
ORDER BY p.start_date, p.name;
