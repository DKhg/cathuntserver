package com.hong.cathuntserver.attendance;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

// 일일 출석 보상 기준(application.yaml의 app.attendance.*). 7일 순환 발바닥 보상표.
@ConfigurationProperties(prefix = "app.attendance")
public record AttendanceProperties(
    List<Integer> rewards   // 1~7일차 지급 발바닥
) { }
