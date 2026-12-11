package com.hong.cathuntserver.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 아이템 구매 요청: 살 아이템 code와 멱등 키. 가격·차감은 서버가 계산하므로 금액은 보내지 않는다.
public record ShopBuyRequest(
    @NotBlank @Size(max = 32) String itemCode,
    @NotBlank @Size(max = 64) String requestKey
) { }
