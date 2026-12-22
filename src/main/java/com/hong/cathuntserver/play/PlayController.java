package com.hong.cathuntserver.play;

import com.hong.cathuntserver.auth.CurrentAccountId;
import com.hong.cathuntserver.play.dto.AdBonusRequest;
import com.hong.cathuntserver.play.dto.AdBonusResponse;
import com.hong.cathuntserver.play.dto.PlayReportRequest;
import com.hong.cathuntserver.play.dto.PlayReportResponse;
import com.hong.cathuntserver.play.dto.PlayStartRequest;
import com.hong.cathuntserver.play.dto.PlayStartResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 한 판 시작/보고. 둘 다 토큰 필요. 보상은 서버가 계산한다.
@RestController
@RequestMapping("/play")
public class PlayController {

    private final PlayService play;

    // 서비스를 주입받는다.
    public PlayController(PlayService play) {
        this.play = play;
    }

    // POST /play/start — 한 판 시작. 장착 아이템(최대 2)을 받아 검증·기록하고 플레이 ID를 돌려준다(사냥 들어갈 때 호출).
    // 본문은 선택: 아무것도 장착 안 하면 생략 가능. @Valid로 개수(≤2)를 검증하고, 보유·배타는 서비스가 본다.
    @PostMapping("/start")
    public PlayStartResponse start(@CurrentAccountId long accountId,
                                   @Valid @RequestBody(required = false) PlayStartRequest req) {
        return play.start(accountId,
            req == null ? java.util.List.of() : req.equippedOrEmpty(),
            req == null ? null : req.stage());
    }

    // POST /play/report — 한 판 결과 보고. 플레이 ID로 보상을 한 번만 반영한다(사냥 끝날 때 호출).
    @PostMapping("/report")
    public PlayReportResponse report(@CurrentAccountId long accountId, @Valid @RequestBody PlayReportRequest req) {
        return play.report(accountId, req.playId(), req.caughtCount(), req.goldenCount());
    }

    // POST /play/ad-bonus — 보상형 광고 시청 완료 후 호출. 그 판 발바닥만큼 한 번 더 지급(한 판당 한 번).
    @PostMapping("/ad-bonus")
    public AdBonusResponse adBonus(@CurrentAccountId long accountId, @Valid @RequestBody AdBonusRequest req) {
        return play.grantAdBonus(accountId, req.playId());
    }
}
