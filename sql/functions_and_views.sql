USE leave_management;

DROP FUNCTION IF EXISTS fn_working_days;

DELIMITER $$

CREATE FUNCTION fn_working_days(p_company_id INT, p_start DATE, p_end DATE)
    RETURNS INT
    DETERMINISTIC
    READS SQL DATA
BEGIN
    DECLARE v_day DATE;
    DECLARE v_count INT DEFAULT 0;
    DECLARE v_dow INT;

    SET v_day = p_start;

    WHILE v_day <= p_end DO
            SET v_dow = DAYOFWEEK(v_day) - 1;

            IF NOT EXISTS (
                SELECT 1 FROM week_end_day
                WHERE company_id = p_company_id AND day_index = v_dow
            )
                AND NOT EXISTS (
                    SELECT 1 FROM holiday
                    WHERE company_id = p_company_id AND date = v_day
                )
            THEN
                SET v_count = v_count + 1;
            END IF;

            SET v_day = DATE_ADD(v_day, INTERVAL 1 DAY);
        END WHILE;

    RETURN v_count;
END$$

DELIMITER ;

-- Quick check
SELECT fn_working_days(
               (SELECT company_id FROM employee WHERE email = 'ahmed.test@example.com'),
               '2026-09-01', '2026-09-10'
       ) AS working_days_sample;