-- 블루냥(russianblue) 등급을 전설(LEGEND)에서 귀한(RARE)으로 내린다.
-- CatCatalogSeeder는 이미 있는 code를 건너뛰어(existsById) 운영 DB의 옛 등급을 고치지 못하므로,
-- 여기서 직접 바로잡는다. 행이 없으면(아직 안 심겼으면) 0건 처리 후 seeder가 RARE로 새로 넣는다.
-- 능력치(5/4/3/4/5)는 옛 값과 같아 건드리지 않는다.
UPDATE cat_def SET rarity = 'RARE' WHERE code = 'russianblue';
