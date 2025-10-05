package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.services.SmsSender;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TwilioSmsSender implements SmsSender {

    private final String from;

    public TwilioSmsSender(
            @Value("${twilio.accountSid}") String sid,
            @Value("${twilio.authToken}") String token,
            @Value("${twilio.fromNumber}") String from) {
        this.from = from;
        Twilio.init(sid, token);
    }

    @Override
    public String send(String toE164, String text) {
        Message msg = Message.creator(
                new PhoneNumber(toE164),
                new PhoneNumber(from),
                text
        ).create();
        return msg.getSid();
    }
}
