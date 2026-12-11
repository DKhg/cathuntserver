package com.hong.cathuntserver.item;

import jakarta.persistence.*;

// 전체 아이템 카탈로그(마스터 데이터, 모든 계정 공통). GET /master로 내려준다.
// code는 Unity 클라의 ItemDef와 반드시 같아야 한다(예: "time_glass").
// 가격·효과의 원본은 여기(서버)다. 클라의 ItemDef는 아이콘·연출·폴백용.
@Entity
@Table(name = "item_def")
public class ItemDef {

    @Id
    @Column(name = "code", length = 32)
    private String code;

    @Column(name = "name", nullable = false, length = 32)
    private String name;          // 화면 이름(예: 마법의 모래시계)

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 16)
    private ItemCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "effect_type", nullable = false, length = 16)
    private ItemEffectType effectType;

    @Column(name = "effect_value", nullable = false)
    private double effectValue;   // TIME_PLUS=더할 초, 그 외=곱할 배수

    @Column(name = "price", nullable = false)
    private int price;            // 분홍 발바닥 가격

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;        // 상점/인벤 정렬 순서

    protected ItemDef() { }

    public ItemDef(String code, String name, ItemCategory category,
                   ItemEffectType effectType, double effectValue, int price, int sortOrder) {
        this.code = code;
        this.name = name;
        this.category = category;
        this.effectType = effectType;
        this.effectValue = effectValue;
        this.price = price;
        this.sortOrder = sortOrder;
    }

    // 값 읽기용 getter(서비스가 응답·계산에 쓴다).
    public String getCode() { return code; }
    public String getName() { return name; }
    public ItemCategory getCategory() { return category; }
    public ItemEffectType getEffectType() { return effectType; }
    public double getEffectValue() { return effectValue; }
    public int getPrice() { return price; }
    public int getSortOrder() { return sortOrder; }
}
