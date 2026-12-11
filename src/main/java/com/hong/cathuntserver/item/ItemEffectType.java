package com.hong.cathuntserver.item;

// 아이템 효과 종류. 효과를 '누가 적용하느냐'를 가른다.
//  - 조작감(TIME_PLUS·SPEED_MUL): 클라가 그 판에 적용(서버는 저장·전달만).
//  - 보상(EXP_MUL·PAW_MUL): 서버가 /play/report에서 보상에 곱한다.
//  - ALL_STAT_MUL(참치캔): 전체 능력치 배수 — 클라가 스피드·점프·범위에, 서버가 경험치·행운에 적용.
// effect_value의 뜻은 종류마다 다르다: TIME_PLUS=더할 초, 나머지=곱할 배수(예 1.3, 2.0).
public enum ItemEffectType {
    TIME_PLUS,      // 사냥 시간 +N초 (클라)
    SPEED_MUL,      // 이동 속도 ×배수 (클라)
    EXP_MUL,        // 경험치 보상 ×배수 (서버)
    PAW_MUL,        // 발바닥 보상 ×배수 (서버)
    ALL_STAT_MUL    // 전체 능력치 ×배수 (클라 스피드·점프·범위 + 서버 경험치·행운)
}
