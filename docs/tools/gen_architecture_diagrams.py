#!/usr/bin/env python3
"""Generates the TikZ component and deployment diagrams of the report.

The component boxes are grouped from the parsed Java packages (type counts are read from the sources), and the
deployment diagram takes the artifact name, version, main class and Java release from pom.xml and the number of
tests from the Surefire reports, so neither diagram can drift from the build.

Run from anywhere:  python3 docs/tools/gen_architecture_diagrams.py
Output:             docs/diagrams/component.tex, docs/diagrams/deployment.tex
"""
import math
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import javaparse  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "docs" / "diagrams"
TYPES = javaparse.parse_all()


# ----------------------------------------------------------------------------- code facts
def select(*layers):
    return [t for t in TYPES if t.layer in layers]


def counts(types):
    interfaces = sum(t.kind == "interface" for t in types)
    return interfaces, len(types) - interfaces


def tex(text):
    return text.replace("_", "\\_").replace("&", "\\&")


cli = select("cli")
services_api = select("service")
services_impl = select("service.impl")
repository = select("repository", "repository.memory")
model = select("model")
root = select("root")
service_interfaces = [t for t in services_api if t.kind == "interface"]


def pom_value(tag):
    return re.search(rf"<{tag}>([^<]+)</{tag}>", (ROOT / "pom.xml").read_text(encoding="utf-8")).group(1)


def test_count():
    """Number of executed tests, summed from the Surefire reports (run mvn test first)."""
    total = 0
    for report in (ROOT / "target" / "surefire-reports").glob("TEST-*.xml"):
        total += int(re.search(r'<testsuite [^>]*\btests="(\d+)"', report.read_text(encoding="utf-8")).group(1))
    if total == 0:
        raise SystemExit("no Surefire reports found; run 'mvn -o test' before generating the diagrams")
    return total


ARTIFACT, VERSION = pom_value("artifactId"), pom_value("version")
JAVA_RELEASE = pom_value("maven.compiler.release")
MAIN_CLASS = pom_value("mainClass")


# ----------------------------------------------------------------------------- component diagram
class Comp:
    def __init__(self, key, cx, cy, w, h, title, lines, fill="cSRP!9"):
        self.key, self.cx, self.cy, self.w, self.h = key, cx, cy, w, h
        self.title, self.lines, self.fill = title, lines, fill

    def edge(self, side, offset=0.0):
        x, y = self.cx, self.cy
        if side == "n":
            return x + offset, y + self.h / 2
        if side == "s":
            return x + offset, y - self.h / 2
        if side == "e":
            return x + self.w / 2, y + offset
        return x - self.w / 2, y + offset

    def tikz(self):
        body = "\\\\".join(f"\\lr{{\\sffamily \\fontsize{{6.2}}{{7.4}}\\selectfont {l}}}" for l in self.lines)
        x0, y1 = self.cx - self.w / 2, self.cy + self.h / 2
        return (f"\\node[comp,fill={self.fill},minimum width={self.w}cm,minimum height={self.h}cm]"
                f" ({self.key}) at ({self.cx},{self.cy}) {{}};\n"
                f"\\node[anchor=north,align=center,font=\\sffamily\\fontsize{{7.4}}{{9}}\\selectfont] at ({self.cx},{y1 - 0.2:.2f})"
                f" {{\\lr{{\\sffamily \\textbf{{{tex(self.title)}}}}}\\\\[1pt]{body}}};\n"
                f"\\compicon{{{self.key}}}")


def lollipop(provider, consumer, p_side, c_side, label, offset=0.0, label_pos="above"):
    """Ball-and-socket assembly: ball on the provider's edge, socket on the consumer's edge."""
    (px, py), (cx, cy) = provider.edge(p_side, offset), consumer.edge(c_side, offset)
    dx, dy = cx - px, cy - py
    length = math.hypot(dx, dy)
    ux, uy = dx / length, dy / length
    bx, by = cx - ux * 0.62, cy - uy * 0.62          # ball centre, close to the socket
    ang = math.degrees(math.atan2(uy, ux))
    r_ball, r_sock = 0.17, 0.30
    sx, sy = bx + ux * r_sock, by + uy * r_sock       # apex of the socket arc
    lx, ly = (px + cx) / 2, (py + cy) / 2
    out = [
        f"\\draw[thick,cNavy] ({px:.2f},{py:.2f}) -- ({bx:.2f},{by:.2f});",
        f"\\draw[thick,cNavy,fill=white] ({bx:.2f},{by:.2f}) circle ({r_ball});",
        f"\\draw[thick,cNavy] ({bx + r_sock * math.cos(math.radians(ang - 90)):.2f},{by + r_sock * math.sin(math.radians(ang - 90)):.2f})"
        f" arc[start angle={ang - 90:.0f}, end angle={ang + 90:.0f}, radius={r_sock}];",
        f"\\draw[thick,cNavy] ({sx:.2f},{sy:.2f}) -- ({cx:.2f},{cy:.2f});",
    ]
    anchor = {"above": "south", "below": "north", "left": "east", "right": "west"}[label_pos]
    shift = {"above": (0, 0.1), "below": (0, -0.1), "left": (-0.12, 0), "right": (0.12, 0)}[label_pos]
    out.append(f"\\node[anchor={anchor},align=center,font=\\sffamily\\fontsize{{6}}{{7}}\\selectfont,fill=white,inner sep=1pt]"
               f" at ({lx + shift[0]:.2f},{ly + shift[1]:.2f}) {{{label}}};")
    return "\n".join(out)


def dependency(src, dst, s_side, d_side, label="", s_off=0.0, d_off=0.0, extra=""):
    (sx, sy), (dx, dy) = src.edge(s_side, s_off), dst.edge(d_side, d_off)
    node = ""
    if label:
        node = (f" node[midway,fill=white,inner sep=1pt,font=\\sffamily\\fontsize{{6}}{{7}}\\selectfont,{extra}]"
                f" {{\\lr{{\\sffamily {label}}}}}")
    return f"\\draw[depl] ({sx:.2f},{sy:.2f}) --{node} ({dx:.2f},{dy:.2f});"


def component():
    i_r, c_r = counts(repository)
    ui = Comp("ui", -9.0, -4.2, 5.4, 2.5, "Console UI",
              ["todo.cli", f"{len(cli)} types: ConsoleApp, Menu,", "command classes, ConsoleIO"], "cGood!10")
    biz = Comp("biz", 0.0, -4.2, 5.8, 2.5, "Services",
               ["todo.service, todo.service.impl", f"{len(services_impl)} helper/implementation classes", f"behind {len(service_interfaces)} interfaces"])
    repo = Comp("repo", 9.0, -4.2, 5.4, 2.5, "Repositories",
                ["todo.repository, .memory", f"{i_r} repository interfaces,", f"{c_r} in-memory classes"], "cISP!10")
    dm = Comp("dm", 0.0, -9.0, 23.6, 1.5, "Domain Model",
              [f"todo.model \\textbullet\\ {len(model)} types: User, PasswordHash, TaskList, Task, Priority, TaskStatus"], "cLSP!10")
    cr = Comp("cr", 0.0, 0.0, 23.6, 1.5, "Composition Root",
              [f"todo: Main \\textbullet\\ {len(root)} type, wires the layers and starts the console"], "cDIP!8")
    comps = [cr, ui, biz, repo, dm]
    lines = ["% generated by docs/tools/gen_architecture_diagrams.py -- do not edit by hand",
             "\\begin{tikzpicture}[>=Stealth]"]
    lines.append("\\draw[cNavy,thick,dash pattern=on 4pt off 3pt,rounded corners=4pt] (-12.6,-1.7) rectangle (12.6,-10.3);")
    lines.append("\\node[anchor=north east,font=\\sffamily\\fontsize{6.4}{7}\\selectfont,text=cNavy] at (12.5,-1.75) {\\lr{\\sffamily \\textit{subsystem todo}}};")
    lines += [c.tikz() for c in comps]
    lines.append(lollipop(biz, ui, "w", "e", f"\\lr{{\\sffamily Service API}}\\\\\\lr{{\\sffamily ({len(service_interfaces)} interfaces)}}", label_pos="above"))
    lines.append(lollipop(repo, biz, "w", "e", f"\\lr{{\\sffamily Repository API}}\\\\\\lr{{\\sffamily ({i_r - 0} interfaces)}}".replace(f"({i_r - 0} interfaces)", f"({sum(t.kind == 'interface' for t in repository)} interfaces)"), label_pos="above"))
    for c in (ui, biz, repo):
        lines.append(dependency(c, dm, "s", "n", s_off=0.0, d_off=c.cx - dm.cx))
    lines.append("\\draw[depl] (0,-0.75) -- node[midway,fill=white,inner sep=1pt,font=\\sffamily\\fontsize{6}{7}\\selectfont,right] {\\lr{\\sffamily creates and wires}} (0,-1.7);")
    lines.append("\\end{tikzpicture}")
    (OUT / "component.tex").write_text("\n".join(lines) + "\n", encoding="utf-8")
    return len(comps)


# ----------------------------------------------------------------------------- deployment diagram
def cube(name, x0, y0, x1, y1, title, stereotype, base, pct, depth=0.3):
    """A UML node: a box with a top and a right face. (x0,y0) is the lower-left corner."""
    fill = f"{base}!{pct}"
    return "\n".join([
        f"\\path[fill={base}!{max(pct - 4, 2)}] ({x0},{y1}) -- ({x0 + depth},{y1 + depth}) -- ({x1 + depth},{y1 + depth}) -- ({x1},{y1}) -- cycle;",
        f"\\path[fill={base}!{min(pct + 14, 100)}] ({x1},{y1}) -- ({x1 + depth},{y1 + depth}) -- ({x1 + depth},{y0 + depth}) -- ({x1},{y0}) -- cycle;",
        f"\\draw[thick,cNavy] ({x0},{y1}) -- ({x0 + depth},{y1 + depth}) -- ({x1 + depth},{y1 + depth}) -- ({x1 + depth},{y0 + depth}) -- ({x1},{y0});",
        f"\\draw[thick,cNavy] ({x1},{y1}) -- ({x1 + depth},{y1 + depth});",
        f"\\node[draw=cNavy,thick,fill={fill},inner sep=0,minimum width={x1 - x0}cm,minimum height={y1 - y0}cm,anchor=south west] ({name}) at ({x0},{y0}) {{}};",
        f"\\node[anchor=north west,align=left,font=\\sffamily\\fontsize{{7}}{{8.4}}\\selectfont] at ({x0 + 0.15},{y1 - 0.1}) "
        f"{{\\lr{{\\sffamily {{\\scriptsize$\\ll${stereotype}$\\gg$}}}}\\\\\\lr{{\\sffamily \\textbf{{{title}}}}}}};",
    ])


def deployment():
    jar = f"{ARTIFACT}-{VERSION}.jar"
    parts = [
        ("Console UI", "todo.cli", "cGood!10"), ("Services", "todo.service, .impl", "cSRP!9"),
        ("Repositories", "todo.repository.memory", "cISP!10"), ("Domain Model", "todo.model", "cLSP!10"),
    ]
    lines = ["% generated by docs/tools/gen_architecture_diagrams.py -- do not edit by hand",
             "\\begin{tikzpicture}[>=Stealth]"]
    lines.append(cube("pc", 0, -11.2, 18.6, 0, "User's computer", "device", "cNavy", 3, 0.35))
    lines.append(cube("term", 0.5, -4.4, 4.8, -1.7, "Terminal", "execution environment", "cGood", 8))
    lines.append("\\node[anchor=north west,align=left,font=\\sffamily\\fontsize{6.2}{7.4}\\selectfont] at (0.65,-3.0) {\\lr{\\sffamily console, UTF-8}\\\\\\lr{\\sffamily reads stdin, prints stdout}};")
    lines.append(cube("mvn", 0.5, -10.2, 4.8, -6.0, "Build tools", "execution environment", "cISP", 8))
    lines.append(f"\\node[anchor=north west,align=left,font=\\sffamily\\fontsize{{6.2}}{{7.4}}\\selectfont] at (0.65,-7.2) "
                 f"{{\\lr{{\\sffamily Maven 3.x, JDK {JAVA_RELEASE}+}}\\\\\\lr{{\\sffamily mvn test: {test_count()} JUnit 5 tests}}\\\\\\lr{{\\sffamily mvn package: builds the jar}}}};")
    lines.append(cube("jvm", 8.4, -10.2, 18.0, -1.7, f"Java Runtime (JRE {JAVA_RELEASE}+)", "execution environment", "cSRP", 7))
    lines.append(f"\\node[draw=cNavy,thick,fill=white,inner sep=0,minimum width=8.4cm,minimum height=5.0cm,anchor=south west] (jar) at (9.0,-9.6) {{}};")
    lines.append(f"\\node[anchor=north west,align=left,font=\\sffamily\\fontsize{{7}}{{8.4}}\\selectfont] at (9.15,-4.7) "
                 f"{{\\lr{{\\sffamily {{\\scriptsize$\\ll$artifact$\\gg$}}}}\\\\\\lr{{\\sffamily \\textbf{{{tex(jar)}}}}}\\\\"
                 f"\\lr{{\\sffamily {{\\fontsize{{6.2}}{{7.4}}\\selectfont Main-Class: {MAIN_CLASS}}}}}}};")
    y = -6.1
    for index, (title, pkg, fill) in enumerate(parts):
        lines.append(f"\\node[comp,fill={fill},minimum width=3.6cm,minimum height=0.8cm,anchor=north west,align=center,"
                     f"font=\\sffamily\\fontsize{{6.2}}{{7.2}}\\selectfont] (c{index}) at (9.3,{y}) "
                     f"{{\\lr{{\\sffamily \\textbf{{{title}}}}}\\\\\\lr{{\\sffamily {pkg}}}}};")
        y -= 0.86
    lines.append("\\node[draw=cNavy,thick,dash pattern=on 3pt off 2pt,fill=white,minimum width=3.6cm,minimum height=2.4cm,anchor=north west,align=center,"
                 "font=\\sffamily\\fontsize{6.2}{7.2}\\selectfont] (heap) at (13.6,-6.1) {\\lr{\\sffamily \\textbf{In-memory state}}\\\\\\lr{\\sffamily maps inside the}\\\\\\lr{\\sffamily InMemory repositories,}\\\\\\lr{\\sffamily lost when the JVM exits}};")
    lines.append("\\draw[thick,cNavy] (term.east) -- node[above,font=\\sffamily\\fontsize{6.2}{7}\\selectfont,align=center]"
                 "{\\lr{\\sffamily stdin / stdout}\\\\\\lr{\\sffamily java -jar}} (jvm.west |- term.east);")
    lines.append(f"\\draw[depl] (mvn.east) -- node[above,font=\\sffamily\\fontsize{{6.2}}{{7}}\\selectfont,align=center]"
                 f"{{\\lr{{\\sffamily $\\ll$create$\\gg$}}\\\\\\lr{{\\sffamily target/}}\\\\\\lr{{\\sffamily {tex(jar)}}}}} (jvm.west |- mvn.east);")
    lines.append("\\end{tikzpicture}")
    (OUT / "deployment.tex").write_text("\n".join(lines) + "\n", encoding="utf-8")
    return jar


if __name__ == "__main__":
    OUT.mkdir(exist_ok=True)
    n = component()
    jar = deployment()
    print(f"component.tex: {n} components; deployment.tex: {jar}, Java {JAVA_RELEASE}, {test_count()} tests")
