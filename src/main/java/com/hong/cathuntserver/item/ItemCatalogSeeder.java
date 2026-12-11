package com.hong.cathuntserver.item;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// 서버 시작 때 아이템 카탈로그(마스터)를 DB에 채운다. 이미 있는 code는 건너뛴다(재시작 중복 방지).
// ⚠️ 여기 code·가격·효과가 클라 ItemDef 및 아이템샵 카드와 같아야 한다(어긋나면 동기화가 깨짐).
// CatCatalogSeeder와 같은 패턴(서로 의존 없음).
@Component
public class ItemCatalogSeeder implements CommandLineRunner {

    private final ItemDefRepository items;

    public ItemCatalogSeeder(ItemDefRepository items) {
        this.items = items;
    }

    // MVP 아이템 6종. new ItemDef(code, 이름, 분류, 효과종류, 효과값, 가격, 정렬)
    //  - TIME_PLUS는 효과값이 '더할 초', 나머지는 '곱할 배수'.
    @Override
    public void run(String... args) {
        List<ItemDef> catalog = List.of(
            // 소모품(그 판 조작감, 클라 적용)
            new ItemDef("time_glass",  "마법의 모래시계", ItemCategory.CONSUMABLE, ItemEffectType.TIME_PLUS,   15, 15, 1),
            // 버프(보상 배수·전체 능력치)
            new ItemDef("exp_potion",  "경험치 물약",     ItemCategory.BUFF,       ItemEffectType.EXP_MUL,     2.0, 15, 2),
            new ItemDef("luck_paw2",   "행운의 발바닥 x2", ItemCategory.BUFF,       ItemEffectType.PAW_MUL,     2.0, 25, 3),
            new ItemDef("luck_paw3",   "행운의 발바닥 x3", ItemCategory.BUFF,       ItemEffectType.PAW_MUL,     3.0, 50, 4),
            new ItemDef("tuna_can",    "참치캔",           ItemCategory.BUFF,       ItemEffectType.ALL_STAT_MUL, 1.3, 15, 5)
        );
        for (ItemDef it : catalog) {
            if (!items.existsById(it.getCode())) {
                items.save(it);
            }
        }
    }
}
