package com.electronics.app.presentation.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Как показывать деньги и даты на экране. */
public final class UiFormat {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private UiFormat() {
    }

    // 250000 -> 250 000 ₸
    public static String money(long amount) {
        return String.format("%,d", amount).replaceAll("[^0-9]", " ") + " ₸";
    }

    public static String date(LocalDate date) {
        return date.format(DATE);
    }
}
