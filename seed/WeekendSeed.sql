USE leave_management;

-- Day numbering convention: 0=Sunday, 1=Monday, 2=Tuesday, 3=Wednesday, 4=Thursday, 5=Friday, 6=Saturday

-- Companies
INSERT INTO company (name) VALUES ('IBM');
INSERT INTO company (name) VALUES ('ENZOM');
INSERT INTO company (name) VALUES ('Microsoft');

-- IBM: weekend is Thursday only
INSERT INTO week_end_day (company_id, day_index)
VALUES ((SELECT id FROM company WHERE name = 'IBM'), 4);

-- ENZOM: weekend is Friday and Saturday
INSERT INTO week_end_day (company_id, day_index)
VALUES ((SELECT id FROM company WHERE name = 'ENZOM'), 5);

INSERT INTO week_end_day (company_id, day_index)
VALUES ((SELECT id FROM company WHERE name = 'ENZOM'), 6);

-- Microsoft: weekend is Sunday only
INSERT INTO week_end_day (company_id, day_index)
VALUES ((SELECT id FROM company WHERE name = 'Microsoft'), 0);

-- Quick check
SELECT c.name AS company, w.day_index,
       CASE w.day_index
           WHEN 0 THEN 'Sunday'
           WHEN 1 THEN 'Monday'
           WHEN 2 THEN 'Tuesday'
           WHEN 3 THEN 'Wednesday'
           WHEN 4 THEN 'Thursday'
           WHEN 5 THEN 'Friday'
           WHEN 6 THEN 'Saturday'
       END AS day_name
FROM week_end_day w
JOIN company c ON c.id = w.company_id
ORDER BY c.name, w.day_index;
