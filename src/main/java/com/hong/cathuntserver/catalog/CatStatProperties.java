package com.hong.cathuntserver.catalog;

import org.springframework.boot.context.properties.ConfigurationProperties;

// 고양이 능력치 중 보상 쪽(경험치·행운)을 서버가 적용할 때 쓰는 세기(application.yaml의 app.cat-stat.*).
// 조작감 3종(스피드·점프·공격범위)은 클라가 CatStats.ToMultiplier로 적용하고, 여기서는 다루지 않는다.
@ConfigurationProperties(prefix = "app.cat-stat")
public record CatStatProperties(
    double expPercentPerPoint,   // 경험치 스탯 1칸당 경험치 보상 증감 비율
    double luckPercentPerPoint   // 행운 스탯 1칸당 귀한·전설 가중치 증감 비율
) {
    // 스탯(1~5, 기준 2)을 배수로 바꾼다. 2→1.0배, 1칸당 ±percentPerPoint. (클라 CatStats.ToMultiplier와 같은 규칙)
    public static double multiplier(int stat, double percentPerPoint) {
        int s = stat <= 0 ? 2 : Math.min(stat, 5);
        return 1.0 + (s - 2) * percentPerPoint;
    }
}
