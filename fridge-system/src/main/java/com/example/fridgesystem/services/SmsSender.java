package com.example.fridgesystem.services;

public interface SmsSender {

    String send(String toE164, String message);
}
