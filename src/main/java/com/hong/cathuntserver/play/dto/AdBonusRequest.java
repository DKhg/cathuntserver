package com.hong.cathuntserver.play.dto;

import jakarta.validation.constraints.NotBlank;

// 보상형 광고 보너스 요청. 어느 판에 대한 보너스인지 playId로 가린다(그 판당 한 번만 지급).
public record AdBonusRequest(@NotBlank String playId) { }
