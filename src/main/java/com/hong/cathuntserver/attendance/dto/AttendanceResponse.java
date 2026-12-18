package com.hong.cathuntserver.attendance.dto;

import java.util.List;

// 출석 현황/수령 결과. 클라는 이대로 7칸 그리드를 그린다.
public record AttendanceResponse(
    int day,                 // 오늘 해당하는 일차(1~7). 아직 한 번도 안 받았으면 1
    boolean claimedToday,    // 오늘 이미 받았는지
    List<Integer> rewards,   // 1~7일차 보상표(발바닥)
    long pawJelly            // (수령 후) 총 발바닥. 조회 땐 현재 값
) { }
