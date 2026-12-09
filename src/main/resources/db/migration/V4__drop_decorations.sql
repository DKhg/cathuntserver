-- 꾸미기(장식) 기능 제거: 장식 착용/보유/카탈로그 테이블을 완전히 삭제한다.
-- 클라이언트의 꾸미기 화면과 아이템샵 상품을 걷어냈고, 서버의 deco/shop 패키지도 삭제했다.
-- (방 꾸미기용 furniture_def·owned_furniture·room_placement는 별개라 남겨 둔다.)
-- 운영 DB엔 장식 데이터가 아직 없어 무해하고, 로컬 개발 DB를 깔끔히 정리한다.

DROP TABLE IF EXISTS cat_equip;
DROP TABLE IF EXISTS owned_decoration;
DROP TABLE IF EXISTS decoration_def;
