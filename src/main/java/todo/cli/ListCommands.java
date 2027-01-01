package todo.cli;

import java.util.List;
import todo.model.TaskList;
import todo.service.ListSummary;
import todo.service.TaskListService;

/** The menu entries of stories 4 to 6. */
final class ListCommands {

    private final ConsoleIO io;
    private final TaskListService lists;

    ListCommands(ConsoleIO io, TaskListService lists) {
        this.io = io;
        this.lists = lists;
    }

    List<MenuEntry> entries() {
        return List.of(
                new MenuEntry("1", "ایجاد فهرست", this::createList),
                new MenuEntry("2", "مشاهده‌ی فهرست‌ها", this::viewLists),
                new MenuEntry("3", "حذف فهرست", this::deleteList));
    }

    private void createList() {
        String name = io.ask("نام فهرست: ");
        TaskList list = lists.createList(name);
        io.say("فهرست «" + list.getName() + "» با شناسه‌ی " + list.getId() + " ساخته شد");
    }

    private void viewLists() {
        List<ListSummary> summaries = lists.viewLists();
        if (summaries.isEmpty()) {
            io.say("هنوز فهرستی ندارید");
            return;
        }
        for (ListSummary summary : summaries) {
            io.say("شناسه: " + summary.list().getId() + " | نام: " + summary.list().getName()
                    + " | کارهای انجام‌نشده: " + summary.notDoneCount());
        }
    }

    private void deleteList() {
        int id = io.askNumber("شناسه‌ی فهرست: ");
        lists.deleteList(id);
        io.say("فهرست حذف شد");
    }
}
