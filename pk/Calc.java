import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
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

        try (PrintWriter pw = new PrintWriter(new FileWriter("history.txt", true))) {
            pw.println(line);
        } catch (IOException e) { }

        try (PrintWriter pw = new PrintWriter(new FileWriter("journal.txt", true))) {
            pw.println("[INFO] " + line);
        } catch (IOException e) { }

        return line;
    }

    public static void recordError() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("journal.txt", true))) {
            pw.println("[ERROR] Ввод не принят");
        } catch (IOException e) { }
    }

    public static void recordClear() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("journal.txt", true))) {
            pw.println("[INFO] Очистка истории");
        } catch (IOException e) { }
    }
}