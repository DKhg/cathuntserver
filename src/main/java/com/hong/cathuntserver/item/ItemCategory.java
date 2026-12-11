package com.hong.cathuntserver.item;

// 아이템 분류. 클라 아이템샵 탭(소모품/버프)과 같다. '전체' 탭은 분류 없이 전부 보이는 것이라 enum에 없다.
public enum ItemCategory {
    CONSUMABLE,   // 소모품(그 판 조작감: 시간·속도)
    BUFF          // 버프(보상 배수·전체 능력치)
}
