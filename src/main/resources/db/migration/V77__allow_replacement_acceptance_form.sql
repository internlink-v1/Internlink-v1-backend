-- Cho phép sinh viên nộp lại Phiếu tiếp nhận thay thế trong cùng kỳ thực tập
-- khi lần thực tập trước bị chấm dứt (TERMINATED) hoặc chuyển đơn vị (TRANSFERRED).

ALTER TABLE student_found_applications
    DROP CONSTRAINT IF EXISTS uq_student_found_term_student;

ALTER TABLE student_found_applications
    ADD COLUMN superseded_at TIMESTAMPTZ,
    ADD COLUMN replaces_application_id UUID REFERENCES student_found_applications(id) ON DELETE SET NULL;

CREATE UNIQUE INDEX uq_student_found_term_student_active
    ON student_found_applications(term_id, student_id)
    WHERE superseded_at IS NULL;

-- Đánh dấu các phiếu gắn với placement đã kết thúc/chuyển đơn vị trước đây là đã được thay thế.
UPDATE student_found_applications sfa
SET superseded_at = COALESCE(sfa.superseded_at, NOW())
WHERE sfa.superseded_at IS NULL
  AND (
      EXISTS (
          SELECT 1 FROM internship_placements ip
          WHERE ip.student_found_application_id = sfa.id
            AND ip.status IN ('TERMINATED', 'TRANSFERRED')
      )
      OR (
          sfa.agreement_id IS NOT NULL
          AND EXISTS (
              SELECT 1 FROM internship_placements ip
              WHERE ip.agreement_id = sfa.agreement_id
                AND ip.status IN ('TERMINATED', 'TRANSFERRED')
          )
      )
  );
