"""Layout and relationship specs of the class diagrams (see gen_class_diagrams.py).

rows        boxes of each row, left to right; a (name, x) tuple pins the x position, None leaves a gap
edges       (source, target, kind, options); kinds gen real comp agg assoc plain dep
            options m1/m2 = multiplicity next to source/target, route, label, p1/p2 label positions
compact     boxes drawn with the name only (they are detailed in another figure)
The generator checks every edge against the Java sources, so a figure cannot show a relationship the code lacks.
"""

SPECS = {}

SPECS["model"] = dict(
    rows=[
        [("PasswordHash", -0.5), ("User", 6.9), ("TaskList", 13.6)],
        [("Priority", 3.0), ("Task", 11.0), ("TaskStatus", 17.0)],
    ],
    default_max=8,
    edges=[
        ("User", "PasswordHash", "assoc", dict(m1="1", m2="1")),
        ("TaskList", "User", "assoc", dict(m1="0..*", m2="1", label="owner")),
        ("Task", "TaskList", "assoc", dict(m1="0..*", m2="1", label="list")),
        ("Task", "Priority", "assoc", dict(m1="0..*", m2="1")),
        ("Task", "TaskStatus", "assoc", dict(m1="0..*", m2="1")),
    ],
)

SPECS["repository"] = dict(
    rows=[
        [("User", -10.0), ("TaskList", 0.0), ("Task", 10.0)],
        [("UserRepository", -10.0), ("TaskListRepository", 0.0), ("TaskRepository", 10.0)],
        [("InMemoryUserRepository", -10.0), ("InMemoryTaskListRepository", 0.0), ("InMemoryTaskRepository", 10.0)],
        [("DataAccessException", 0.0)],
    ],
    compact={"User", "TaskList", "Task"},
    default_max=7,
    edges=[
        ("UserRepository", "User", "dep"),
        ("TaskListRepository", "TaskList", "dep"),
        ("TaskRepository", "Task", "dep"),
    ],
)

SPECS["service"] = dict(
    rows=[
        [("AccountService", -9.0), ("TaskListService", 0.0), ("TaskService", 9.5)],
        [("DefaultAccountService", -9.0), ("DefaultTaskListService", 0.0), ("DefaultTaskService", 9.5)],
        [("Session", -9.0), ("OwnedItems", 0.5), ("StorageFailureTranslator", 9.5)],
        [("ListSummary", -3.5), ("StatusChange", 3.5)],
    ],
    default_max=6,
    auto_assoc=True,
)

SPECS["exceptions"] = dict(
    rows=[
        ["ServiceException"],
        ["NotFoundException", "NotLoggedInException", "ValidationException", "ConflictException"],
        ["OperationNotAllowedException", "AuthenticationException", "StorageUnavailableException"],
    ],
)

SPECS["cli"] = dict(
    rows=[
        [("ConsoleApp", 0.0)],
        [("Menu", -10.5), ("AccountCommands", -3.4), ("ListCommands", 3.0), ("TaskCommands", 9.6)],
        [("MenuEntry", -10.5), ("AccountService", -3.4), ("TaskListService", 3.0), ("TaskService", 9.6)],
        [("InputRejectedException", -4.0), ("ConsoleIO", 0.6), ("EndOfInputException", 6.5)],
    ],
    compact={"AccountService", "TaskListService", "TaskService"},
    default_max=8,
    edges=[
        ("ConsoleApp", "Menu", "assoc", dict(m2="2")),
        ("ConsoleApp", "AccountCommands", "dep", dict(label="creates")),
        ("ConsoleApp", "ListCommands", "dep", dict(label="creates")),
        ("ConsoleApp", "TaskCommands", "dep", dict(label="creates")),
        ("Menu", "MenuEntry", "assoc", dict(m1="1", m2="0..*")),
        ("AccountCommands", "AccountService", "assoc"),
        ("ListCommands", "TaskListService", "assoc"),
        ("TaskCommands", "TaskService", "assoc"),
        ("ConsoleIO", "InputRejectedException", "dep"),
        ("ConsoleIO", "EndOfInputException", "dep"),
    ],
)
