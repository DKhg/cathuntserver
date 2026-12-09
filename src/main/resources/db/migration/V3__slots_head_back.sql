-- 장식 자리 개편: 얼굴(FACE)·목(NECK) 제거, 머리(HEAD)+등(BACK)만 사용.
-- 기존 얼굴·목 데이터를 지우고, slot 체크 제약을 (HEAD,BACK)으로 교체한다.
-- 운영 DB엔 장식 데이터가 아직 없어 DELETE는 무해(로컬 개발 DB 정리용). 제약 교체는 공통 적용.

-- 1) 얼굴·목 장식/보유/착용 삭제 (제약 교체 전에 위반 행 제거)
DELETE FROM cat_equip WHERE slot IN ('FACE', 'NECK');
DELETE FROM owned_decoration WHERE decoration_code IN (SELECT code FROM decoration_def WHERE slot IN ('FACE', 'NECK'));
DELETE FROM decoration_def WHERE slot IN ('FACE', 'NECK');

-- 2) slot 체크 제약 교체: HEAD/FACE/NECK -> HEAD/BACK
ALTER TABLE decoration_def DROP CONSTRAINT IF EXISTS decoration_def_slot_check;
ALTER TABLE decoration_def ADD CONSTRAINT decoration_def_slot_check CHECK (slot IN ('HEAD', 'BACK'));

ALTER TABLE cat_equip DROP CONSTRAINT IF EXISTS cat_equip_slot_check;
ALTER TABLE cat_equip ADD CONSTRAINT cat_equip_slot_check CHECK (slot IN ('HEAD', 'BACK'));
