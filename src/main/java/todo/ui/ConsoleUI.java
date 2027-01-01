package todo.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.User;
import todo.service.AccountService;
import todo.service.ListSummary;
import todo.service.ServiceException;
import todo.service.StatusChange;
import todo.service.TaskListService;
import todo.service.TaskService;

/** The console menu: reads lines, calls the services and prints the results. */
public class ConsoleUI {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final BufferedReader in;
    private final PrintStream out;
    private final AccountService accounts;
    private final TaskListService lists;
    private final TaskService tasks;

    public ConsoleUI(BufferedReader in, PrintStream out, AccountService accounts, TaskListService lists,
                     TaskService tasks) {
        this.in = in;
        this.out = out;
        this.accounts = accounts;
        this.lists = lists;
        this.tasks = tasks;
    }

    /** Runs the menu until the user leaves or the input ends. */
    public void run() {
        try {
            boolean running = true;
            while (running) {
                running = accounts.currentUser().isEmpty() ? guestMenu() : userMenu();
            }
        } catch (EndOfInput e) {
            out.println();
        }
    }

    // ---------------------------------------------------------------- menus

    private boolean guestMenu() {
        out.println();
        out.println("=== مدیریت کارهای روزانه ===");
        out.println("1) ثبت‌نام");
        out.println("2) ورود");
        out.println("0) خروج از برنامه");
        String choice = ask("انتخاب شما: ");
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "0" -> {
                out.println("خدانگهدار");
                return false;
            }
            default -> out.println("گزینه‌ی نامعتبر است");
        }
        return true;
    }

    private boolean userMenu() {
        out.println();
        out.println("=== منوی کاربر: " + accounts.currentUser().orElseThrow().getUsername() + " ===");
        out.println("1) ایجاد فهرست");
        out.println("2) مشاهده‌ی فهرست‌ها");
        out.println("3) حذف فهرست");
        out.println("4) افزودن کار");
        out.println("5) مشاهده‌ی کارهای یک فهرست");
        out.println("6) ویرایش کار");
        out.println("7) تغییر وضعیت کار");
        out.println("8) حذف کار");
        out.println("9) کارهای عقب‌افتاده");
        out.println("10) خروج از حساب");
        out.println("0) خروج از برنامه");
        String choice = ask("انتخاب شما: ");
        switch (choice) {
            case "1" -> createList();
            case "2" -> viewLists();
            case "3" -> deleteList();
            case "4" -> addTask();
            case "5" -> viewTasks();
            case "6" -> editTask();
            case "7" -> changeStatus();
            case "8" -> deleteTask();
            case "9" -> overdueTasks();
            case "10" -> logout();
            case "0" -> {
                out.println("خدانگهدار");
                return false;
            }
            default -> out.println("گزینه‌ی نامعتبر است");
        }
        return true;
    }

    // ---------------------------------------------------------------- account stories

    private void register() {
        String username = ask("نام کاربری: ");
        String password = ask("رمز عبور: ");
        try {
            accounts.register(username, password);
            out.println("ثبت‌نام با موفقیت انجام شد؛ اکنون می‌توانید وارد شوید");
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void login() {
        String username = ask("نام کاربری: ");
        String password = ask("رمز عبور: ");
        try {
            User user = accounts.login(username, password);
            out.println("ورود با موفقیت انجام شد. خوش آمدید، " + user.getUsername());
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void logout() {
        accounts.logout();
        out.println("از حساب خارج شدید");
    }

    // ---------------------------------------------------------------- list stories

    private void createList() {
        String name = ask("نام فهرست: ");
        try {
            TaskList list = lists.createList(name);
            out.println("فهرست «" + list.getName() + "» با شناسه‌ی " + list.getId() + " ساخته شد");
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void viewLists() {
        List<ListSummary> summaries = lists.viewLists();
        if (summaries.isEmpty()) {
            out.println("هنوز فهرستی ندارید");
            return;
        }
        for (ListSummary summary : summaries) {
            out.println("شناسه: " + summary.list().getId() + " | نام: " + summary.list().getName()
                    + " | کارهای انجام‌نشده: " + summary.notDoneCount());
        }
    }

    private void deleteList() {
        Integer id = askNumber("شناسه‌ی فهرست: ");
        if (id == null) {
            return;
        }
        try {
            lists.deleteList(id);
            out.println("فهرست حذف شد");
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- task stories

    private void addTask() {
        Integer listId = askNumber("شناسه‌ی فهرست: ");
        if (listId == null) {
            return;
        }
        String title = ask("عنوان کار: ");
        Priority priority = askPriority("اولویت (کم/متوسط/زیاد): ");
        if (priority == null) {
            return;
        }
        String rawDeadline = ask("مهلت (yyyy-MM-dd؛ خالی = بدون مهلت): ");
        LocalDate deadline = parseDeadline(rawDeadline);
        if (deadline == null && !rawDeadline.trim().isEmpty()) {
            return;
        }
        try {
            Task task = tasks.addTask(listId, title, priority, deadline);
            out.println("کار «" + task.getTitle() + "» با شناسه‌ی " + task.getId() + " به فهرست «"
                    + task.getList().getName() + "» اضافه شد");
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void viewTasks() {
        Integer listId = askNumber("شناسه‌ی فهرست: ");
        if (listId == null) {
            return;
        }
        try {
            List<Task> found = tasks.tasksOf(listId);
            if (found.isEmpty()) {
                out.println("این فهرست کاری ندارد");
                return;
            }
            for (Task task : found) {
                out.println("شناسه: " + task.getId() + " | عنوان: " + task.getTitle()
                        + " | اولویت: " + task.getPriority().label()
                        + " | مهلت: " + deadlineText(task)
                        + " | وضعیت: " + task.getStatus().label());
            }
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void editTask() {
        Integer taskId = askNumber("شناسه‌ی کار: ");
        if (taskId == null) {
            return;
        }
        String title = ask("عنوان جدید: ");
        Priority priority = askPriority("اولویت جدید (کم/متوسط/زیاد): ");
        if (priority == null) {
            return;
        }
        String rawDeadline = ask("مهلت جدید (yyyy-MM-dd؛ خالی = حذف مهلت): ");
        LocalDate deadline = parseDeadline(rawDeadline);
        if (deadline == null && !rawDeadline.trim().isEmpty()) {
            return;
        }
        try {
            tasks.editTask(taskId, title, priority, deadline);
            out.println("کار ویرایش شد");
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void changeStatus() {
        Integer taskId = askNumber("شناسه‌ی کار: ");
        if (taskId == null) {
            return;
        }
        String choice = ask("وضعیت جدید (1 = انجام‌شده، 2 = انجام‌نشده): ").trim();
        TaskStatus target;
        if (choice.equals("1")) {
            target = TaskStatus.DONE;
        } else if (choice.equals("2")) {
            target = TaskStatus.NOT_DONE;
        } else {
            out.println("وضعیت باید ۱ یا ۲ باشد");
            return;
        }
        try {
            StatusChange change = tasks.changeStatus(taskId, target);
            out.println("وضعیت کار «" + change.task().getTitle() + "» به «" + target.label() + "» تغییر کرد");
            out.println("کارهای انجام‌نشده‌ی فهرست «" + change.task().getList().getName() + "»: "
                    + change.remainingInList());
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void deleteTask() {
        Integer taskId = askNumber("شناسه‌ی کار: ");
        if (taskId == null) {
            return;
        }
        try {
            Task task = tasks.findTask(taskId);
            String answer = ask("کار «" + task.getTitle() + "» حذف شود؟ (بله/خیر): ").trim();
            if (answer.equals("بله") || answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
                tasks.deleteTask(taskId);
                out.println("کار حذف شد");
            } else {
                out.println("حذف انجام نشد؛ کار در فهرست باقی ماند");
            }
        } catch (ServiceException e) {
            out.println(e.getMessage());
        }
    }

    private void overdueTasks() {
        List<Task> overdue = tasks.overdueTasks();
        if (overdue.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای وجود ندارد");
            return;
        }
        for (Task task : overdue) {
            out.println("شناسه: " + task.getId() + " | فهرست: " + task.getList().getName()
                    + " | عنوان: " + task.getTitle()
                    + " | اولویت: " + task.getPriority().label()
                    + " | مهلت: " + task.getDeadline());
        }
    }

    // ---------------------------------------------------------------- input helpers

    private String ask(String prompt) {
        out.print(prompt);
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInput();
            }
            return line;
        } catch (IOException e) {
            throw new EndOfInput();
        }
    }

    /** Reads a whole number; on anything else prints the reason and returns null. */
    private Integer askNumber(String prompt) {
        String text = ask(prompt).trim();
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            out.println("شناسه باید یک عدد صحیح باشد");
            return null;
        }
    }

    private Priority askPriority(String prompt) {
        String text = ask(prompt);
        Priority priority = Priority.fromInput(text).orElse(null);
        if (priority == null) {
            out.println("اولویت باید یکی از «کم»، «متوسط» یا «زیاد» باشد");
        }
        return priority;
    }

    /** Parses a deadline; empty text gives null without a message, a malformed date gives null with one. */
    private LocalDate parseDeadline(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(trimmed, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            out.println("قالب مهلت نادرست است؛ تاریخ میلادی را به‌صورت yyyy-MM-dd وارد کنید");
            return null;
        }
    }

    private static String deadlineText(Task task) {
        return task.getDeadline() == null ? "بدون مهلت" : task.getDeadline().toString();
    }

    /** Thrown to leave the menu loop when the input has ended. */
    private static final class EndOfInput extends RuntimeException {
        EndOfInput() {
            super(null, null, false, false);
        }
    }
}
