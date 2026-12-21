import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class Storage {
    private final Path file = Path.of("health_data.csv");

    public void save(Entry entry) throws IOException {
        Files.writeString(file, entry.toCsv() + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public List<Entry> load() throws IOException {
        List<Entry> entries = new ArrayList<>();
        if (!Files.exists(file)) return entries;
        for (String line : Files.readAllLines(file)) {
            if (!line.isBlank()) entries.add(Entry.fromCsv(line));
        }
        return entries;
    }
}
