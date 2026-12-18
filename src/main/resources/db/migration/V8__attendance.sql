-- 일일 출석: wallet에 마지막 수령일 + 연속 일차 컬럼 추가. 기존 행은 null/0으로 남는다(안전).
-- 개발(ddl-auto)은 엔티티로 이미 생기므로 IF NOT EXISTS로 양쪽 안전.
ALTER TABLE wallet ADD COLUMN IF NOT EXISTS last_attendance_date date;
ALTER TABLE wallet ADD COLUMN IF NOT EXISTS attendance_streak integer NOT NULL DEFAULT 0;
