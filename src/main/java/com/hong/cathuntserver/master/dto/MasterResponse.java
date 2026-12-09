package com.hong.cathuntserver.master.dto;

import java.util.List;

// 기준 데이터(GET /master, 모든 계정 공통). 앱 시작 때 한 번 받아 캐시한다.
public record MasterResponse(
    GachaDto gacha,
    PlayDto play,
    List<CatDto> cats
) {
    public record GachaDto(int cost, int dupeRefundPercent, WeightsDto weights) { }

    public record WeightsDto(int common, int rare, int legend) { }

    // 한 판 기준 수치(클라 HUD가 사냥 중 발바닥을 셀 때 쓴다. 실제 지갑 적립은 서버가 다시 계산).
    public record PlayDto(int pawPerCatch) { }

    public record CatDto(String code, String name, String rarity, int sortOrder,
                         int statSpeed, int statJump, int statAttack, int statExp, int statLuck) { }
}
