package com.hong.cathuntserver.master;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

// 뽑기 기준 데이터(application.yaml의 app.gacha.*). 서버가 원본으로 들고 있는다.
@ConfigurationProperties(prefix = "app.gacha")
public record GachaProperties(
    int cost,
    int dupeRefundPercent,
    Weights weights,
    // 고양이별 추첨 가중치(code→가중치). 같은 등급 안에서 이 비율로 뽑는다. 없는 고양이는 1(균등).
    // 예: 전설에 russianblue=3, siamese=2 → 전설 5% 안에서 3%:2%로 쪼갠다(등급 총합은 안 변함 → 화면 표시 그대로).
    Map<String, Integer> catWeights
) {
    // 등급별 확률 가중치(흔한/귀한/전설). 합이 100일 필요는 없고 비율로 쓴다.
    public record Weights(int common, int rare, int legend) { }
}
