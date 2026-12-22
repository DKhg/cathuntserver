package com.hong.cathuntserver.play;

import com.hong.cathuntserver.account.Account;
import com.hong.cathuntserver.account.AccountRepository;
import com.hong.cathuntserver.catalog.CatDef;
import com.hong.cathuntserver.catalog.CatDefRepository;
import com.hong.cathuntserver.catalog.CatStatProperties;
import com.hong.cathuntserver.item.ItemDef;
import com.hong.cathuntserver.item.ItemDefRepository;
import com.hong.cathuntserver.item.ItemEffectType;
import com.hong.cathuntserver.item.OwnedItem;
import com.hong.cathuntserver.item.OwnedItemRepository;
import com.hong.cathuntserver.play.dto.PlayReportResponse;
import com.hong.cathuntserver.play.dto.PlayStartResponse;
import com.hong.cathuntserver.wallet.Wallet;
import com.hong.cathuntserver.wallet.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// 한 판 흐름. 시작 때 플레이 ID를 발급하고, 보고 때 그 ID로 보상을 한 번만 반영한다(서버가 계산).
@Service
public class PlayService {

    private final PlaySessionRepository plays;
    private final WalletRepository wallets;
    private final AccountRepository accounts;
    private final CatDefRepository catDefs;
    private final ItemDefRepository itemDefs;
    private final OwnedItemRepository ownedItems;
    private final PlayProperties props;
    private final CatStatProperties catStats;

    // 리포지토리들과 보상 설정값을 주입받는다.
    public PlayService(PlaySessionRepository plays, WalletRepository wallets,
                       AccountRepository accounts, CatDefRepository catDefs,
                       ItemDefRepository itemDefs, OwnedItemRepository ownedItems,
                       PlayProperties props, CatStatProperties catStats) {
        this.plays = plays;
        this.wallets = wallets;
        this.accounts = accounts;
        this.catDefs = catDefs;
        this.itemDefs = itemDefs;
        this.ownedItems = ownedItems;
        this.props = props;
        this.catStats = catStats;
    }

    // 한 판 시작: 장착 아이템을 검증한 뒤 플레이 ID(UUID)를 만들어 STARTED로 저장하고 돌려준다.
    // '입장 즉시 차감' 정책: 시작하는 이 시점에 장착 아이템을 1개씩 소비한다(보고 때 또 깎지 않는다).
    @Transactional
    public PlayStartResponse start(long accountId, List<String> equipped, String stage) {
        List<String> valid = validateEquipped(accountId, equipped);
        String playId = UUID.randomUUID().toString();
        plays.save(PlaySession.start(accountId, playId, valid, stage));
        consumeEquipped(accountId, valid);   // 입장 즉시 소비
        return new PlayStartResponse(playId);
    }

    // 장착 검증: 최대 2개, 중복 금지, 카탈로그에 있고 보유(수량>0)하며, 행운(PAW_MUL)은 둘 중 하나만.
    // 통과하면 정리된 code 목록을, 어기면 400을 낸다.
    private List<String> validateEquipped(long accountId, List<String> equipped) {
        if (equipped == null || equipped.isEmpty()) return List.of();
        if (equipped.size() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "장착은 최대 2개입니다");
        }
        List<String> result = new ArrayList<>();
        int pawMulCount = 0;
        for (String code : equipped) {
            if (result.contains(code)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "같은 아이템을 두 번 장착할 수 없습니다");
            }
            ItemDef def = itemDefs.findById(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "없는 아이템입니다: " + code));
            int owned = ownedItems.findByAccountIdAndItemCode(accountId, code).map(OwnedItem::getQuantity).orElse(0);
            if (owned <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "보유하지 않은 아이템입니다: " + code);
            }
            if (def.getEffectType() == ItemEffectType.PAW_MUL && ++pawMulCount > 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "행운의 발바닥은 하나만 장착할 수 있습니다");
            }
            result.add(code);
        }
        return result;
    }

    // 한 판 보고: 잡은 쥐 수(그중 황금 수)로 보상을 계산해 지갑에 반영하고 레벨업까지 처리한다.
    @Transactional
    public PlayReportResponse report(long accountId, String playId, int caughtCount, int goldenCount) {
        // 1) 내 계정의 그 플레이를 찾는다. 없으면 잘못된 보고.
        PlaySession session = plays.findByAccountIdAndPlayId(accountId, playId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "플레이를 찾을 수 없습니다"));

        // 2) 멱등: 이미 보고된 판이면 새로 반영하지 않고 저장된 결과를 그대로 돌려준다.
        if (session.getStatus() == PlayStatus.REPORTED) {
            return toResponse(session);
        }

        // 3) 비정상 값 방어: 음수는 0으로. 황금은 잡은 수를 넘을 수 없다.
        //    황금 보너스를 쳐 '유효 잡은 수'를 만든다(황금 1 = goldenCatchValue 마리). 그 뒤 상한으로 깎는다.
        int realCaught = Math.max(0, caughtCount);
        int golden = Math.max(0, Math.min(goldenCount, realCaught));
        int caught = realCaught + golden * (props.goldenCatchValue() - 1);
        if (caught > props.maxCatch()) caught = props.maxCatch();

        // 4) 보상 계산(서버 기준 수치). 재화는 클라가 보낸 값이 아니라 여기서 만든 값만 쓴다.
        //    대표 고양이 능력치로 배수: 발바닥은 '행운', 경험치는 '경험치'.
        CatDef repCat = representativeCat(accountId);
        double luckMul = repCat == null ? 1.0 : CatStatProperties.multiplier(repCat.getStatLuck(), catStats.luckPercentPerPoint());
        double expMul  = repCat == null ? 1.0 : CatStatProperties.multiplier(repCat.getStatExp(),  catStats.expPercentPerPoint());

        // 4-1) 장착한 보상 아이템 배수를 곱한다(경험치물약·행운·참치캔). 조작감(시간·속도)은 클라 전용이라 여기선 무시.
        //      최종 배수(고양이 × 아이템)는 상한(rewardMulCap)으로 막아 스태킹 폭주를 방어한다.
        double[] itemMul = itemMultipliers(session.getEquippedList());   // [경험치, 발바닥]
        double expMulTotal = Math.min(expMul * itemMul[0], props.rewardMulCap());
        double pawMulTotal = Math.min(luckMul * itemMul[1], props.rewardMulCap());
        // 발바닥: 현황판(인게임)은 '고양이 배수까지' 반올림한 값을 보여준다(round(잡은수×기본×행운)).
        // 결과가 '현황판 × 아이템배수'와 어긋나지 않게, 그 반올림한 기준값에 아이템 배수만 곱한다.
        int basePaw = (int) Math.round(caught * props.pawPerCatch() * luckMul);
        double pawItemOnly = luckMul > 0 ? pawMulTotal / luckMul : itemMul[1];
        int pawReward = (int) Math.round(basePaw * pawItemOnly);
        int expReward = (int) Math.round(caught * props.expPerCatch() * expMulTotal);

        // 5) 지갑에 반영 + 레벨업 처리.
        Wallet wallet = wallets.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "지갑을 찾을 수 없습니다"));
        wallet.addPawJelly(pawReward);

        int beforeLevel = wallet.getLevel();
        Leveling.Progress p = Leveling.apply(wallet.getLevel(), wallet.getExp() + expReward, props.expToNextLevel());
        wallet.setLevel(p.level());
        wallet.setExp(p.exp());
        boolean leveledUp = p.level() > beforeLevel;

        // ※ 아이템 소비는 '입장 즉시 차감' 정책에 따라 start()에서 이미 했으므로 여기서는 하지 않는다.

        // 6) 결과를 기록(멱등 재전송 대비)하고 돌려준다.
        //    '잡은 수' 표시는 황금 보너스를 친 '유효 잡은 수(caught)'로 둔다(클라 HUD·결과창이 황금 1=N마리로 세는 것과 일치).
        session.markReported(caught, pawReward, expReward, p.level(), p.exp(), wallet.getPawJelly(), leveledUp);
        return toResponse(session);
    }

    // 보상형 광고 보너스: 그 판 발바닥(pawReward)만큼 한 번 더 지급한다. 한 판당 한 번(adBonusGranted로 멱등).
    // shortcut: 클라가 '광고 봤다'고 보고하는 것만 믿는다(조작 가능). 정식 방어는 AdMob SSV 서버 콜백으로 교체.
    @Transactional
    public com.hong.cathuntserver.play.dto.AdBonusResponse grantAdBonus(long accountId, String playId) {
        PlaySession session = plays.findByAccountIdAndPlayId(accountId, playId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "플레이를 찾을 수 없습니다"));
        // 보고가 끝난 판만 보너스를 준다(보상 금액 pawReward가 확정돼 있어야 두 배로 쳐 줄 수 있음).
        if (session.getStatus() != PlayStatus.REPORTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "아직 보고되지 않은 판입니다");
        }
        Wallet wallet = wallets.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "지갑을 찾을 수 없습니다"));
        // 이미 받은 판(재전송): 추가 지급 없이 현재 총액만 돌려준다.
        if (session.isAdBonusGranted()) {
            return new com.hong.cathuntserver.play.dto.AdBonusResponse(0, wallet.getPawJelly());
        }
        int bonus = session.getPawReward();
        wallet.addPawJelly(bonus);
        session.markAdBonusGranted();
        return new com.hong.cathuntserver.play.dto.AdBonusResponse(bonus, wallet.getPawJelly());
    }

    // 장착한 보상 아이템들의 배수를 종류별로 곱해 [경험치배수, 발바닥배수]로 돌려준다.
    // EXP_MUL→경험치, PAW_MUL→발바닥, ALL_STAT_MUL(참치캔)→경험치·발바닥 둘 다. TIME_PLUS·SPEED_MUL은 클라 전용이라 제외.
    private double[] itemMultipliers(List<String> equipped) {
        double expMul = 1.0, pawMul = 1.0;
        for (String code : equipped) {
            ItemDef def = itemDefs.findById(code).orElse(null);
            if (def == null) continue;
            switch (def.getEffectType()) {
                case EXP_MUL -> expMul *= def.getEffectValue();
                case PAW_MUL -> pawMul *= def.getEffectValue();
                case ALL_STAT_MUL -> { expMul *= def.getEffectValue(); pawMul *= def.getEffectValue(); }
                default -> { }   // TIME_PLUS, SPEED_MUL: 클라가 그 판에 적용
            }
        }
        return new double[] { expMul, pawMul };
    }

    // 장착한 아이템을 1개씩 소비한다(보유 행이 있으면 수량 -1, 0 밑으로는 안 내려간다).
    private void consumeEquipped(long accountId, List<String> equipped) {
        for (String code : equipped) {
            ownedItems.findByAccountIdAndItemCode(accountId, code).ifPresent(oi -> oi.addQuantity(-1));
        }
    }

    // 계정의 대표 고양이 카탈로그를 찾는다(발바닥·경험치 배수 계산용). 계정·고양이를 못 찾으면 null → 1.0배.
    private CatDef representativeCat(long accountId) {
        Account account = accounts.findById(accountId).orElse(null);
        if (account == null) return null;
        return catDefs.findById(account.getRepresentativeCat()).orElse(null);
    }

    // 저장된 판 결과를 응답 모양으로 바꾼다(새 보고·재전송 모두 같은 경로).
    private PlayReportResponse toResponse(PlaySession s) {
        return new PlayReportResponse(
            s.getCaughtCount(), s.getPawReward(), s.getExpReward(),
            s.isLeveledUp(), s.getResultLevel(), s.getResultExp(), s.getResultPawJelly());
    }
}
