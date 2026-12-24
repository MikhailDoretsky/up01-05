import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Calc
{
    static final int CostsRezka = 6000;
    static final int CostsC245 = 74000;
    static final int CostsC345 = 81000;
    static final int CostsStalNerj = 190000;

    static final String HISTORY_FILE = "history.txt";
    static final String JOURNAL_FILE = "journal.txt";

    static int ValueMaterInt = 0;
    static int valueTons = 0;
    static boolean ValueRezka = false;
    static int result = 0;

    // ── прочитать поля ──
    public static void readFields(String marka, int tons, String rezka)
    {
        if ("C245".equals(marka)) ValueMaterInt = CostsC245;
        else if ("C345".equals(marka)) ValueMaterInt = CostsC345;
        else if ("Нержавеющая".equals(marka)) ValueMaterInt = CostsStalNerj;

        valueTons = tons;
        ValueRezka = "да".equalsIgnoreCase(rezka.trim());
    }

    // ── ввод годен? ──
    public static boolean inputAccepted(String rezka)
    {
        if (valueTons <= 0) return false;
        String r = rezka.trim();
        return "нет".equalsIgnoreCase(r) || "да".equalsIgnoreCase(r);
    }

    // ── расчёт ──
    public static void lineTotal() { result = ValueMaterInt * valueTons; }
    public static boolean needCut() { return ValueRezka; }
    public static void addCut() { result += CostsRezka; }

    // ── фраза результата ──
    public static String showResult()
    {
        return "Заказ в производство: " + result;
    }

    // ── строка истории ──
    public static String buildHistoryLine(String employee, String marka, String tons, String rezka)
    {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String phrase = "Заказ в производство: " + result;

        if (employee != null && !employee.trim().isEmpty())
        {
            return time + ", " + employee + ", " + marka + ", " + tons + ", " + rezka + " — " + phrase;
        }
        else
        {
            return time + ", " + marka + ", " + tons + ", " + rezka + " — " + phrase;
        }
    }

    // ── запись в историю ──
    public static void addHistory(String line)
    {
        try {
            Files.write(Paths.get(HISTORY_FILE),
                (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            System.out.println("Ошибка записи истории: " + e.getMessage());
        }
    }

    // ── журнал: [INFO] ──
    public static void writeJournalInfo(String employee, String marka, String tons, String rezka)
    {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String phrase = "Заказ в производство: " + result;
        if (employee != null && !employee.trim().isEmpty())
        {
            writeJournal("[INFO] " + time + ", " + employee + ", " + marka + ", " + tons + ", " + rezka + " — " + phrase);
        }
        else
        {
            writeJournal("[INFO] " + time + ", " + marka + ", " + tons + ", " + rezka + " — " + phrase);
        }
    }

    // ── журнал: [ERROR] ──
    public static void writeJournalError(String employee, String marka, String tons, String rezka)
    {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (employee != null && !employee.trim().isEmpty())
        {
            writeJournal("[ERROR] " + time + ", " + employee + ", " + marka + ", " + tons + ", " + rezka + " — Ввод не принят");
        }
        else
        {
            writeJournal("[ERROR] " + time + ", " + marka + ", " + tons + ", " + rezka + " — Ввод не принят");
        }
    }

    // ── журнал: [INFO] очистка ──
    public static void writeJournalClear(String employee)
    {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (employee != null && !employee.trim().isEmpty())
        {
            writeJournal("[INFO] " + time + ", " + employee + " — История очищена");
        }
        else
        {
            writeJournal("[INFO] " + time + " — История очищена");
        }
    }

    // ── дозапись в журнал ──
    private static void writeJournal(String line)
    {
        try {
            Files.write(Paths.get(JOURNAL_FILE),
                (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            System.out.println("Ошибка записи журнала: " + e.getMessage());
        }
    }
}