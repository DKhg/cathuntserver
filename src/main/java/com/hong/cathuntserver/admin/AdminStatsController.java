package com.hong.cathuntserver.admin;

import com.hong.cathuntserver.account.Account;
import com.hong.cathuntserver.account.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// 나(운영자)만 보는 사용자 통계. 비밀 키(app.admin.key)를 쿼리로 받아 맞을 때만 응답한다.
// Spring Security를 안 쓰므로 여기서 직접 키를 검사한다. 키는 환경변수 ADMIN_KEY로 준다.
@RestController
public class AdminStatsController {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(KST);

    private final AccountRepository accounts;
    private final String adminKey;

    public AdminStatsController(AccountRepository accounts,
                               @Value("${app.admin.key:}") String adminKey) {
        this.accounts = accounts;
        this.adminKey = adminKey;
    }

    // GET /admin/stats?key=비밀키  → 사람이 읽기 좋은 요약을 돌려준다(클로드 앱이 가져가 설명하기 좋게).
    @GetMapping("/admin/stats")
    public Map<String, Object> stats(@RequestParam String key) {
        if (adminKey.isBlank() || !adminKey.equals(key)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);  // 키 틀리면 403, 아무것도 안 알려줌
        }

        Instant now = Instant.now();
        Instant todayKstStart = ZonedDateTime.now(KST).toLocalDate().atStartOfDay(KST).toInstant();

        long total = accounts.count();
        long newToday = accounts.countByCreatedAtAfter(todayKstStart);
        long activeToday = accounts.countByLastLoginAtAfter(todayKstStart);
        long active1h = accounts.countByLastLoginAtAfter(now.minus(1, ChronoUnit.HOURS));

        // 오늘 접속한 사람이 누구인지(닉네임 없으면 기기키 앞 8자리로 표시)
        List<Map<String, String>> who = new ArrayList<>();
        for (Account a : accounts.findByLastLoginAtAfterOrderByLastLoginAtDesc(todayKstStart)) {
            String name = (a.getNickname() == null || a.getNickname().isBlank())
                ? "(닉네임 없음) " + a.getDeviceKey().substring(0, Math.min(8, a.getDeviceKey().length()))
                : a.getNickname();
            who.add(Map.of("name", name, "lastLoginKst", FMT.format(a.getLastLoginAt())));
        }

        return Map.of(
            "총가입자", total,
            "오늘가입", newToday,
            "오늘접속", activeToday,
            "최근1시간접속", active1h,
            "오늘접속자목록", who,
            "집계시각KST", FMT.format(now),
            "주의", "접속 수는 '앱을 새로 켠' 기준(로그인 시각). 켜둔 채 플레이 중인 사람은 포함 안 됨."
        );
    }
}
