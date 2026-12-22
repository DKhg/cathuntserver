package com.hong.cathuntserver.play.dto;

// 보상형 광고 보너스 결과. 클라는 pawJelly(총 발바닥)만 화면에 반영하고, bonusPaw로 '+N' 연출만 한다.
// 이미 받은 판을 다시 요청하면(재전송) bonusPaw=0(추가 지급 없음), pawJelly는 현재 총액.
public record AdBonusResponse(int bonusPaw, long pawJelly) { }
