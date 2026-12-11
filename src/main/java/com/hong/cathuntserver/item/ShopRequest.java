package com.hong.cathuntserver.item;

import jakarta.persistence.*;
import java.time.Instant;

// 한 번의 구매 요청 기록. 같은 (account_id, request_key)가 또 오면 새로 사지 않고 이 결과를 그대로 돌려준다(멱등).
// 네트워크가 끊겨 클라가 같은 구매를 재전송해도 발바닥이 두 번 깎이지 않게 하는 안전장치. GachaRequest와 같은 패턴.
@Entity
@Table(name = "shop_request",
       uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "request_key"}))
public class ShopRequest {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "request_key", nullable = false, length = 64)
    private String requestKey;    // 클라가 만든 요청 키(멱등 키)

    @Column(name = "item_code", nullable = false, length = 32)
    private String itemCode;      // 이번에 산 아이템

    @Column(name = "quantity_after", nullable = false)
    private int quantityAfter;    // 사고 난 뒤 그 아이템 보유 수량

    @Column(name = "paw_jelly_left", nullable = false)
    private long pawJellyLeft;    // 사고 난 뒤 남은 발바닥

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ShopRequest() { }

    public ShopRequest(Long accountId, String requestKey, String itemCode,
                       int quantityAfter, long pawJellyLeft) {
        this.accountId = accountId;
        this.requestKey = requestKey;
        this.itemCode = itemCode;
        this.quantityAfter = quantityAfter;
        this.pawJellyLeft = pawJellyLeft;
        this.createdAt = Instant.now();
    }

    // 값 읽기용 getter.
    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public String getRequestKey() { return requestKey; }
    public String getItemCode() { return itemCode; }
    public int getQuantityAfter() { return quantityAfter; }
    public long getPawJellyLeft() { return pawJellyLeft; }
}
