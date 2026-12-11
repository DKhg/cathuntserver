package com.hong.cathuntserver.item;

import com.hong.cathuntserver.auth.CurrentAccountId;
import com.hong.cathuntserver.item.dto.ShopBuyRequest;
import com.hong.cathuntserver.item.dto.ShopBuyResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 아이템 상점. 토큰 필요(Authorization: Bearer). 서버가 가격·차감·수량을 계산해 결과만 돌려준다.
@RestController
@RequestMapping("/shop")
public class ShopController {

    private final ShopService shop;

    public ShopController(ShopService shop) {
        this.shop = shop;
    }

    // POST /shop/buy — 내 계정으로 아이템 1개 구매. requestKey로 재전송을 멱등 처리한다.
    @PostMapping("/buy")
    public ShopBuyResponse buy(@CurrentAccountId long accountId, @Valid @RequestBody ShopBuyRequest req) {
        return shop.buy(accountId, req.itemCode(), req.requestKey());
    }
}
