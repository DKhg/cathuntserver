package com.hong.cathuntserver.item;

import com.hong.cathuntserver.item.dto.ShopBuyResponse;
import com.hong.cathuntserver.wallet.Wallet;
import com.hong.cathuntserver.wallet.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// 아이템 구매 본체. 가격 차감·수량 증가를 전부 서버가 계산한다(클라가 보낸 금액은 믿지 않는다).
@Service
public class ShopService {

    private final ItemDefRepository itemDefs;
    private final OwnedItemRepository ownedItems;
    private final ShopRequestRepository requests;
    private final WalletRepository wallets;

    public ShopService(ItemDefRepository itemDefs, OwnedItemRepository ownedItems,
                       ShopRequestRepository requests, WalletRepository wallets) {
        this.itemDefs = itemDefs;
        this.ownedItems = ownedItems;
        this.requests = requests;
        this.wallets = wallets;
    }

    // 아이템 1개 구매. @Transactional이라 차감·수량증가·기록이 전부 성공하거나 전부 취소된다.
    @Transactional
    public ShopBuyResponse buy(long accountId, String itemCode, String requestKey) {
        // 1) 멱등: 같은 요청 키로 이미 샀다면 새로 사지 않고 그때 결과를 그대로 돌려준다(중복 차감 방지).
        var already = requests.findByAccountIdAndRequestKey(accountId, requestKey);
        if (already.isPresent()) {
            var r = already.get();
            return new ShopBuyResponse(r.getItemCode(), r.getQuantityAfter(), r.getPawJellyLeft());
        }

        // 2) 카탈로그에 있는 아이템인지 확인(없는 code면 400).
        ItemDef def = itemDefs.findById(itemCode)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "없는 아이템입니다: " + itemCode));

        // 3) 지갑을 가져와 가격을 낼 수 있는지 본다. 모자라면 아무것도 바꾸지 않고 400(요청 키도 소모 안 함).
        Wallet wallet = wallets.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "지갑을 찾을 수 없습니다"));
        int price = def.getPrice();
        if (wallet.getPawJelly() < price) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "발바닥이 부족합니다");
        }

        // 4) 가격 차감 + 보유 수량 +1(없으면 새 행).
        wallet.addPawJelly(-price);
        OwnedItem owned = ownedItems.findByAccountIdAndItemCode(accountId, itemCode)
            .orElseGet(() -> ownedItems.save(new OwnedItem(accountId, itemCode, 0)));
        owned.addQuantity(1);

        // 5) 결과를 멱등 기록으로 남기고 돌려준다.
        requests.save(new ShopRequest(accountId, requestKey, itemCode, owned.getQuantity(), wallet.getPawJelly()));
        return new ShopBuyResponse(itemCode, owned.getQuantity(), wallet.getPawJelly());
    }
}
