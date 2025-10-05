package com.example.fridgesystem.services.impl.schedulers;

import com.example.fridgesystem.services.ExpiryNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Component
@RequiredArgsConstructor
public class ExpiryScheduler {

    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");
    private final ExpiryNotificationService service;

    @Scheduled(cron = "0 0 9 * * *", zone = "Europe/Kyiv")
    public void dailyExpiryReminder() {
        LocalDate target = LocalDate.now(KYIV).plusDays(2);
        service.sendExpiringDigestForDate(target);
    }
}
