-- Найдовший проєкт: тривалість у місяцях між стартом і завершенням.
SELECT p.name                                        AS name,
       DATEDIFF(MONTH, p.start_date, p.finish_date)  AS month_count
FROM project p
ORDER BY month_count DESC, p.name
LIMIT 1;
