USE leave_management;

-- A test company
INSERT INTO company (name) VALUES ('Acme Corp');

-- Test employee #1: male, married, military status recorded
-- (can test Scheduled/Casual/Military leave, but NOT Maternity)
INSERT INTO employee (name, email, gender_id, hire_date, marital_status_id, military_status_id, company_id)
VALUES (
    'Ahmed Test',
    'ahmed.test@example.com',
    (SELECT id FROM gender WHERE name = 'Male'),
    '2023-01-15',
    (SELECT id FROM marital_status WHERE name = 'Married'),
    (SELECT id FROM military_status WHERE name = 'Completed'),
    (SELECT id FROM company WHERE name = 'Acme Corp')
);

-- Test employee #2: female, married, no military status
-- (can test Scheduled/Casual/Maternity leave, but NOT Military)
INSERT INTO employee (name, email, gender_id, hire_date, marital_status_id, military_status_id, company_id)
VALUES (
    'Salma Test',
    'salma.test@example.com',
    (SELECT id FROM gender WHERE name = 'Female'),
    '2023-03-01',
    (SELECT id FROM marital_status WHERE name = 'Married'),
    NULL,
    (SELECT id FROM company WHERE name = 'Acme Corp')
);

-- Leave balances for Ahmed (employee #1) - current year
INSERT INTO leave_balance (employee_id, leave_type_id, year, total_days)
VALUES (
    (SELECT id FROM employee WHERE email = 'ahmed.test@example.com'),
    (SELECT id FROM leave_type WHERE name = 'Scheduled Annual Leave'),
    YEAR(CURDATE()),
    14
);

INSERT INTO leave_balance (employee_id, leave_type_id, year, total_days)
VALUES (
    (SELECT id FROM employee WHERE email = 'ahmed.test@example.com'),
    (SELECT id FROM leave_type WHERE name = 'Casual Leave'),
    YEAR(CURDATE()),
    7
);

INSERT INTO leave_balance (employee_id, leave_type_id, year, total_days)
VALUES (
    (SELECT id FROM employee WHERE email = 'ahmed.test@example.com'),
    (SELECT id FROM leave_type WHERE name = 'Military Leave'),
    YEAR(CURDATE()),
    30
);

-- Leave balances for Salma (employee #2) - current year
INSERT INTO leave_balance (employee_id, leave_type_id, year, total_days)
VALUES (
    (SELECT id FROM employee WHERE email = 'salma.test@example.com'),
    (SELECT id FROM leave_type WHERE name = 'Scheduled Annual Leave'),
    YEAR(CURDATE()),
    14
);

INSERT INTO leave_balance (employee_id, leave_type_id, year, total_days)
VALUES (
    (SELECT id FROM employee WHERE email = 'salma.test@example.com'),
    (SELECT id FROM leave_type WHERE name = 'Casual Leave'),
    YEAR(CURDATE()),
    7
);

INSERT INTO leave_balance (employee_id, leave_type_id, year, total_days)
VALUES (
    (SELECT id FROM employee WHERE email = 'salma.test@example.com'),
    (SELECT id FROM leave_type WHERE name = 'Maternity Leave'),
    YEAR(CURDATE()),
    90
);

-- Quick check
SELECT e.name, e.email, lt.name AS leave_type, lb.total_days, lb.year
FROM leave_balance lb
JOIN employee e ON e.id = lb.employee_id
JOIN leave_type lt ON lt.id = lb.leave_type_id
ORDER BY e.name, lt.name;
