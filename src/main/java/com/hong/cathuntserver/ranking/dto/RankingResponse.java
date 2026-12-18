package com.hong.cathuntserver.ranking.dto;

import java.util.List;

// 랭킹 응답. 상위 N명 + 내 순위/기록. 클라는 이대로 표시만 한다.
public record RankingResponse(
    List<Entry> top,   // 상위 N명(순위 오름차순)
    Entry me           // 내 순위/기록(기록 없으면 rank=0)
) {
    public record Entry(int rank, String nickname, int value) { }
}
