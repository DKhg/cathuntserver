package com.hong.cathuntserver.item;

import jakarta.persistence.*;

// 계정이 비축한 아이템 한 종류와 수량. (account_id, item_code)는 유일(같은 아이템은 한 행에 수량으로 쌓는다).
// 구매하면 수량이 오르고, 사냥에 장착해 쓰면(소비) 서버가 수량을 1 줄인다.
@Entity
@Table(name = "owned_item",
       uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "item_code"}))
public class OwnedItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "item_code", nullable = false, length = 32)
    private String itemCode;   // ItemDef.code 참조(마스터)

    @Column(name = "quantity", nullable = false)
    private int quantity;      // 보유 개수(0 이상)

    protected OwnedItem() { }

    public OwnedItem(Long accountId, String itemCode, int quantity) {
        this.accountId = accountId;
        this.itemCode = itemCode;
        this.quantity = quantity;
    }

    // 수량을 delta만큼 바꾼다. 0 밑으로는 내려가지 않게 막는다(이중 소비 방어).
    public void addQuantity(int delta) {
        this.quantity = Math.max(0, this.quantity + delta);
    }

    // 값 읽기용 getter.
    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public String getItemCode() { return itemCode; }
    public int getQuantity() { return quantity; }
}
