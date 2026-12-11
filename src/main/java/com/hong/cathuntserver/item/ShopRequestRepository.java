package com.hong.cathuntserver.item;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopRequestRepository extends JpaRepository<ShopRequest, Long> {
    // 같은 계정이 같은 요청 키로 이미 샀는지 찾는다(멱등 처리용).
    Optional<ShopRequest> findByAccountIdAndRequestKey(Long accountId, String requestKey);
}
