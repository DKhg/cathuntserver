package com.hong.cathuntserver.master.dto;

import java.util.List;

// 기준 데이터(GET /master, 모든 계정 공통). 앱 시작 때 한 번 받아 캐시한다.
public record MasterResponse(
    GachaDto gacha,
    PlayDto play,
    List<CatDto> cats,
    List<ItemDto> items
) {
    public record GachaDto(int cost, int dupeRefundPercent, WeightsDto weights) { }

    public record WeightsDto(int common, int rare, int legend) { }

    // 한 판 기준 수치(클라 HUD가 사냥 중 발바닥·잡은 수를 셀 때 쓴다. 실제 지갑 적립은 서버가 다시 계산).
    // goldenCatchValue: 황금 1마리를 몇 마리로 칠지(HUD·결과의 '잡은 수' 황금 환산을 서버와 맞추기 위함).
    public record PlayDto(int pawPerCatch, int goldenCatchValue) { }

    public record CatDto(String code, String name, String rarity, int sortOrder,
                         int statSpeed, int statJump, int statAttack, int statExp, int statLuck) { }

    // 아이템 카탈로그 한 종류. 가격·효과의 원본은 서버. 클라는 아이콘·연출·폴백에만 쓴다.
    public record ItemDto(String code, String name, String category,
                          String effectType, double effectValue, int price, int sortOrder) { }
}
