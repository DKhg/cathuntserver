package com.hong.cathuntserver.auth.dto;

// 게스트 로그인 응답: 계정 ID, 로그인 토큰, 이번에 새로 만든 계정인지, 가입 선물 발바닥(신규면 지급액, 기존 로그인이면 0).
public record GuestLoginResponse(
    long accountId,
    String token,
    boolean isNew,
    long signupBonus
) { }
