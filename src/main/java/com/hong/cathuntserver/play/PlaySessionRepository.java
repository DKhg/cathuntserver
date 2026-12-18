package com.hong.cathuntserver.play;

import com.hong.cathuntserver.ranking.RankingRow;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlaySessionRepository extends JpaRepository<PlaySession, Long> {
    // 보고 때, 내 계정의 그 플레이 ID 기록을 찾는다(없으면 잘못된 보고).
    Optional<PlaySession> findByAccountIdAndPlayId(Long accountId, String playId);

    // 스테이지별 '계정당 한 판 최고 잡은 수' 랭킹. 닉네임을 account와 조인한다.
    // REPORTED 판만·그 스테이지만. value(최고 잡은 수) 내림차순. Pageable로 상위 N만 가져온다.
    @Query(value = """
        select a.nickname as nickname, max(p.caught_count) as value
        from play_session p join account a on a.id = p.account_id
        where p.stage = :stage and p.status = 'REPORTED'
        group by a.id, a.nickname
        order by value desc
        """, nativeQuery = true)
    List<RankingRow> topCatchByStage(@Param("stage") String stage, Pageable pageable);

    // 내 '그 스테이지 한 판 최고 잡은 수'(없으면 null).
    @Query(value = """
        select max(p.caught_count) from play_session p
        where p.account_id = :accountId and p.stage = :stage and p.status = 'REPORTED'
        """, nativeQuery = true)
    Integer myBestCatch(@Param("accountId") long accountId, @Param("stage") String stage);

    // 내 순위 = 나보다 '계정별 최고 기록'이 높은 계정 수 + 1.
    @Query(value = """
        select count(*) + 1 from (
          select p.account_id, max(p.caught_count) m from play_session p
          where p.stage = :stage and p.status = 'REPORTED'
          group by p.account_id
        ) t where t.m > :myBest
        """, nativeQuery = true)
    int catchRankAbove(@Param("stage") String stage, @Param("myBest") int myBest);
}
