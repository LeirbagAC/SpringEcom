package com.gabriel.SpringEcom.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Year;

@Component
@RequiredArgsConstructor
public class OrderCodeGenerator {

    private static final char[] ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final int RANDOM_LENGTH = 8;

    private final SecureRandom secureRandom = new SecureRandom();
    private final Clock clock;

    public String generate() {
        StringBuilder suffix = new StringBuilder(RANDOM_LENGTH);
        for (int i = 0; i < RANDOM_LENGTH; i++) {
            suffix.append(ALPHABET[secureRandom.nextInt(ALPHABET.length)]);
        }
        return "ORD-" + Year.now(clock).getValue() + "-" + suffix;
    }
}