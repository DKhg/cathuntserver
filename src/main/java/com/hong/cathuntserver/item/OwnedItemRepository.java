package com.hong.cathuntserver.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OwnedItemRepository extends JpaRepository<OwnedItem, Long> {
    // 내 보유 아이템 전체(GET /me, 수량 > 0인 것만 담아 내려준다).
    List<OwnedItem> findByAccountId(Long accountId);

    // 특정 아이템의 내 보유 행(구매 수량 증가·장착 소비에 쓴다).
    Optional<OwnedItem> findByAccountIdAndItemCode(Long accountId, String itemCode);
}
