-- Demonstration only: fictional records. Never run on a production database.
-- Demo database login matches the existing UI credentials: admin / admin123.
BEGIN;
INSERT INTO users (username, password_hash) VALUES
 ('admin', 'pbkdf2_sha256$600000$x5sigCQ5eORHu3vnCKnFNA==$kZHEOBS0XArhjrXcU8AdhSVjZ5qBxdXnFgB+eR8OVrc=') ON CONFLICT (username) DO NOTHING;

INSERT INTO patients (first_name,last_name,birth_date,contact_number,full_name,age,gender,address)
SELECT v.* FROM (VALUES ('Demo','Patient A',DATE '2004-05-10','09000000001','Demo Patient A',22,'Other','Demo Address'),
 ('Demo','Patient B',DATE '2003-09-12','09000000002','Demo Patient B',23,'Other','Demo Address')) v(first_name,last_name,birth_date,contact_number,full_name,age,gender,address)
WHERE NOT EXISTS (SELECT 1 FROM patients p WHERE p.contact_number=v.contact_number AND p.first_name=v.first_name AND p.last_name=v.last_name);

INSERT INTO doctors (first_name,last_name,birth_date,contact_number,specialization,full_name,age,gender,address)
SELECT v.* FROM (VALUES ('Demo','Doctor A',DATE '1985-02-15','09000000003','General Medicine','Demo Doctor A',41,'Other','Demo Address'),
 ('Demo','Doctor B',DATE '1987-08-25','09000000004','Family Medicine','Demo Doctor B',39,'Other','Demo Address')) v(first_name,last_name,birth_date,contact_number,specialization,full_name,age,gender,address)
WHERE NOT EXISTS (SELECT 1 FROM doctors d WHERE d.contact_number=v.contact_number AND d.first_name=v.first_name AND d.last_name=v.last_name);

-- Create a sample appointment for tomorrow without duplicating the slot on reruns.
INSERT INTO appointments (patient_id,doctor_id,appointment_date,appointment_time,status,priority_level)
SELECT p.patient_id,d.doctor_id,CURRENT_DATE + 1,TIME '08:00','PENDING','NORMAL'
FROM (SELECT patient_id FROM patients WHERE first_name='Demo' AND last_name='Patient A' AND contact_number='09000000001' ORDER BY patient_id LIMIT 1) p
CROSS JOIN (SELECT doctor_id FROM doctors WHERE first_name='Demo' AND last_name='Doctor A' AND contact_number='09000000003' ORDER BY doctor_id LIMIT 1) d
WHERE NOT EXISTS (SELECT 1 FROM appointments a WHERE a.patient_id=p.patient_id AND a.doctor_id=d.doctor_id AND a.appointment_date=CURRENT_DATE + 1 AND a.appointment_time=TIME '08:00')
ON CONFLICT DO NOTHING;
COMMIT;
