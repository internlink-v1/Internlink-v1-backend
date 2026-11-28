-- Phân bổ lại các ngành hệ mã 7480xxx về đúng 6 Khoa trực thuộc Trường CNTT&TT
-- và chuẩn hóa email BQL Khoa CNPM (từ qltt.cict@ctu.edu.vn -> qltt.cnpm@ctu.edu.vn).
-- Các câu lệnh đều an toàn khi chạy lại (idempotent).

UPDATE academic_programs ap
SET department_id = d.id,
    updated_at = NOW()
FROM (
    VALUES
        ('7480103', 'CNPM'),
        ('7480201', 'CNTT'),
        ('7480104', 'HTTT'),
        ('7480101', 'KHMT'),
        ('7480107', 'KHMT'),
        ('7480102', 'MMT'),
        ('7480202', 'MMT')
) AS mapping(program_code, dept_code)
JOIN departments d ON d.code = mapping.dept_code
WHERE ap.code = mapping.program_code
  AND ap.department_id IS DISTINCT FROM d.id;

UPDATE users
SET email = 'qltt.cnpm@ctu.edu.vn',
    updated_at = NOW()
WHERE email = 'qltt.cict@ctu.edu.vn'
  AND NOT EXISTS (SELECT 1 FROM users WHERE email = 'qltt.cnpm@ctu.edu.vn');

UPDATE users u
SET department_id = ap.department_id,
    updated_at = NOW()
FROM student_rosters sr
JOIN academic_programs ap ON ap.id = sr.program_id
WHERE sr.claimed_user_id = u.id
  AND u.role = 'STUDENT'
  AND u.department_id IS DISTINCT FROM ap.department_id;

UPDATE learning_agreements la
SET department_id = u.department_id,
    updated_at = NOW()
FROM users u
WHERE la.student_id = u.id
  AND u.department_id IS NOT NULL
  AND la.department_id IS DISTINCT FROM u.department_id;
