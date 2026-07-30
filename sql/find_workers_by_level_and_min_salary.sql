-- Працівники заданого рівня із зарплатою не нижче вказаної.
-- Параметри: рівень, мінімальна зарплата.
SELECT w.name   AS name,
       w.level  AS level,
       w.salary AS salary
FROM worker w
WHERE w.level = ?
  AND w.salary >= ?
ORDER BY w.salary DESC, w.name;
