package com.lenta.mobile;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText filmField, sessionsField, employeeField;
    private TextView resultLabel, historyArea, journalArea, statusLabel;

    private int totalParts = -1;
    private final Map<Integer, String> parts = new HashMap<>();
    private boolean startReceived = false;
    private boolean endReceived = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        filmField = findViewById(R.id.film);
        sessionsField = findViewById(R.id.sessions);
        employeeField = findViewById(R.id.employee);
        resultLabel = findViewById(R.id.result);
        historyArea = findViewById(R.id.history);
        journalArea = findViewById(R.id.journal);
        statusLabel = findViewById(R.id.status);

        Button calcButton = findViewById(R.id.calcButton);
        Button clearButton = findViewById(R.id.clearButton);
        Button acceptButton = findViewById(R.id.acceptButton);

        loadHistory();

        calcButton.setOnClickListener(v -> calculate());
        clearButton.setOnClickListener(v -> clearHistory());
        acceptButton.setOnClickListener(v -> startScan());
    }

    private final ActivityResultLauncher<ScanOptions> scanLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() != null) {
                    handlePart(result.getContents());
                }
            });

    private void startScan() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Наведите камеру на QR-код компьютера");
        options.setBeepEnabled(false);
        options.setOrientationLocked(false);
        scanLauncher.launch(options);
    }

    private void handlePart(String text) {
        if (text == null) return;

        if (text.startsWith("START:")) {
            if (!endReceived) {
                totalParts = Integer.parseInt(text.split(":")[1]);
                startReceived = true;
                parts.clear();
            }
            checkMissing();
            return;
        }
        if (text.equals("END")) {
            endReceived = true;
            checkMissing();
            return;
        }
        if (text.startsWith("PART:")) {
            String[] p = text.split(":", 4);
            int num = Integer.parseInt(p[1]);
            int total = Integer.parseInt(p[2]);
            String content = p[3];
            totalParts = total;
            parts.put(num, content);
            checkMissing();
        }
    }

    private void checkMissing() {
        if (totalParts <= 0 || !startReceived) return;

        for (int i = 1; i <= totalParts; i++) {
            if (!parts.containsKey(i)) {
                statusLabel.setText("Ждём кусок " + i);
                return;
            }
        }

        if (!endReceived) {
            statusLabel.setText("Ждём конец");
            return;
        }

        statusLabel.setText("Приём завершён");

        StringBuilder hist = new StringBuilder();
        StringBuilder jour = new StringBuilder();

        for (int i = 1; i <= totalParts; i++) {
            String c = parts.get(i);
            if (c.startsWith("[INFO]") || c.startsWith("[ERROR]")) {
                jour.append(c).append("\n");
            } else {
                hist.append(c).append("\n");
            }
        }

        historyArea.setText(hist.toString());
        journalArea.setText(jour.toString());

        save("history.txt", hist.toString(), false);
        save("journal.txt", jour.toString(), false);

        resultLabel.setText("Записи приняты");
    }

    private void loadHistory() {
        historyArea.setText(readFile("history.txt"));
        journalArea.setText(readFile("journal.txt"));
    }

    private String readFile(String name) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(getFilesDir() + "/" + name), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
        } catch (IOException e) { }
        return sb.toString();
    }

    private void save(String name, String content, boolean append) {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(getFilesDir() + "/" + name, append), StandardCharsets.UTF_8))) {
            pw.print(content);
        } catch (IOException e) { }
    }

    private void calculate() {
        String film = filmField.getText().toString().trim();
        String sessions = sessionsField.getText().toString().trim();
        String employee = employeeField.getText().toString().trim();

        String phrase = Calc.calculate(film, sessions);
        if (phrase == null) {
            resultLabel.setText("Ввод не принят");
            Calc.recordError(getFilesDir().toString());
            journalArea.setText(readFile("journal.txt"));
        } else {
            resultLabel.setText(phrase);
            String line = Calc.record(film, sessions, phrase, employee, getFilesDir().toString());
            historyArea.append(line + "\n");
            journalArea.setText(readFile("journal.txt"));
        }
    }

    private void clearHistory() {
        historyArea.setText("");
        save("history.txt", "", false);
        resultLabel.setText("История пуста");
    }
}