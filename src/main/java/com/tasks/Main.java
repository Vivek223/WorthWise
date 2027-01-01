
package com.tasks;

import java.nio.file.Path;
import java.util.List;

public class Main {

    private final TaskService service;

    private Main() {
        Path csvFile = Path.of("data/tasks/tasks.csv");


        TaskRepository repository =
            new CsvTaskRepository(csvFile);

        service = new TaskService(repository);
    }

    public static void main(String[] args) {

        try {
            if (args.length == 0 ||
                args[0].equalsIgnoreCase("help")) {

                printHelp();
                return;
            }

            new Main().execute(args);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private void execute(String[] args) {

        switch (args[0].toLowerCase()) {

            case "list" ->
                list(args.length > 1 ? args[1] : "all");

            case "show" ->
                show(parseId(args, 1));

            case "add" ->
                add(args);

            case "update" ->
                update(args);

            case "complete" ->
                System.out.println(
                    "Completed: " +
                    service.complete(parseId(args, 1)).getTitle()
                );

            case "delete" -> {
                long id = parseId(args, 1);
                service.delete(id);
                System.out.println("Deleted task " + id);
            }

            default -> printHelp();
        }
    }

    private void list(String filter) {

        System.out.println("listing tasks.. ");
        List<Task> tasks = service.list();

        tasks = tasks.stream()
            .filter(t -> switch (filter.toLowerCase()) {
                case "active" ->
                    t.getStatus() != Task.Status.DONE;
                case "todo" ->
                    t.getStatus() == Task.Status.TODO;
                case "in-progress" ->
                    t.getStatus() == Task.Status.IN_PROGRESS;
                case "completed", "done" ->
                    t.getStatus() == Task.Status.DONE;
                default -> true;
            })
            .toList();

        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        System.out.printf(
            "%-5s %-12s %-10s %s%n",
            "ID", "STATUS", "PRIORITY", "TITLE"
        );

        System.out.println(
            "-------------------------------------------------------"
        );

        for (Task t : tasks) {
            System.out.printf(
                "%-5d %-12s %-10s %s%n",
                t.getId(),
                t.getStatus(),
                t.getPriority(),
                t.getTitle()
            );
        }
    }

    private void show(long id) {

        Task t = service.get(id);

        System.out.println("ID          : " + t.getId());
        System.out.println("Title       : " + t.getTitle());
        System.out.println("Description : " + t.getDescription());
        System.out.println("Status      : " + t.getStatus());
        System.out.println("Priority    : " + t.getPriority());
        System.out.println("Created     : " + t.getCreatedAt());
        System.out.println("Updated     : " + t.getUpdatedAt());
    }

    private void add(String[] args) {

        if (args.length < 2) {
            throw new IllegalArgumentException(
                "add <title> [<description>] [LOW|MEDIUM|HIGH]"
            );
        }

        String title = args[1];
        String description =
            args.length > 2 ? args[2] : "";

        Task.Priority priority =
            args.length > 3
                ? Task.Priority.valueOf(args[3].toUpperCase())
                : Task.Priority.MEDIUM;

        Task task = service.add(title, description, priority);

        System.out.println(
            "Created task " + task.getId() + ": " + task.getTitle()
        );
    }

    private void update(String[] args) {

        if (args.length < 6) {
            throw new IllegalArgumentException(
                "update <id> <title> <description> " +
                "<TODO|IN_PROGRESS|DONE> <LOW|MEDIUM|HIGH>"
            );
        }

        Task task = service.update(
            parseId(args, 1),
            args[2],
            args[3],
            Task.Status.valueOf(args[4].toUpperCase()),
            Task.Priority.valueOf(args[5].toUpperCase())
        );

        System.out.println("Updated task " + task.getId());
    }

    private static long parseId(String[] args, int index) {

        if (args.length <= index) {
            throw new IllegalArgumentException("Task ID required");
        }

        return Long.parseLong(args[index]);
    }

    private static void printHelp() {

        System.out.println("""
            TASK TRACKER

            Commands:

            list [all|active|todo|in-progress|completed]

            show <id>

            add "title" ["description"] [LOW|MEDIUM|HIGH]

            update <id> "title" "description"
                  <TODO|IN_PROGRESS|DONE> <LOW|MEDIUM|HIGH>

            complete <id>

            delete <id>

            help
            """);
    }
}