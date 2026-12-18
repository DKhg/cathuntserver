package com.hong.cathuntserver.ranking;

import com.hong.cathuntserver.account.Account;
import com.hong.cathuntserver.account.AccountRepository;
import com.hong.cathuntserver.play.PlaySessionRepository;
import com.hong.cathuntserver.ranking.dto.RankingResponse;
import com.hong.cathuntserver.wallet.Wallet;
import com.hong.cathuntserver.wallet.WalletRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

// 랭킹 집계. 상위 N명 + 내 순위/기록을 서버가 계산해 돌려준다(클라는 표시만).
@Service
public class RankingService {

    private static final int TOP_N = 5;   // 화면엔 스테이지마다 상위 5명

    private final PlaySessionRepository plays;
    private final WalletRepository wallets;
    private final AccountRepository accounts;

    public RankingService(PlaySessionRepository plays, WalletRepository wallets, AccountRepository accounts) {
        this.plays = plays;
        this.wallets = wallets;
        this.accounts = accounts;
    }

    // 스테이지별 '한 판 최고 잡은 수' 랭킹.
    public RankingResponse catchRanking(long accountId, String stage) {
        List<RankingResponse.Entry> top = toEntries(plays.topCatchByStage(stage, PageRequest.of(0, TOP_N)));

        Integer myBest = plays.myBestCatch(accountId, stage);
        RankingResponse.Entry me = (myBest == null)
            ? new RankingResponse.Entry(0, nicknameOf(accountId), 0)   // 아직 기록 없음(rank 0)
            : new RankingResponse.Entry(plays.catchRankAbove(stage, myBest), nicknameOf(accountId), myBest);

        return new RankingResponse(top, me);
    }

    // 레벨 랭킹.
    public RankingResponse levelRanking(long accountId) {
        List<RankingResponse.Entry> top = toEntries(wallets.topLevel(PageRequest.of(0, TOP_N)));

        Wallet w = wallets.findById(accountId).orElse(null);
        int myLevel = w == null ? 1 : w.getLevel();
        RankingResponse.Entry me = new RankingResponse.Entry(
            wallets.levelRankAbove(myLevel), nicknameOf(accountId), myLevel);

        return new RankingResponse(top, me);
    }

    // 집계 행(순위 없음)에 1위부터 순번을 매겨 Entry 목록으로.
    private List<RankingResponse.Entry> toEntries(List<RankingRow> rows) {
        List<RankingResponse.Entry> list = new ArrayList<>(rows.size());
        int rank = 1;
        for (RankingRow r : rows) {
            list.add(new RankingResponse.Entry(rank++, r.getNickname(), r.getValue()));
        }
        return list;
    }

    private String nicknameOf(long accountId) {
        return accounts.findById(accountId).map(Account::getNickname).orElse("");
    }
}
