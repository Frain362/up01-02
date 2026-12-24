import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class Calc {

    public static final Map<String, Integer> PRICE = new HashMap<>();

    static {
        PRICE.put("Премьера", 12000);
        PRICE.put("Повтор", 7000);
        PRICE.put("Документальный", 4000);
        PRICE.put("Детский", 5000);
        PRICE.put("Ночной", 8000);
    }

    public static Integer getPrice(String film) {
        return PRICE.get(film);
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

    public static String record(String film, String sessionsStr, String resultPhrase, String employee) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        if (employee == null) employee = "";
        employee = employee.trim();

        String line;
        if (employee.isEmpty()) {
            line = time + ", " + film + ", " + sessionsStr + " - " + resultPhrase;
        } else {
            line = time + ", " + employee + ", " + film + ", " + sessionsStr + " - " + resultPhrase;
        }

        append("history.txt", line);
        append("journal.txt", "[INFO] " + line);
        return line;
    }

    public static void recordError() {
        append("journal.txt", "[ERROR] Ввод не принят");
    }

    public static void recordClear() {
        append("journal.txt", "[INFO] Очистка истории");
    }

    private static void append(String fileName, String line) {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fileName, true), StandardCharsets.UTF_8))) {
            pw.println(line);
        } catch (IOException e) { }
    }
}