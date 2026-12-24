import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.File;

public class Form
{
    static final String HISTORY_FILE = "history.txt";

    static JFrame frame;
    static JComboBox<String> varcombo;
    static JTextField rezkaField;
    static JComboBox<Integer> ComboTons;
    static JLabel TextResult;
    static JTextField employeeField;
    static DefaultListModel<String> historyModel;
    static JList<String> historyList;
    static JLabel historyEmptyLabel;

    public static void main(String[] args)
    {
        frame = new JFrame("Завод металлоконструкций «Пролёт»");
        frame.setLayout(null);

        ImageIcon icon = new ImageIcon("src/images/icon.png");
        frame.setIconImage(icon.getImage());

        // Сотрудник
        JLabel employeeLabel = new JLabel("Сотрудник");
        employeeLabel.setBounds(20, 10, 130, 20);
        employeeField = new JTextField();
        employeeField.setBounds(20, 32, 130, 21);
        String user = System.getProperty("user.name");
        if (user != null && !user.isEmpty()) {
            employeeField.setText(user);
        }
        frame.add(employeeLabel);
        frame.add(employeeField);

        TextResult = new JLabel("Сумма заказа: 0");

        String[] varistali = {"C245", "C345", "Нержавеющая"};
        varcombo = new JComboBox<>(varistali);

        rezkaField = new JTextField();

        DefaultComboBoxModel<Integer> spistons = new DefaultComboBoxModel<>();
        for (int i = 0; i < 100; i++) spistons.addElement(i);
        ComboTons = new JComboBox<>(spistons);

        JButton calcButton = new JButton("Рассчитать");
        JButton clearButton = new JButton("Очистить");

        JLabel textvarstali = new JLabel("Марка стали");
        JLabel textrezka = new JLabel("Нужна ли резка");
        JLabel TextTons = new JLabel("Количество тонн");

        JPanel LeftPanel = new JPanel(null);
        LeftPanel.setBounds(20, 60, 430, 170);

        textvarstali.setBounds(0, 0, 130, 20);
        varcombo.setBounds(0, 22, 130, 21);
        textrezka.setBounds(150, 0, 130, 20);
        rezkaField.setBounds(150, 22, 130, 21);
        TextTons.setBounds(300, 0, 130, 20);
        ComboTons.setBounds(300, 22, 130, 21);
        calcButton.setBounds(0, 55, 130, 25);
        clearButton.setBounds(150, 55, 130, 25);
        TextResult.setBounds(0, 90, 250, 21);

        LeftPanel.add(textvarstali);
        LeftPanel.add(varcombo);
        LeftPanel.add(textrezka);
        LeftPanel.add(rezkaField);
        LeftPanel.add(TextTons);
        LeftPanel.add(ComboTons);
        LeftPanel.add(calcButton);
        LeftPanel.add(clearButton);
        LeftPanel.add(TextResult);
        frame.add(LeftPanel);

        historyModel = new DefaultListModel<>();
        historyList = new JList<>(historyModel);
        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setBounds(20, 240, 660, 200);

        historyEmptyLabel = new JLabel("История пуста");
        historyEmptyLabel.setBounds(20, 240, 660, 20);

        JPanel historyPanel = new JPanel(null);
        historyPanel.setBounds(0, 0, 700, 500);
        historyPanel.add(historyScroll);
        historyPanel.add(historyEmptyLabel);
        frame.add(historyPanel);

        loadHistory();

        calcButton.addActionListener(e -> start());
        clearButton.addActionListener(e -> clearHistory());

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 700);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static void loadHistory()
    {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            historyList.setVisible(false);
            historyEmptyLabel.setVisible(true);
            return;
        }
        try {
            java.util.List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            for (String line : lines) {
                if (!line.trim().isEmpty()) historyModel.addElement(line);
            }
        } catch (Exception e) {
            System.out.println("Ошибка чтения истории: " + e.getMessage());
        }
        if (historyModel.size() > 0) {
            historyEmptyLabel.setVisible(false);
            historyList.setVisible(true);
        } else {
            historyEmptyLabel.setVisible(true);
            historyList.setVisible(false);
        }
    }

    static void clearHistory()
    {
        historyModel.clear();
        historyEmptyLabel.setVisible(true);
        historyList.setVisible(false);

        try {
            Files.write(Paths.get(HISTORY_FILE), new byte[0],
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
            System.out.println("Ошибка очистки истории: " + e.getMessage());
        }

        Calc.writeJournalClear(employeeField.getText());
    }

    // ── кнопка «Рассчитать» ──
    static void start()
    {
        String marka = (String) varcombo.getSelectedItem();
        int tons = (Integer) ComboTons.getSelectedItem();
        String rezka = rezkaField.getText();

        // 1. Прочитать поля
        Calc.readFields(marka, tons, rezka);

        // 2. Проверить ввод
        if (Calc.inputAccepted(rezka))
        {
            Calc.lineTotal();
            if (Calc.needCut()) Calc.addCut();

            String phrase = Calc.showResult();
            TextResult.setText(phrase);

            String line = Calc.buildHistoryLine(
                employeeField.getText(), marka, String.valueOf(tons), rezka.trim());
            historyModel.addElement(line);
            historyEmptyLabel.setVisible(false);
            historyList.setVisible(true);
            Calc.addHistory(line);
            Calc.writeJournalInfo(
                employeeField.getText(), marka, String.valueOf(tons), rezka.trim());
        }
        else
        {
            JOptionPane.showMessageDialog(frame, "Ввод не принят", "Ошибка", JOptionPane.ERROR_MESSAGE);
            Calc.writeJournalError(
                employeeField.getText(), marka, String.valueOf(tons), rezka.trim());
        }
    }
}