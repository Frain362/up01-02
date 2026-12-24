package com.lenta.mobile;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class MainActivity extends AppCompatActivity {

    private EditText filmField, sessionsField, employeeField;
    private TextView resultLabel, historyArea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        filmField = findViewById(R.id.film);
        sessionsField = findViewById(R.id.sessions);
        employeeField = findViewById(R.id.employee);
        resultLabel = findViewById(R.id.result);
        historyArea = findViewById(R.id.history);

        Button calcButton = findViewById(R.id.calcButton);
        Button clearButton = findViewById(R.id.clearButton);

        loadHistory();

        calcButton.setOnClickListener(v -> calculate());
        clearButton.setOnClickListener(v -> clearHistory());
    }

    private void loadHistory() {
        try (BufferedReader br = new BufferedReader(new FileReader(getFilesDir() + "/history.txt"))) {
            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            historyArea.setText(sb.toString());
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
        } else {
            resultLabel.setText(phrase);
            String line = Calc.record(film, sessions, phrase, employee, getFilesDir().toString());
            historyArea.append(line + "\n");
        }
    }

    private void clearHistory() {
        historyArea.setText("");
        try (PrintWriter pw = new PrintWriter(new FileWriter(getFilesDir() + "/history.txt"))) {
            pw.print("");
        } catch (IOException e) { }
        resultLabel.setText("История пуста");
    }
}