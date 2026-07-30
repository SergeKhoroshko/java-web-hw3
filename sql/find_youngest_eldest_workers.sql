-- Наймолодший і найстарший працівники.
-- Найбільша дата народження = наймолодший, найменша = найстарший.
SELECT 'YOUNGEST' AS type, w.name AS name, w.birthday AS birthday
FROM worker w
WHERE w.birthday = (SELECT MAX(birthday) FROM worker)
UNION ALL
SELECT 'ELDEST' AS type, w.name AS name, w.birthday AS birthday
FROM worker w
WHERE w.birthday = (SELECT MIN(birthday) FROM worker)
ORDER BY type, name;
