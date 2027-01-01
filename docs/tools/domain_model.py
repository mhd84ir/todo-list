"""The domain model of the To Do List application.

Entities have an identity (a username or a number); value objects are compared by value and never change.
Fields and methods are written the way they appear in the Java model classes; plain getters are left out of the boxes.
"""

CLASSES = [
    {"name": "PasswordHash", "stereotype": "value object", "x": 2.7, "y": 0.0,
     "fields": ["- salt: byte[]", "- hash: byte[]"],
     "methods": ["+ of(rawPassword: String): PasswordHash", "+ matches(rawPassword: String): boolean"]},
    {"name": "User", "stereotype": "entity", "x": 11.1, "y": 0.0,
     "fields": ["- username: String", "- passwordHash: PasswordHash"],
     "methods": ["+ passwordMatches(rawPassword: String): boolean"]},
    {"name": "TaskList", "stereotype": "entity", "x": 19.1, "y": 0.0,
     "fields": ["- id: int", "- name: String", "- owner: User"],
     "methods": ["+ isOwnedBy(user: User): boolean"]},
    {"name": "Task", "stereotype": "entity", "x": 19.1, "y": -4.9,
     "fields": ["- id: int", "- list: TaskList", "- title: String", "- priority: Priority",
                "- deadline: LocalDate [0..1]", "- status: TaskStatus"],
     "methods": ["+ isDone(): boolean", "+ isOverdue(today: LocalDate): boolean", "+ isOwnedBy(user: User): boolean",
                 "+ edit(title: String, priority: Priority,\ndeadline: LocalDate): void",
                 "+ markDone(): void", "+ markNotDone(): void"]},
    {"name": "Priority", "stereotype": "value object", "x": 8.7, "y": -5.6,
     "fields": ["LOW", "MEDIUM", "HIGH"],
     "methods": ["+ label(): String", "+ fromInput(text: String): Optional<Priority>"]},
    {"name": "TaskStatus", "stereotype": "value object", "x": 28.3, "y": -5.6,
     "fields": ["NOT_DONE", "DONE"],
     "methods": ["+ label(): String"]},
]

# kind "nav" is a navigable association (the arrow points to the class the source keeps a reference to),
# "comp" a composition drawn from the whole to the part
RELATIONS = [
    {"from": "User", "to": "PasswordHash", "kind": "nav", "from_mult": "1", "to_mult": "1",
     "role": "passwordHash", "anchors": ("west", "east")},
    {"from": "TaskList", "to": "User", "kind": "nav", "from_mult": "0..*", "to_mult": "1",
     "role": "owner", "anchors": ("west", "east")},
    {"from": "Task", "to": "TaskList", "kind": "nav", "from_mult": "0..*", "to_mult": "1",
     "role": "list", "anchors": ("north", "south")},
    {"from": "Task", "to": "Priority", "kind": "nav", "from_mult": "0..*", "to_mult": "1",
     "role": "priority", "anchors": ("west", "east")},
    {"from": "Task", "to": "TaskStatus", "kind": "nav", "from_mult": "0..*", "to_mult": "1",
     "role": "status", "anchors": ("east", "west")},
]
