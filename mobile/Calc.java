package com.lenta.mobile;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class Calc {

    private static final Map<String, Integer> PRICE = new HashMap<>();

    static {
        PRICE.put("Премьера", 12000);
        PRICE.put("Повтор", 7000);
        PRICE.put("Документальный", 4000);
        PRICE.put("Детский", 5000);
        PRICE.put("Ночной", 8000);
    }

    public static String calculate(String film, String sessionsStr) {
        Integer price = PRICE.get(film);
        if (price == null) return null;

        int sessions;
        try {
            sessions = Integer.parseInt(sessionsStr);
        } catch (NumberFormatException e) {
            return null;
        }
        if (sessions <= 0) return null;

        int total = sessions * price;
        return "Начисление проката: " + total;
    }

    public static String record(String film, String sessionsStr, String phrase, String employee, String filesDir) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        if (employee == null) employee = "";
        employee = employee.trim();

        String line;
        if (employee.isEmpty()) {
            line = time + ", " + film + ", " + sessionsStr + " - " + phrase;
        } else {
            line = time + ", " + employee + ", " + film + ", " + sessionsStr + " - " + phrase;
        }

        append(filesDir, "history.txt", line);
        append(filesDir, "journal.txt", "[INFO] " + line);
        return line;
    }

    public static void recordError(String filesDir) {
        append(filesDir, "journal.txt", "[ERROR] Ввод не принят");
    }

    private static void append(String filesDir, String fileName, String line) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filesDir + "/" + fileName, true))) {
            pw.println(line);
        } catch (IOException e) { }
    }
}