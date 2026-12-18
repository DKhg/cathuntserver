package com.hong.cathuntserver.wallet;

import com.hong.cathuntserver.ranking.RankingRow;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    // 레벨 랭킹: 레벨 내림차순(같으면 경험치 높은 순). 닉네임은 account 조인. Pageable로 상위 N.
    @Query(value = """
        select a.nickname as nickname, w.level as value
        from wallet w join account a on a.id = w.account_id
        order by w.level desc, w.exp desc
        """, nativeQuery = true)
    List<RankingRow> topLevel(Pageable pageable);

    // 내 순위 = 나보다 레벨이 높은 계정 수 + 1(같은 레벨은 공동, 동점 타이브레이크는 표시엔 생략).
    @Query(value = "select count(*) + 1 from wallet w where w.level > :myLevel", nativeQuery = true)
    int levelRankAbove(@Param("myLevel") int myLevel);
}
