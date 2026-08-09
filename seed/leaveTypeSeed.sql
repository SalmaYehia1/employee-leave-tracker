USE leave_management;

-- Lookup values
INSERT INTO gender (name) VALUES ('Male'), ('Female');
INSERT INTO marital_status (name) VALUES ('Single'), ('Married');
INSERT INTO military_status (name) VALUES ('Exempt'), ('Completed'), ('Postponed');

INSERT INTO leave_type (name, max_days, gender_restriction_id)
VALUES ('Scheduled Annual Leave', 14, NULL);

INSERT INTO leave_type (name, max_days, gender_restriction_id)
VALUES ('Casual Leave', 7, NULL);

INSERT INTO leave_type (name, max_days, gender_restriction_id)
VALUES ('Maternity Leave', 90, (SELECT id FROM gender WHERE name = 'Female'));

INSERT INTO leave_type (name, max_days, gender_restriction_id)
VALUES ('Military Leave', 30, (SELECT id FROM gender WHERE name = 'Male'));

SELECT * FROM leave_type;