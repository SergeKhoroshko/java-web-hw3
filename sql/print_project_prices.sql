-- Вартість кожного проєкту: тривалість у місяцях помножена на суму
-- зарплат усіх працівників проєкту. LEFT JOIN залишає в результаті
-- і проєкти без працівників — їх вартість нуль.
SELECT p.name AS name,
       DATEDIFF(MONTH, p.start_date, p.finish_date) * COALESCE(SUM(w.salary), 0) AS price
FROM project p
         LEFT JOIN project_worker pw ON pw.project_id = p.id
         LEFT JOIN worker w ON w.id = pw.worker_id
GROUP BY p.id, p.name, p.start_date, p.finish_date
ORDER BY price DESC, p.name;
