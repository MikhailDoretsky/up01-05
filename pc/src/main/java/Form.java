import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.client.j2se.MatrixToImageWriter;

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

    static JLabel qrLabel;
    static JLabel qrCaption;
    static Timer qrTimer;
    static int qrIndex = 0;
    static List<String> qrChunks = new ArrayList<>();

    public static void main(String[] args)
    {
        frame = new JFrame("Завод металлоконструкций «Пролёт»");
        frame.setLayout(null);

        ImageIcon icon = new ImageIcon("src/images/icon.png");
        frame.setIconImage(icon.getImage());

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
        JButton sendButton = new JButton("Передать на телефон");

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
        sendButton.setBounds(0, 90, 200, 25);
        TextResult.setBounds(0, 120, 250, 21);

        LeftPanel.add(textvarstali);
        LeftPanel.add(varcombo);
        LeftPanel.add(textrezka);
        LeftPanel.add(rezkaField);
        LeftPanel.add(TextTons);
        LeftPanel.add(ComboTons);
        LeftPanel.add(calcButton);
        LeftPanel.add(clearButton);
        LeftPanel.add(sendButton);
        LeftPanel.add(TextResult);
        frame.add(LeftPanel);

        historyModel = new DefaultListModel<>();
        historyList = new JList<>(historyModel);
        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setBounds(20, 240, 660, 150);

        historyEmptyLabel = new JLabel("История пуста");
        historyEmptyLabel.setBounds(20, 240, 660, 20);

        JPanel historyPanel = new JPanel(null);
        historyPanel.setBounds(0, 0, 700, 400);
        historyPanel.add(historyScroll);
        historyPanel.add(historyEmptyLabel);
        frame.add(historyPanel);

        qrLabel = new JLabel();
        qrLabel.setBounds(20, 400, 200, 200);
        qrLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        qrCaption = new JLabel("");
        qrCaption.setBounds(20, 605, 400, 20);

        frame.add(qrLabel);
        frame.add(qrCaption);

        loadHistory();

        calcButton.addActionListener(e -> start());
        clearButton.addActionListener(e -> clearHistory());
        sendButton.addActionListener(e -> startTransfer());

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
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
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

    static void start()
    {
        String marka = (String) varcombo.getSelectedItem();
        int tons = (Integer) ComboTons.getSelectedItem();
        String rezka = rezkaField.getText();

        Calc.readFields(marka, tons, rezka);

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

    // ── Передача на телефон: запуск ──
    static void startTransfer()
    {
        qrChunks = buildQrData();
        qrIndex = 0;
        if (qrTimer != null && qrTimer.isRunning()) qrTimer.stop();

        qrTimer = new Timer(2000, e -> showNextChunk());
        qrTimer.start();
        showNextChunk();
    }

    static void showNextChunk()
    {
        if (qrChunks.isEmpty()) return;
        String chunk = qrChunks.get(qrIndex);

        qrCaption.setText("QR для телефона");
        qrLabel.setIcon(makeQrIcon(chunk));

        qrIndex = (qrIndex + 1) % qrChunks.size();
    }

    // ── URL с данными ──
    static List<String> buildQrData()
    {
        List<String> chunks = new ArrayList<>();

        String marka = (String) varcombo.getSelectedItem();
        int tons = (Integer) ComboTons.getSelectedItem();
        String rezka = rezkaField.getText().trim();
        String employee = employeeField.getText().trim();

        String url = "http://192.168.1.10:8000/mobile/index.html"
            + "?marka=" + java.net.URLEncoder.encode(marka, StandardCharsets.UTF_8)
            + "&tons=" + tons
            + "&rezka=" + java.net.URLEncoder.encode(rezka, StandardCharsets.UTF_8)
            + "&employee=" + java.net.URLEncoder.encode(employee, StandardCharsets.UTF_8);

        chunks.add(url);
        return chunks;
    }

    static ImageIcon makeQrIcon(String text)
    {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 2);

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, 200, 200, hints);

            return new ImageIcon(MatrixToImageWriter.toBufferedImage(matrix));
        } catch (Exception e) {
            return new ImageIcon(new java.awt.image.BufferedImage(200, 200, java.awt.image.BufferedImage.TYPE_INT_RGB));
        }
    }
}