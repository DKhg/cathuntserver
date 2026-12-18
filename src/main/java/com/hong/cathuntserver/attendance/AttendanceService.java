package com.hong.cathuntserver.attendance;

import com.hong.cathuntserver.attendance.dto.AttendanceResponse;
import com.hong.cathuntserver.wallet.Wallet;
import com.hong.cathuntserver.wallet.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;

// 일일 출석: 하루 한 번 발바닥 보상을 7일 순환으로 준다. 날짜 기준은 서버(Asia/Seoul).
@Service
public class AttendanceService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    private final WalletRepository wallets;
    private final AttendanceProperties props;

    public AttendanceService(WalletRepository wallets, AttendanceProperties props) {
        this.wallets = wallets;
        this.props = props;
    }

    // 현황 조회: 오늘 받을 일차와 수령 여부.
    public AttendanceResponse status(long accountId) {
        Wallet w = wallet(accountId);
        LocalDate today = LocalDate.now(ZONE);
        boolean claimedToday = today.equals(w.getLastAttendanceDate());
        int day = claimedToday ? clampDay(w.getAttendanceStreak()) : nextDay(w, today);
        return new AttendanceResponse(day, claimedToday, props.rewards(), w.getPawJelly());
    }

    // 수령: 오늘 첫 호출이면 일차에 맞는 발바닥을 지급한다. 이미 받았으면 그대로 돌려준다(멱등).
    @Transactional
    public AttendanceResponse claim(long accountId) {
        Wallet w = wallet(accountId);
        LocalDate today = LocalDate.now(ZONE);

        if (today.equals(w.getLastAttendanceDate())) {
            // 오늘 이미 받음 → 아무것도 더 주지 않는다.
            return new AttendanceResponse(clampDay(w.getAttendanceStreak()), true, props.rewards(), w.getPawJelly());
        }

        int day = nextDay(w, today);
        int reward = props.rewards().get(day - 1);
        w.addPawJelly(reward);
        w.setAttendanceStreak(day);
        w.setLastAttendanceDate(today);
        return new AttendanceResponse(day, true, props.rewards(), w.getPawJelly());
    }

    // 오늘 받을 일차(1~7): 어제 받았으면 이어서 +1, 그 외(건너뜀·처음)엔 1. 7 넘으면 1로 순환.
    private int nextDay(Wallet w, LocalDate today) {
        LocalDate last = w.getLastAttendanceDate();
        if (last != null && last.plusDays(1).equals(today)) {
            int next = w.getAttendanceStreak() + 1;
            return next > props.rewards().size() ? 1 : next;
        }
        return 1;
    }

    private int clampDay(int streak) {
        int size = props.rewards().size();
        if (streak < 1) return 1;
        return streak > size ? size : streak;
    }

    private Wallet wallet(long accountId) {
        return wallets.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "지갑을 찾을 수 없습니다"));
    }
}
