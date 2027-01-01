# To Do List

Individual practical midterm of the *Software Design Principles* course (Amirkabir University of Technology):
a console application for managing daily tasks, written in Java 17 with Maven.

<div dir="rtl">

برنامه‌ی کنسولی مدیریت کارهای روزانه: ثبت‌نام و ورود، ساخت فهرست، افزودن و ویرایش کار، تغییر وضعیت، حذف و دیدن کارهای
عقب‌افتاده. داده‌ها در حافظه نگه داشته می‌شوند. گزارش کامل (داستان‌های دامنه، مدل دامنه، معماری، نمودارهای UML و
مقایسه‌ی رفتار دو نسخه) در فایل <code>docs/Midterm_Report.pdf</code> است.

</div>

## Features

| Story | What the user can do |
| --- | --- |
| 1 | Register with a unique (trimmed) username and a password of at least 8 characters; the password is stored only as a salted PBKDF2 hash |
| 2 | Log in; a wrong username or password shows a message and the user stays a guest |
| 3 | Log out; the list and task menus need a login again |
| 4 | Create a list: name trimmed, 1 to 40 characters, unique per user |
| 5 | View the own lists with id, name and the number of tasks that are not done (0 for an empty list) |
| 6 | Delete a list, only when it has no task at all (a done task blocks it too), with the reason shown |
| 7 | Add a task: title 1 to 80 characters, priority low/medium/high, optional deadline (a valid date, today or later) |
| 8 | View the tasks of a list; a missing deadline is shown as «بدون مهلت» |
| 9 | Edit a task that is not done; the deadline can be removed; nothing is saved when a value is invalid |
| 10 | Change the status of a task; setting the status it already has is rejected; the remaining count is shown |
| 11 | Delete a task in either status after a confirmation; declining keeps the task |
| 12 | List the overdue tasks of all lists (not done, deadline before today), ordered by deadline and then by id |

A user only ever reaches their own lists and tasks. An id that does not exist or belongs to someone else shows
«مورد یافت نشد», and a rejected operation leaves the data unchanged.

## Requirements

- JDK 17 or newer (developed and tested with JDK 21)
- Maven 3.8 or newer (JUnit 5 is downloaded by Maven)
- A terminal that prints UTF-8 (on Windows run `chcp 65001` first)

## Build, test and run

```bash
mvn test                                    # 108 tests, including 27 recorded scenarios
mvn package                                 # builds target/todo-list-1.0-SNAPSHOT.jar
java -jar target/todo-list-1.0-SNAPSHOT.jar # starts the console application
```

Everything the application stores lives in memory and is gone when it exits. For a repeatable run the date of
"today" can be fixed with a system property (the format is `yyyy-MM-dd`):

```bash
java -Dtodo.today=2026-03-10 -jar target/todo-list-1.0-SNAPSHOT.jar
```

The menus are numbered. A guest sees *register*, *log in* and *exit*; after a login the menu offers the list and
task stories 4 to 12, *log out* and *exit*. Enter the number, then answer the prompts. Deadlines are typed as
`yyyy-MM-dd`; an empty answer means "no deadline". Closing the input (Ctrl+D) ends the program cleanly.

## Project structure

```text
.
├── pom.xml
├── README.md
├── src
│   ├── main/java/todo
│   │   ├── Main.java                  composition root: creates the objects and starts the console
│   │   ├── cli/                       console layer: menus, command classes per story group, ConsoleIO
│   │   ├── service/                   service interfaces, Session, typed exceptions, result records
│   │   │   └── impl/                  business rules: Default*Service, OwnedItems, StorageFailureTranslator
│   │   ├── repository/                repository interfaces with documented contracts, DataAccessException
│   │   │   └── memory/                in-memory implementations
│   │   └── model/                     User, PasswordHash, TaskList, Task, Priority, TaskStatus
│   └── test
│       ├── java/todo/...              unit, contract, storage-failure and scenario tests
│       └── resources/scenarios/       27 scenarios (.in) with their recorded transcripts (.out)
├── tools/compare_versions.sh          plays every scenario on two versions and compares the transcripts
└── docs
    ├── Midterm_Report.pdf             the report (Persian)
    ├── Report.tex, sections/          report sources
    ├── DomainDesign.tex               domain stories and domain model only
    ├── diagrams/                      TikZ sources of every diagram (domain stories and UML)
    └── tools/                         generators that draw the diagrams from the Java sources
```

## Architecture in short

| Layer | Package | Responsibility | Knows only |
| --- | --- | --- | --- |
| Console | `todo.cli` | read input, print messages, call the services | service interfaces |
| Service | `todo.service`, `todo.service.impl` | rules of the stories, ownership, validation | repository interfaces, model |
| Repository | `todo.repository`, `.memory` | store and find users, lists and tasks | model |
| Model | `todo.model` | entities and value objects | nothing |

Dependencies point downwards and always to interfaces; the concrete classes are wired together in `todo.Main`
through constructors. Storage errors (`DataAccessException`) are kept apart from "nothing found" (an empty
`Optional` or list) and reach the user as a separate message. The report explains how each of the five SOLID
principles is applied and shows the UML diagrams.

## Tests and the behaviour check

- `ScenarioTest` plays 27 scripted console sessions (`src/test/resources/scenarios/*.in`) and compares the output
  with the transcripts recorded on the first, unstructured version (tag `v1-initial`).
- Contract tests run the same checks on every repository implementation; service tests use in-memory
  repositories; `StorageFailureTest` injects storage failures.
- `tools/compare_versions.sh` builds `v1-initial` and the current tree and prints, for every scenario, whether
  both versions give the recorded transcript and the same output (27 of 27 do).

## Rebuilding the documents

The diagrams are generated from the Java sources, so they follow the code. With Python 3 and XeLaTeX
(fonts B Zar or Vazirmatn; the build falls back to other Persian fonts):

```bash
mvn test                                    # the deployment diagram reads the test count from the reports
cd docs
for g in gen_domain_stories gen_domain_model gen_class_diagrams gen_architecture_diagrams \
         gen_object_diagram gen_activity_diagram gen_sequence_diagram gen_behaviour_table; do python3 tools/$g.py; done
xelatex Report.tex && xelatex Report.tex && xelatex Report.tex
```

XeLaTeX runs three times: the first pass writes the headings and labels, the second one typesets the table of
contents and the third one puts the final page numbers into it and into the "page x of y" footer.

## Git workflow

- `main` holds the finished versions, `develop` is the integration branch, and each stage of the work has its own
  branch that was merged into `develop` with a pull request: `feature/domain-design`,
  `feature/initial-implementation` (tag `v1-initial`), `feature/behavior-baseline`, `feature/layered-refactoring`,
  `feature/uml-diagrams` and `feature/report`. The final `develop` was merged into `main`.
- Commit messages follow `<type>: <short summary>` in English, in the imperative mood, at most 72 characters, with a
  type from `init`, `feat`, `fix`, `style`, `refactor`, `docs`, `test`, `chore`.

## Author

Mohammad Hossein Dehghan (student number 40213415)
