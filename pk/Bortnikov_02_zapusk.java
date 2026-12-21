import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;

public class Bortnikov_02_zapusk extends JFrame {
    private JTextField filmField;
    private JTextField sessionsField;
    private JTextField employeeField;
    private JLabel resultLabel;
    private JTextArea historyArea;

    public Bortnikov_02_zapusk() {
        setTitle("Прокат фильмов «Лента»");
        setSize(500, 450);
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
        buttonPanel.add(calcButton);
        buttonPanel.add(clearButton);

        add(formPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setPreferredSize(new Dimension(460, 200));
        add(scrollPane, BorderLayout.SOUTH);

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

        setVisible(true);
    }

    private void loadHistory() {
        File f = new File("history.txt");
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                historyArea.append(line + "\n");
            }
        } catch (IOException e) { }
    }

    private void clearHistoryFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("history.txt"))) {
            pw.print("");
        } catch (IOException e) { }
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