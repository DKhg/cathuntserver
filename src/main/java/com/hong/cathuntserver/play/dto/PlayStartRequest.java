package com.hong.cathuntserver.play.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

// 한 판 시작 요청: 이번 판에 장착할 아이템 code들(최대 2, 없으면 빈 목록/생략 가능).
// 보유·배타(행운 x2/x3)·개수 검증은 서버가 한다. 조작감 효과는 클라가 그 판에 적용하고, 보상 배수·소비는 서버가 한다.
public record PlayStartRequest(
    @Size(max = 2, message = "장착은 최대 2개입니다") List<String> equipped,
    @Size(max = 16) String stage   // 어느 스테이지인지("living"/"park"). 스테이지별 랭킹용. 생략 가능
) {
    // equipped가 null로 와도(본문 없음) 빈 목록으로 다룬다.
    public List<String> equippedOrEmpty() {
        return equipped == null ? List.of() : equipped;
    }
}
