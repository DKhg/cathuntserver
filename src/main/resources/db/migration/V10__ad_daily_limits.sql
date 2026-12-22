-- 광고 보상 일일 제한 추적: 무료 뽑기(하루1회)·무료 아이템(하루3회).
-- 전부 nullable → 기존 행 안전, 개발(ddl-auto)·운영(Flyway) 양쪽 OK. IF NOT EXISTS로 중복 안전.
ALTER TABLE wallet ADD COLUMN IF NOT EXISTS last_free_gacha_date date;
ALTER TABLE wallet ADD COLUMN IF NOT EXISTS free_item_date date;
ALTER TABLE wallet ADD COLUMN IF NOT EXISTS free_item_count integer;
