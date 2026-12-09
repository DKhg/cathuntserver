-- 장식 카탈로그 전면 교체(Nyang_Accessories_15).
-- 기존 장식 정의/보유/착용 데이터를 비운다. 서버 시작 시 DecorationCatalogSeeder가 새 15종을 다시 채운다.
-- 운영 DB에는 장식 데이터가 아직 없어 이 DELETE들은 무해하다(로컬 개발 DB 정리용).

DELETE FROM cat_equip;
DELETE FROM owned_decoration;
DELETE FROM decoration_def;
