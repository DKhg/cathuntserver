package com.hong.cathuntserver.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemDefRepository extends JpaRepository<ItemDef, String> {
    // 상점/인벤 표시 순서대로 아이템 카탈로그를 읽는다(GET /master).
    List<ItemDef> findAllByOrderBySortOrderAsc();
}
