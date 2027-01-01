
package com.tasks;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class CsvTaskRepository implements TaskRepository {

    private final Path file;

    public CsvTaskRepository(Path file) {
        this.file = file;
        initialize();
    }

    private void initialize() {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }

            if (!Files.exists(file)) {
                Files.writeString(file,
                    "id,title,description,status,priority,createdAt,updatedAt\n",
                    StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot initialize CSV", e);
        }
    }

    @Override
    public List<Task> findAll() {
        try {
            List<String> lines =
                Files.readAllLines(file, StandardCharsets.UTF_8);

            List<Task> tasks = new ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {

                if (lines.get(i).isBlank()) {
                    continue;
                }

                List<String> c = parseCsv(lines.get(i));

                if (c.size() != 7) {
                    throw new IllegalArgumentException(
                        "Invalid CSV row: " + (i + 1));
                }

                tasks.add(new Task(
                    Long.parseLong(c.get(0)),
                    c.get(1),
                    c.get(2),
                    Task.Status.valueOf(c.get(3)),
                    Task.Priority.valueOf(c.get(4)),
                    LocalDateTime.parse(c.get(5)),
                    LocalDateTime.parse(c.get(6))
                ));
            }

            return tasks;

        } catch (IOException e) {
            throw new RuntimeException("Cannot read CSV", e);
        }
    }

    @Override
    public Optional<Task> findById(long id) {
        return findAll().stream()
            .filter(task -> task.getId() == id)
            .findFirst();
    }

    @Override
    public void save(Task task) {

        List<Task> tasks = findAll();

        tasks.removeIf(t -> t.getId() == task.getId());

        tasks.add(task);

        writeAll(tasks);
    }

    @Override
    public void deleteById(long id) {

        List<Task> tasks = findAll();

        tasks.removeIf(t -> t.getId() == id);

        writeAll(tasks);
    }

    private void writeAll(List<Task> tasks) {

        List<String> lines = new ArrayList<>();

        lines.add(
            "id,title,description,status,priority,createdAt,updatedAt"
        );

        for (Task t : tasks) {

            lines.add(String.join(",",
                quote(String.valueOf(t.getId())),
                quote(t.getTitle()),
                quote(t.getDescription()),
                quote(t.getStatus().name()),
                quote(t.getPriority().name()),
                quote(t.getCreatedAt().toString()),
                quote(t.getUpdatedAt().toString())
            ));
        }

        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Cannot write CSV", e);
        }
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsv(String line) {

        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (ch == '"') {

                if (quoted && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    field.append('"');
                    i++;

                } else {
                    quoted = !quoted;
                }

            } else if (ch == ',' && !quoted) {

                fields.add(field.toString());
                field.setLength(0);

            } else {
                field.append(ch);
            }
        }

        fields.add(field.toString());

        return fields;
    }
}