package com.dakinnir.linkservice.util;

import java.util.Random;

public class ShortCodeGenerator {
    private static final String ALPHABET =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int LENGTH = 6;

    public static String generate() {
        StringBuilder code = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }

        return code.toString();
    }
}

