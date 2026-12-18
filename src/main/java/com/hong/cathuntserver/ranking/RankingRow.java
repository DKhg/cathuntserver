package com.hong.cathuntserver.ranking;

// 랭킹 집계 한 행(스프링 데이터 projection). 쿼리의 nickname·value 별칭과 이름이 같아야 매핑된다.
public interface RankingRow {
    String getNickname();
    int getValue();
}
