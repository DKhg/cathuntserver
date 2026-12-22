package com.hong.cathuntserver.ads.dto;

// 광고 보상 '무료 아이템' 결과. 클라는 이 값만 화면에 반영한다(지급·수량은 서버가 계산).
public record FreeItemResponse(
    String itemCode,
    String itemName,
    int quantity,         // 지급 후 그 아이템 보유 수량
    int remainingToday    // 오늘 남은 무료 아이템 횟수
) { }
