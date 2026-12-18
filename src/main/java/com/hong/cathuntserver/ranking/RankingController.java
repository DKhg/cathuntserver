package com.hong.cathuntserver.ranking;

import com.hong.cathuntserver.auth.CurrentAccountId;
import com.hong.cathuntserver.ranking.dto.RankingResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 랭킹 조회. 토큰 필요. 상위 5명 + 내 순위를 서버가 계산해 돌려준다.
@RestController
@RequestMapping("/ranking")
public class RankingController {

    private final RankingService ranking;

    public RankingController(RankingService ranking) {
        this.ranking = ranking;
    }

    // GET /ranking/catch?stage=living — 스테이지별 '한 판 최고 잡은 수' 랭킹.
    @GetMapping("/catch")
    public RankingResponse catchRanking(@CurrentAccountId long accountId,
                                        @RequestParam String stage) {
        return ranking.catchRanking(accountId, stage);
    }

    // GET /ranking/level — 레벨 랭킹.
    @GetMapping("/level")
    public RankingResponse levelRanking(@CurrentAccountId long accountId) {
        return ranking.levelRanking(accountId);
    }
}
