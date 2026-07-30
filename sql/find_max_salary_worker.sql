-- Працівник (або працівники) з найбільшою зарплатою.
SELECT w.name   AS name,
       w.salary AS salary
FROM worker w
WHERE w.salary = (SELECT MAX(salary) FROM worker)
ORDER BY w.name;
