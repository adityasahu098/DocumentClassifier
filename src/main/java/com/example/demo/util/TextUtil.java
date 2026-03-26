package com.example.demo.util;

import java.util.Arrays;
import java.util.List;

public class TextUtil {

    public static List<String> splitIntoSentences(String text) {
        return Arrays.stream(text.split("\\."))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
