package com.hong.cathuntserver.attendance;

import com.hong.cathuntserver.attendance.dto.AttendanceResponse;
import com.hong.cathuntserver.auth.CurrentAccountId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 일일 출석. 토큰 필요. 지급은 서버가 한다(하루 한 번).
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendance;

    public AttendanceController(AttendanceService attendance) {
        this.attendance = attendance;
    }

    // GET /attendance — 오늘 일차·수령 여부·보상표.
    @GetMapping
    public AttendanceResponse status(@CurrentAccountId long accountId) {
        return attendance.status(accountId);
    }

    // POST /attendance/claim — 오늘 보상 수령(이미 받았으면 그대로 반환).
    @PostMapping("/claim")
    public AttendanceResponse claim(@CurrentAccountId long accountId) {
        return attendance.claim(accountId);
    }
}
