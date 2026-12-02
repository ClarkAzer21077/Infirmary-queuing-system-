-- Demonstration only: fictional records. Never run on a production database.
BEGIN;
INSERT INTO users (username, password_hash) VALUES
 ('demo_staff', 'pbkdf2_sha256$600000$e5zGxLdMG5K4+Wf0oDqArg==$mwAXpwrJTj7sWKLSO/sCWqtsofVlkcPEJoJS4ebE1AY=') ON CONFLICT (username) DO NOTHING;

INSERT INTO patients (first_name,last_name,birth_date,contact_number)
SELECT v.* FROM (VALUES ('Demo','Patient A',DATE '2004-05-10','09000000001'),
 ('Demo','Patient B',DATE '2003-09-12','09000000002')) v(first_name,last_name,birth_date,contact_number)
WHERE NOT EXISTS (SELECT 1 FROM patients p WHERE p.contact_number=v.contact_number AND p.first_name=v.first_name AND p.last_name=v.last_name);

INSERT INTO doctors (first_name,last_name,birth_date,contact_number,specialization)
SELECT v.* FROM (VALUES ('Demo','Doctor A',DATE '1985-02-15','09000000003','General Medicine'),
 ('Demo','Doctor B',DATE '1987-08-25','09000000004','Family Medicine')) v(first_name,last_name,birth_date,contact_number,specialization)
WHERE NOT EXISTS (SELECT 1 FROM doctors d WHERE d.contact_number=v.contact_number AND d.first_name=v.first_name AND d.last_name=v.last_name);

-- Create one appointment for today, without duplicating the active slot on reruns.
INSERT INTO appointments (patient_id,doctor_id,appointment_date,appointment_time,status,priority_level)
SELECT p.patient_id,d.doctor_id,CURRENT_DATE,TIME '08:00','PENDING','NORMAL'
FROM (SELECT patient_id FROM patients WHERE first_name='Demo' AND last_name='Patient A' AND contact_number='09000000001' ORDER BY patient_id LIMIT 1) p
CROSS JOIN (SELECT doctor_id FROM doctors WHERE first_name='Demo' AND last_name='Doctor A' AND contact_number='09000000003' ORDER BY doctor_id LIMIT 1) d
WHERE NOT EXISTS (SELECT 1 FROM appointments a WHERE a.patient_id=p.patient_id AND a.doctor_id=d.doctor_id AND a.appointment_date=CURRENT_DATE AND a.appointment_time=TIME '08:00')
ON CONFLICT DO NOTHING;
COMMIT;
