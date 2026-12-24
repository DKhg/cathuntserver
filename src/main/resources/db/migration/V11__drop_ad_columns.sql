-- 광고(AdMob) 제거: 보상형 광고 보너스·무료 뽑기·무료 아이템 기능을 전부 걷어냈다.
-- 그에 딸린 DB 컬럼도 지운다. IF EXISTS로 중복 실행 안전.
ALTER TABLE play_session DROP COLUMN IF EXISTS ad_bonus_granted;
ALTER TABLE wallet DROP COLUMN IF EXISTS last_free_gacha_date;
ALTER TABLE wallet DROP COLUMN IF EXISTS free_item_date;
ALTER TABLE wallet DROP COLUMN IF EXISTS free_item_count;
