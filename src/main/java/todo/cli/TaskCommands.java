package todo.cli;

import java.time.LocalDate;
import java.util.List;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.service.StatusChange;
import todo.service.TaskService;

/** The menu entries of stories 7 to 12. */
final class TaskCommands {

    private final ConsoleIO io;
    private final TaskService tasks;

    TaskCommands(ConsoleIO io, TaskService tasks) {
        this.io = io;
        this.tasks = tasks;
    }

    List<MenuEntry> entries() {
        return List.of(
                new MenuEntry("4", "افزودن کار", this::addTask),
                new MenuEntry("5", "مشاهده‌ی کارهای یک فهرست", this::viewTasks),
                new MenuEntry("6", "ویرایش کار", this::editTask),
                new MenuEntry("7", "تغییر وضعیت کار", this::changeStatus),
                new MenuEntry("8", "حذف کار", this::deleteTask),
                new MenuEntry("9", "کارهای عقب‌افتاده", this::overdueTasks));
    }

    private void addTask() {
        int listId = io.askNumber("شناسه‌ی فهرست: ");
        String title = io.ask("عنوان کار: ");
        Priority priority = io.askPriority("اولویت (کم/متوسط/زیاد): ");
        LocalDate deadline = io.askDeadline("مهلت (yyyy-MM-dd؛ خالی = بدون مهلت): ");
        Task task = tasks.addTask(listId, title, priority, deadline);
        io.say("کار «" + task.getTitle() + "» با شناسه‌ی " + task.getId() + " به فهرست «"
                + task.getList().getName() + "» اضافه شد");
    }

    private void viewTasks() {
        int listId = io.askNumber("شناسه‌ی فهرست: ");
        List<Task> found = tasks.tasksOf(listId);
        if (found.isEmpty()) {
            io.say("این فهرست کاری ندارد");
            return;
        }
        for (Task task : found) {
            io.say("شناسه: " + task.getId() + " | عنوان: " + task.getTitle()
                    + " | اولویت: " + task.getPriority().label()
                    + " | مهلت: " + (task.getDeadline() == null ? "بدون مهلت" : task.getDeadline())
                    + " | وضعیت: " + task.getStatus().label());
        }
    }

    private void editTask() {
        int taskId = io.askNumber("شناسه‌ی کار: ");
        String title = io.ask("عنوان جدید: ");
        Priority priority = io.askPriority("اولویت جدید (کم/متوسط/زیاد): ");
        LocalDate deadline = io.askDeadline("مهلت جدید (yyyy-MM-dd؛ خالی = حذف مهلت): ");
        tasks.editTask(taskId, title, priority, deadline);
        io.say("کار ویرایش شد");
    }

    private void changeStatus() {
        int taskId = io.askNumber("شناسه‌ی کار: ");
        String choice = io.ask("وضعیت جدید (1 = انجام‌شده، 2 = انجام‌نشده): ").trim();
        TaskStatus target;
        if (choice.equals("1")) {
            target = TaskStatus.DONE;
        } else if (choice.equals("2")) {
            target = TaskStatus.NOT_DONE;
        } else {
            io.say("وضعیت باید ۱ یا ۲ باشد");
            return;
        }
        StatusChange change = tasks.changeStatus(taskId, target);
        io.say("وضعیت کار «" + change.task().getTitle() + "» به «" + target.label() + "» تغییر کرد");
        io.say("کارهای انجام‌نشده‌ی فهرست «" + change.task().getList().getName() + "»: " + change.remainingInList());
    }

    private void deleteTask() {
        int taskId = io.askNumber("شناسه‌ی کار: ");
        Task task = tasks.findTask(taskId);
        String answer = io.ask("کار «" + task.getTitle() + "» حذف شود؟ (بله/خیر): ").trim();
        if (answer.equals("بله") || answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
            tasks.deleteTask(taskId);
            io.say("کار حذف شد");
        } else {
            io.say("حذف انجام نشد؛ کار در فهرست باقی ماند");
        }
    }

    private void overdueTasks() {
        List<Task> overdue = tasks.overdueTasks();
        if (overdue.isEmpty()) {
            io.say("کار عقب‌افتاده‌ای وجود ندارد");
            return;
        }
        for (Task task : overdue) {
            io.say("شناسه: " + task.getId() + " | فهرست: " + task.getList().getName()
                    + " | عنوان: " + task.getTitle()
                    + " | اولویت: " + task.getPriority().label()
                    + " | مهلت: " + task.getDeadline());
        }
    }
}
