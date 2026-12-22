package com.hong.cathuntserver.ads;

import com.hong.cathuntserver.ads.dto.FreeItemResponse;
import com.hong.cathuntserver.auth.CurrentAccountId;
import com.hong.cathuntserver.gacha.dto.GachaDrawResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 광고 보상 엔드포인트(보상형 광고 시청 완료 후 호출). 토큰 필요. 하루 제한·지급은 서버가 계산한다.
@RestController
@RequestMapping("/ads")
public class AdRewardController {

    private final AdRewardService ads;

    public AdRewardController(AdRewardService ads) {
        this.ads = ads;
    }

    // POST /ads/free-gacha — 무료 뽑기 1회(하루 1회).
    @PostMapping("/free-gacha")
    public GachaDrawResponse freeGacha(@CurrentAccountId long accountId) {
        return ads.claimFreeGacha(accountId);
    }

    // POST /ads/free-item — 랜덤 아이템 1개(하루 3회).
    @PostMapping("/free-item")
    public FreeItemResponse freeItem(@CurrentAccountId long accountId) {
        return ads.claimFreeItem(accountId);
    }
}
