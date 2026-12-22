-- 보상형 광고 보너스: 한 판당 한 번만, 그 판 발바닥(paw_reward)만큼 추가 지급했는지 표시.
-- 기존 행은 false(아직 안 받음). 개발(ddl-auto)·운영(Flyway) 양쪽 안전하게 IF NOT EXISTS + DEFAULT.
ALTER TABLE play_session ADD COLUMN IF NOT EXISTS ad_bonus_granted boolean NOT NULL DEFAULT false;
