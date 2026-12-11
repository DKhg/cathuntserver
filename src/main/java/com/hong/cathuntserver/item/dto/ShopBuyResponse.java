package com.hong.cathuntserver.item.dto;

// 구매 결과: 산 아이템과 사고 난 뒤 보유 수량·남은 발바닥. 클라는 이 값만 화면에 반영한다.
public record ShopBuyResponse(
    String itemCode,
    int quantity,       // 사고 난 뒤 그 아이템 보유 수량
    long pawJellyLeft   // 사고 난 뒤 남은 발바닥
) { }
