package com.example.fridgesystem.services;

import java.time.LocalDate;

public interface ExpiryNotificationService {
    void sendExpiringDigestForDate(LocalDate targetDate);
}
