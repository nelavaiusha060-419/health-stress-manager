import java.time.LocalDate;

public record Entry(LocalDate date, double sleepHours, int waterGlasses, int exerciseMinutes, int stressScore) {
    public String toCsv() {
        return date + "," + sleepHours + "," + waterGlasses + "," + exerciseMinutes + "," + stressScore;
    }

    public static Entry fromCsv(String line) {
        String[] p = line.split(",");
        return new Entry(LocalDate.parse(p[0]), Double.parseDouble(p[1]), Integer.parseInt(p[2]),
                Integer.parseInt(p[3]), Integer.parseInt(p[4]));
    }

    public String stressLevel() {
        if (stressScore <= 11) return "Low";
        if (stressScore <= 18) return "Moderate";
        return "High";
    }
}
