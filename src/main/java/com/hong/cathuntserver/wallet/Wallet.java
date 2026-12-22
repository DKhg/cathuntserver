package com.hong.cathuntserver.wallet;

import jakarta.persistence.*;
import java.time.LocalDate;

// 계정별 재화. account 한 행당 wallet 한 행(id = accountId 공유).
// 서버가 재화를 계산한다 — 클라가 보낸 값은 믿지 않는다(PRD 9.4).
@Entity
@Table(name = "wallet")
public class Wallet {

    @Id
    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "paw_jelly", nullable = false)
    private long pawJelly;   // 분홍 젤리(발바닥) = 돈. 뽑기·가구 구매에 쓴다

    @Column(name = "exp", nullable = false)
    private long exp;        // 민트 젤리 = 경험치

    @Column(name = "level", nullable = false)
    private int level;

    // 일일 출석: 마지막으로 출석 보상을 받은 날(서버 기준 날짜, 없으면 null) + 연속 일차(1~7 순환).
    @Column(name = "last_attendance_date")
    private LocalDate lastAttendanceDate;

    @Column(name = "attendance_streak")
    private int attendanceStreak;

    // 광고 보상 일일 제한 추적(전부 nullable → 기존 행·ddl-auto 안전).
    @Column(name = "last_free_gacha_date")
    private LocalDate lastFreeGachaDate;   // 무료 뽑기(광고)를 마지막으로 받은 날. 오늘이면 하루 1회 소진

    @Column(name = "free_item_date")
    private LocalDate freeItemDate;        // 무료 아이템(광고) 카운트의 기준 날(날이 바뀌면 카운트 리셋)

    @Column(name = "free_item_count")
    private Integer freeItemCount;         // 그 날 무료 아이템을 받은 횟수(null=0)

    protected Wallet() { }

    public Wallet(Long accountId, long pawJelly, long exp, int level) {
        this.accountId = accountId;
        this.pawJelly = pawJelly;
        this.exp = exp;
        this.level = level;
    }

    // 값 읽기용 getter.
    public Long getAccountId() { return accountId; }
    public long getPawJelly() { return pawJelly; }
    public long getExp() { return exp; }
    public int getLevel() { return level; }

    // 재화 증감은 서버에서만. (뽑기·보상 계산이 들어올 때 여기로 모은다)
    public void addPawJelly(long delta) { this.pawJelly += delta; }
    public void addExp(long delta) { this.exp += delta; }
    // 레벨업 계산 결과(남은 경험치)를 그대로 넣을 때 쓴다.
    public void setExp(long exp) { this.exp = exp; }
    public void setLevel(int level) { this.level = level; }

    // 출석.
    public LocalDate getLastAttendanceDate() { return lastAttendanceDate; }
    public int getAttendanceStreak() { return attendanceStreak; }
    public void setLastAttendanceDate(LocalDate d) { this.lastAttendanceDate = d; }
    public void setAttendanceStreak(int s) { this.attendanceStreak = s; }

    // 광고 보상 일일 제한.
    public LocalDate getLastFreeGachaDate() { return lastFreeGachaDate; }
    public void setLastFreeGachaDate(LocalDate d) { this.lastFreeGachaDate = d; }
    public LocalDate getFreeItemDate() { return freeItemDate; }
    public void setFreeItemDate(LocalDate d) { this.freeItemDate = d; }
    public Integer getFreeItemCount() { return freeItemCount; }
    public void setFreeItemCount(Integer c) { this.freeItemCount = c; }
}
