package com.hong.cathuntserver.ads;

import com.hong.cathuntserver.ads.dto.FreeItemResponse;
import com.hong.cathuntserver.gacha.GachaService;
import com.hong.cathuntserver.gacha.dto.GachaDrawResponse;
import com.hong.cathuntserver.item.ItemDef;
import com.hong.cathuntserver.item.ItemDefRepository;
import com.hong.cathuntserver.item.OwnedItem;
import com.hong.cathuntserver.item.OwnedItemRepository;
import com.hong.cathuntserver.wallet.Wallet;
import com.hong.cathuntserver.wallet.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// 광고 보상(보상형 광고 시청 뒤 지급). 하루 제한을 서버가 지키고 지급도 서버가 한다(클라는 요청만).
// shortcut: 클라가 '광고 봤다'고 보고하는 것만 믿는다(조작 가능). 정식 방어는 AdMob SSV 서버콜백으로 교체.
@Service
public class AdRewardService {

    // 하루 무료 아이템 지급 횟수 상한. shortcut: 상수(밸런스 단계서 조정). /me 잔여횟수 계산도 이 값을 쓴다.
    public static final int FREE_ITEM_PER_DAY = 3;

    // 일일 리셋 기준 시간대. 날짜가 바뀌면(한국 자정) 리셋한다(출석과 동일). /me 잔여횟수 계산도 이 값을 쓴다.
    public static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    private final WalletRepository wallets;
    private final GachaService gacha;
    private final ItemDefRepository itemDefs;
    private final OwnedItemRepository ownedItems;

    public AdRewardService(WalletRepository wallets, GachaService gacha,
                           ItemDefRepository itemDefs, OwnedItemRepository ownedItems) {
        this.wallets = wallets;
        this.gacha = gacha;
        this.itemDefs = itemDefs;
        this.ownedItems = ownedItems;
    }

    // 무료 뽑기 1회(하루 1회). 오늘 이미 받았으면 400. 지급은 GachaService.drawFree가 한다(비용 0).
    @Transactional
    public GachaDrawResponse claimFreeGacha(long accountId) {
        Wallet w = wallets.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "지갑을 찾을 수 없습니다"));
        LocalDate today = LocalDate.now(ZONE);
        if (today.equals(w.getLastFreeGachaDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "오늘 무료 뽑기를 이미 받았습니다");
        }
        GachaDrawResponse res = gacha.drawFree(accountId);
        w.setLastFreeGachaDate(today);
        return res;
    }

    // 랜덤 아이템 1개(하루 FREE_ITEM_PER_DAY회). 다 썼으면 400. 아이템은 카탈로그에서 균등 랜덤.
    @Transactional
    public FreeItemResponse claimFreeItem(long accountId) {
        Wallet w = wallets.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "지갑을 찾을 수 없습니다"));
        LocalDate today = LocalDate.now(ZONE);
        // 날이 바뀌었으면 카운트 리셋(오늘 기준으로만 센다).
        int used = (today.equals(w.getFreeItemDate()) && w.getFreeItemCount() != null) ? w.getFreeItemCount() : 0;
        if (used >= FREE_ITEM_PER_DAY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "오늘 무료 아이템을 모두 받았습니다");
        }
        List<ItemDef> all = itemDefs.findAll();
        if (all.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "지급할 아이템이 없습니다");
        }
        ItemDef pick = all.get(ThreadLocalRandom.current().nextInt(all.size()));
        OwnedItem owned = ownedItems.findByAccountIdAndItemCode(accountId, pick.getCode())
            .orElseGet(() -> ownedItems.save(new OwnedItem(accountId, pick.getCode(), 0)));
        owned.addQuantity(1);
        w.setFreeItemDate(today);
        w.setFreeItemCount(used + 1);
        int remaining = FREE_ITEM_PER_DAY - (used + 1);
        return new FreeItemResponse(pick.getCode(), pick.getName(), owned.getQuantity(), remaining);
    }
}
