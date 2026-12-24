import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class Bortnikov_02_zapusk extends JFrame {
    private JTextField filmField;
    private JTextField sessionsField;
    private JTextField employeeField;
    private JLabel resultLabel;
    private JTextArea historyArea;

    private JLabel qrLabel;
    private JLabel qrCaption;

    private final String HISTORY_FILE = "history.txt";
    private final String JOURNAL_FILE = "journal.txt";

    private List<String> qrParts = new ArrayList<>();
    private int qrIndex = 0;
    private Timer qrTimer;

    public Bortnikov_02_zapusk() {
        setTitle("Прокат фильмов «Лента»");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        formPanel.add(new JLabel("Фильм:"));
        filmField = new JTextField();
        formPanel.add(filmField);

        formPanel.add(new JLabel("Сеансы:"));
        sessionsField = new JTextField();
        formPanel.add(sessionsField);

        formPanel.add(new JLabel("Сотрудник:"));
        employeeField = new JTextField();
        String user = System.getProperty("user.name");
        if (user != null) employeeField.setText(user);
        formPanel.add(employeeField);

        resultLabel = new JLabel("");
        formPanel.add(new JLabel(""));
        formPanel.add(resultLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton calcButton = new JButton("Рассчитать");
        JButton clearButton = new JButton("Очистить");
        JButton transferButton = new JButton("Передать на телефон");
        buttonPanel.add(calcButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(transferButton);

        add(formPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        // История
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setPreferredSize(new Dimension(460, 150));
        add(scrollPane, BorderLayout.SOUTH);

        // QR-панель (по центру/справа) — добавим отдельным окном при передаче,
        // но чтобы было видно на форме, разместим в центре
        JPanel qrPanel = new JPanel(new BorderLayout());
        qrLabel = new JLabel("", SwingConstants.CENTER);
        qrCaption = new JLabel("", SwingConstants.CENTER);
        qrPanel.add(qrLabel, BorderLayout.CENTER);
        qrPanel.add(qrCaption, BorderLayout.SOUTH);
        qrPanel.setPreferredSize(new Dimension(320, 340));
        add(qrPanel, BorderLayout.EAST);

        loadHistory();

        calcButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String film = filmField.getText().trim();
                String sessions = sessionsField.getText().trim();
                String employee = employeeField.getText().trim();

                String phrase = Calc.calculate(film, sessions);
                if (phrase == null) {
                    resultLabel.setText("Ввод не принят");
                    Calc.recordError();
                } else {
                    resultLabel.setText(phrase);
                    String line = Calc.record(film, sessions, phrase, employee);
                    historyArea.append(line + "\n");
                }
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                historyArea.setText("");
                clearHistoryFile();
                resultLabel.setText("История пуста");
                Calc.recordClear();
            }
        });

        transferButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startTransfer();
            }
        });

        setVisible(true);
    }

    private void loadHistory() {
        File f = new File(HISTORY_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                historyArea.append(line + "\n");
            }
        } catch (IOException e) { }
    }

    private void clearHistoryFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(HISTORY_FILE))) {
            pw.print("");
        } catch (IOException e) { }
    }

    private List<String> readLines(String fileName) {
        List<String> lines = new ArrayList<>();
        File f = new File(fileName);
        if (!f.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) lines.add(line);
        } catch (IOException e) { }
        return lines;
    }

    private void startTransfer() {
        qrParts.clear();

        List<String> history = readLines(HISTORY_FILE);
        List<String> journal = readLines(JOURNAL_FILE);

        int total = history.size() + journal.size();
        qrParts.add("START:" + total); // начало

        int n = 0;
        for (String h : history) {
            n++;
            qrParts.add("PART:" + n + ":" + total + ":" + h);
        }
        for (String j : journal) {
            n++;
            qrParts.add("PART:" + n + ":" + total + ":" + j);
        }
        qrParts.add("END"); // конец

        qrIndex = 0;
        if (qrTimer != null) qrTimer.cancel();
        qrTimer = new Timer();
        qrTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        showQr(qrParts.get(qrIndex));
                        qrIndex = (qrIndex + 1) % qrParts.size();
                    }
                });
            }
        }, 0, 2000);
    }

    private void showQr(String text) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, 300, 300);
            BufferedImage img = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < 300; x++) {
                for (int y = 0; y < 300; y++) {
                    img.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            qrLabel.setIcon(new ImageIcon(img));

            if (text.startsWith("START")) {
                qrCaption.setText("Начало");
            } else if (text.startsWith("END")) {
                qrCaption.setText("Конец");
            } else {
                String[] p = text.split(":", 4);
                qrCaption.setText("Кусок " + p[1] + " из " + p[2]);
            }
        } catch (Exception e) {
            qrCaption.setText("Ошибка QR");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Bortnikov_02_zapusk();
            }
        });
    }
}