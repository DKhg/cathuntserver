package com.hong.cathuntserver.catalog;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// 서버 시작 때 고양이 카탈로그(마스터)를 DB에 채운다. 이미 있으면 건너뛴다.
// id·등급은 Unity GachaConfig.asset과 동일하게 맞췄다(어긋나면 클라 동기화가 깨짐).
@Component
public class CatCatalogSeeder implements CommandLineRunner {

    private final CatDefRepository cats;

    public CatCatalogSeeder(CatDefRepository cats) {
        this.cats = cats;
    }

    // CommandLineRunner라서 서버가 다 뜬 직후 이 run()이 한 번 자동 실행된다.
    // MVP 8마리를 넣되, 이미 있는 code는 건너뛰어 재시작 때 중복/덮어쓰기를 막는다.
    // ⚠️ 여기 목록이 Unity GachaConfig.asset과 "정확히 같은 8종"이어야 한다. 예전엔 12마리였는데,
    //    목록이 많으면 서버 재시작 때마다 빠진 고양이를 도로 넣어 뽑기에 7종 밖 고양이가 나온다.
    @Override
    public void run(String... args) {
        // new CatDef(code, 이름, 등급, 정렬, 스피드, 점프, 공격범위, 경험치, 행운)
        List<CatDef> catalog = List.of(
            // 흔한 냥 4
            new CatDef("cheese",       "치즈냥", Rarity.COMMON, 1, 2, 2, 2, 2, 2),
            new CatDef("calico",       "삼색냥", Rarity.COMMON, 2, 2, 2, 2, 2, 4),
            new CatDef("white",        "흰둥냥", Rarity.COMMON, 3, 3, 4, 1, 2, 2),
            new CatDef("graytabby",    "회색냥", Rarity.COMMON, 4, 2, 1, 4, 3, 2),
            // 귀한 냥 3 (블루냥이 전설에서 귀한으로 내려옴)
            new CatDef("scottishfold", "스코냥", Rarity.RARE,   5, 2, 2, 2, 5, 4),
            new CatDef("bengal",       "벵갈냥", Rarity.RARE,   6, 5, 5, 2, 2, 1),
            new CatDef("russianblue",  "블루냥", Rarity.RARE,   7, 5, 4, 3, 4, 5),
            // 전설의 냥 6 (샴 + 테마 5마리) — 테마도 일반 뽑기 SSR로 편입. 능력치 합은 전부 19로 통일.
            new CatDef("siamese",      "샴냥",   Rarity.LEGEND, 8,  4, 4, 4, 4, 3),
            new CatDef("santa",   "산타냥",     Rarity.LEGEND, 9,  3, 3, 3, 5, 5),
            new CatDef("rudolph", "루돌프냥",   Rarity.LEGEND, 10, 5, 5, 4, 2, 3),
            new CatDef("shark",   "상어냥",     Rarity.LEGEND, 11, 4, 3, 5, 4, 3),
            new CatDef("bat",     "배트냥",     Rarity.LEGEND, 12, 3, 5, 5, 3, 3),
            new CatDef("action",  "액션가면냥", Rarity.LEGEND, 13, 4, 3, 4, 3, 5)
        );
        for (CatDef c : catalog) {
            if (!cats.existsById(c.getCode())) {
                cats.save(c);
            }
        }
    }
}
