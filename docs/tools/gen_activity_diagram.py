#!/usr/bin/env python3
"""Generates the TikZ activity diagram of editing a task (story 9), with swimlanes for the three layers.

The figure is drawn from the code path TaskCommands.editTask -> DefaultTaskService.editTask ->
OwnedItems / TaskRepository.findById -> Task.edit. Before drawing, the generator checks that every method and
exception named in the diagram exists in the parsed Java sources, and that the checks of the service happen in the
order the diagram shows.

Run from anywhere:  python3 docs/tools/gen_activity_diagram.py
Output:             docs/diagrams/activity.tex
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import javaparse  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "docs" / "diagrams" / "activity.tex"
TYPES = {t.name: t for t in javaparse.parse_all()}

# (type, method) pairs the diagram talks about
METHODS = [("TaskCommands", "editTask"), ("ConsoleIO", "askNumber"), ("ConsoleIO", "ask"), ("ConsoleIO", "askPriority"),
           ("ConsoleIO", "askDeadline"), ("TaskService", "editTask"), ("DefaultTaskService", "editTask"),
           ("TaskRepository", "findById"), ("Session", "requireUser"), ("Task", "edit"), ("Task", "isDone")]
# the service must do these things in this order
# (the user is required while the argument of owned.task is evaluated, before the lookup itself)
ORDER_IN_EDIT_TASK = ["owned.task(session.requireUser()", "isDone", "validTitle", "checkDeadline", "task.edit"]


def check():
    for type_name, method in METHODS:
        if method not in {m.name for m in TYPES[type_name].methods}:
            raise SystemExit(f"{type_name} has no method {method}")
    source = (javaparse.SRC / TYPES["DefaultTaskService"].path).read_text(encoding="utf-8")
    body = source[source.index("public Task editTask"):]
    body = body[:body.index("\n    }\n")]
    positions = []
    for token in ORDER_IN_EDIT_TASK:
        at = body.find(token)
        if at < 0:
            raise SystemExit(f"DefaultTaskService.editTask does not call {token}")
        positions.append(at)
    if positions != sorted(positions):
        raise SystemExit("the steps of DefaultTaskService.editTask are in another order than in the diagram")
    for exception in ("NotFoundException", "OperationNotAllowedException", "ValidationException"):
        if exception not in TYPES:
            raise SystemExit(f"no type {exception}")
    owned = (javaparse.SRC / TYPES["OwnedItems"].path).read_text(encoding="utf-8")
    if "NotFoundException" not in owned:
        raise SystemExit("OwnedItems does not throw NotFoundException")
    if body.count("ValidationException") + source.count("throw new ValidationException") < 2:
        raise SystemExit("the service does not reject an invalid title and deadline with ValidationException")


LANES = [("Console (cli)", -4.7, 4.3), ("Service", 4.3, 10.7), ("Repository", 10.7, 14.9)]
TOP, BOTTOM = 0.9, -24.6
CX, SX, RX = -2.5, 7.5, 12.8     # the main columns of the three lanes
EX = 2.0                         # the column of the error messages, inside the console lane

NODES = [
    # key, kind, x, y, text
    ("start", "initial", CX, 0, ""),
    ("choose", "act", CX, -1.2, "Choose \\lr{\\sffamily ``Edit task''} in the menu"),
    ("readid", "act", CX, -2.6, "Read the task id"),
    ("d1", "dec", CX, -4.3, "not a whole number?"),
    ("e1", "act", EX, -4.3, "Show the input error"),
    ("x1", "flowfinal", EX, -5.5, ""),
    ("readrest", "act", CX, -6.1, "Read the new title, priority and deadline"),
    ("d2", "dec", CX, -8.0, "priority or date format wrong?"),
    ("e2", "act", EX, -8.0, "Show the input error"),
    ("x2", "flowfinal", EX, -9.2, ""),
    ("call", "act", CX, -9.7, "Call \\lr{\\sffamily TaskService.editTask(id, title, priority, deadline)}"),
    ("login", "act", SX, -9.7, "Require a logged-in user (\\lr{\\sffamily Session})"),
    ("find", "act", SX, -11.3, "Find the task of this user"),
    ("repo", "act", RX, -11.3, "\\lr{\\sffamily findById(taskId)}"),
    ("d3", "dec", SX, -13.0, "found and owned by the user?"),
    ("e3", "act", EX, -13.0, "Show ``not found''"),
    ("x3", "flowfinal", EX, -14.2, ""),
    ("d4", "dec", SX, -14.8, "task is done?"),
    ("e4", "act", EX, -14.8, "Show the reason: a done task cannot be edited"),
    ("x4", "flowfinal", EX, -16.2, ""),
    ("title", "act", SX, -16.3, "Check the title: 1 to 80 characters after trimming"),
    ("d5", "dec", SX, -18.1, "title invalid?"),
    ("e5", "act", EX, -18.1, "Show the reason"),
    ("x5", "flowfinal", EX, -19.3, ""),
    ("deadline", "act", SX, -19.6, "Check the deadline: not before today"),
    ("d6", "dec", SX, -21.3, "deadline invalid?"),
    ("e6", "act", EX, -21.3, "Show the reason"),
    ("x6", "flowfinal", EX, -22.5, ""),
    ("edit", "act", SX, -22.8, "Replace title, priority and deadline of the task"),
    ("ok", "act", CX, -22.8, "Show ``task edited''"),
    ("end", "final", CX, -24.0, ""),
]

FLOWS = [
    "(start) -- (choose)", "(choose) -- (readid)", "(readid) -- (d1)",
    "(d1) -- node[guard,above]{yes} (e1)", "(e1) -- (x1)", "(d1) -- node[guard,right]{no} (readrest)",
    "(readrest) -- (d2)", "(d2) -- node[guard,above]{yes} (e2)", "(e2) -- (x2)", "(d2) -- node[guard,right]{no} (call)",
    "(call) -- (login)", "(login) -- (find)", "(find) -- (repo)", "(repo.south) |- (d3.east)",
    "(d3) -- node[guard,above]{no} (e3)", "(e3) -- (x3)", "(d3) -- node[guard,right]{yes} (d4)",
    "(d4) -- node[guard,above]{yes} (e4)", "(e4) -- (x4)", "(d4) -- node[guard,right]{no} (title)",
    "(title) -- (d5)", "(d5) -- node[guard,above]{yes} (e5)", "(e5) -- (x5)", "(d5) -- node[guard,right]{no} (deadline)",
    "(deadline) -- (d6)", "(d6) -- node[guard,above]{yes} (e6)", "(e6) -- (x6)", "(d6) -- node[guard,right]{no} (edit)",
    "(edit) -- (ok)", "(ok) -- (end)",
]


def main():
    check()
    out = ["% generated by docs/tools/gen_activity_diagram.py -- do not edit by hand",
           "\\begin{tikzpicture}[>=Stealth,yscale=0.92]"]
    for title, x0, x1 in LANES:
        out.append(f"\\fill[lane] ({x0},{TOP}) rectangle ({x1},{BOTTOM});")
    for title, x0, x1 in LANES:
        out.append(f"\\node[lanehead,minimum width={x1 - x0}cm,anchor=south west] at ({x0},{TOP}) {{\\lr{{\\sffamily {title}}}}};")
    for key, kind, x, y, text in NODES:
        extra = ",text width=3.3cm" if kind == "act" and x in (CX, SX) else (",text width=2.5cm" if kind == "act" else "")
        if kind == "dec":
            extra = ",text width=2.3cm" if x == SX else ",text width=2.5cm"
        body = f"{{\\lr{{\\sffamily {text}}}}}" if text else "{}"
        out.append(f"\\node[{kind}{extra}] ({key}) at ({x},{y}) {body};")
    out += [f"\\draw[flow] {f};" for f in FLOWS]
    out.append("\\end{tikzpicture}")
    OUT.write_text("\n".join(out) + "\n", encoding="utf-8")
    print(f"activity.tex: {len(NODES)} nodes, {len(FLOWS)} flows")


if __name__ == "__main__":
    main()
