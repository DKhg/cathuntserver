-- 고양이별 능력치(스피드·점프·공격범위·경험치·행운, 각 1~5)를 cat_def에 추가한다.
-- 서버가 이 값의 원본이고 GET /master로 내려준다. 값을 바꾸면 클라 도감이 그대로 따라온다.
-- 기존 행(운영 DB의 7마리)은 아래 UPDATE로 채운다. 새 DB는 CatCatalogSeeder가 같은 값으로 넣는다.

ALTER TABLE cat_def
    ADD COLUMN stat_speed  integer NOT NULL DEFAULT 2,
    ADD COLUMN stat_jump   integer NOT NULL DEFAULT 2,
    ADD COLUMN stat_attack integer NOT NULL DEFAULT 2,
    ADD COLUMN stat_exp    integer NOT NULL DEFAULT 2,
    ADD COLUMN stat_luck   integer NOT NULL DEFAULT 2;

-- code별 능력치 (스피드, 점프, 공격범위, 경험치, 행운)
UPDATE cat_def SET stat_speed=2, stat_jump=2, stat_attack=2, stat_exp=2, stat_luck=2 WHERE code='cheese';
UPDATE cat_def SET stat_speed=2, stat_jump=2, stat_attack=2, stat_exp=2, stat_luck=4 WHERE code='calico';
UPDATE cat_def SET stat_speed=3, stat_jump=4, stat_attack=1, stat_exp=2, stat_luck=2 WHERE code='white';
UPDATE cat_def SET stat_speed=2, stat_jump=1, stat_attack=4, stat_exp=3, stat_luck=2 WHERE code='graytabby';
UPDATE cat_def SET stat_speed=2, stat_jump=2, stat_attack=2, stat_exp=5, stat_luck=4 WHERE code='scottishfold';
UPDATE cat_def SET stat_speed=5, stat_jump=5, stat_attack=2, stat_exp=2, stat_luck=1 WHERE code='bengal';
UPDATE cat_def SET stat_speed=4, stat_jump=4, stat_attack=5, stat_exp=4, stat_luck=3 WHERE code='siamese';
