import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final Storage storage = new Storage();

    public static void main(String[] args) throws IOException {
        System.out.println("=== Health and Stress Manager ===");
        while (true) {
            System.out.println("\n1. Daily check-in\n2. View history\n3. Weekly summary\n4. BMI calculator\n5. Breathing exercise\n6. Exit");
            switch ((int) ask("Choose (1-6): ", 1, 6)) {
                case 1 -> checkIn();
                case 2 -> history();
                case 3 -> summary();
                case 4 -> bmi();
                case 5 -> breathe();
                default -> { System.out.println("Take care!"); return; }
            }
        }
    }

    private static double ask(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) System.exit(0);
            try {
                double value = Double.parseDouble(in.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // fall through to the message below
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    private static void checkIn() throws IOException {
        double sleep = ask("Hours of sleep: ", 0, 24);
        int water = (int) ask("Glasses of water: ", 0, 30);
        int exercise = (int) ask("Minutes of exercise: ", 0, 600);
        System.out.println("Rate each from 1 (never) to 5 (very often), for today:");
        String[] questions = {"I felt overwhelmed", "I found it hard to relax", "I felt irritable",
                "I had trouble concentrating", "I worried a lot"};
        int score = 0;
        for (String q : questions) score += (int) ask(q + ": ", 1, 5);

        Entry entry = new Entry(LocalDate.now(), sleep, water, exercise, score);
        storage.save(entry);
        System.out.println("\nStress score: " + score + "/25 (" + entry.stressLevel() + ")");
        if (sleep < 7) System.out.println("Tip: aim for at least 7 hours of sleep.");
        if (exercise < 30) System.out.println("Tip: a short walk can help you reach 30 active minutes.");
        if (score > 18) System.out.println("Consider talking to someone you trust or a health professional.");
    }

    private static void history() throws IOException {
        List<Entry> entries = storage.load();
        if (entries.isEmpty()) { System.out.println("No entries yet."); return; }
        System.out.printf("%-12s %-6s %-6s %-9s %s%n", "Date", "Sleep", "Water", "Exercise", "Stress");
        for (Entry e : entries) {
            System.out.printf("%-12s %-6.1f %-6d %-9d %d (%s)%n", e.date(), e.sleepHours(),
                    e.waterGlasses(), e.exerciseMinutes(), e.stressScore(), e.stressLevel());
        }
    }

    private static void summary() throws IOException {
        LocalDate start = LocalDate.now().minusDays(6);
        List<Entry> week = storage.load().stream().filter(e -> !e.date().isBefore(start)).toList();
        if (week.isEmpty()) { System.out.println("No entries in the last 7 days."); return; }
        System.out.printf("Entries: %d%nAverage sleep: %.1f h%nAverage stress: %.1f/25%nTotal exercise: %d min%n",
                week.size(),
                week.stream().mapToDouble(Entry::sleepHours).average().orElse(0),
                week.stream().mapToInt(Entry::stressScore).average().orElse(0),
                week.stream().mapToInt(Entry::exerciseMinutes).sum());
    }

    private static void bmi() {
        double weight = ask("Weight in kg: ", 20, 300);
        double height = ask("Height in cm: ", 100, 250) / 100;
        double bmi = weight / (height * height);
        String group = bmi < 18.5 ? "Underweight" : bmi < 25 ? "Normal" : bmi < 30 ? "Overweight" : "Obese";
        System.out.printf("BMI: %.1f (%s, general adult range)%n", bmi, group);
    }

    private static void breathe() {
        try {
            for (int i = 1; i <= 4; i++) {
                System.out.println("Round " + i + ": breathe in...");
                Thread.sleep(4000);
                System.out.println("Breathe out slowly...");
                Thread.sleep(6000);
            }
            System.out.println("Done. Well done for taking a pause.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
