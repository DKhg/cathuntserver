-- 스테이지별 '잡은 수' 랭킹을 위해 play_session에 stage 컬럼 추가.
-- 옛 행은 null로 남고(랭킹에서 제외), 이후 play/start가 "living"/"park"를 채운다.
-- 개발(ddl-auto)은 엔티티로 이미 생기므로 IF NOT EXISTS로 양쪽 안전.
ALTER TABLE play_session ADD COLUMN IF NOT EXISTS stage varchar(16);

-- 랭킹 집계(스테이지별 계정당 MAX(caught_count)) 가속용 인덱스.
CREATE INDEX IF NOT EXISTS idx_play_stage_reported
    ON play_session (stage, status);
