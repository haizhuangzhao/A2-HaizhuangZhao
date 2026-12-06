# -*- coding: utf-8 -*-
"""Render Java code snippets as IDE-style screenshots for the PPT."""
import re
from PIL import Image, ImageDraw, ImageFont

FONT_PATH = "C:/Windows/Fonts/consola.ttf"
FONT_BOLD = "C:/Windows/Fonts/consolab.ttf"

# ---- Theme (VS Code Dark+ / Darcula inspired) ----
BG        = (30, 30, 30)        # editor background
GUTTER_BG = (37, 37, 38)        # line-number gutter
TITLE_BG  = (45, 45, 45)        # tab bar
BORDER    = (60, 60, 60)
LN_COLOR  = (110, 110, 110)     # line number
TEXT      = (220, 220, 220)     # default text
KEYWORD   = (86, 156, 214)      # blue   (public, class, void, final, ...)
TYPE      = (78, 201, 176)      # teal  (String, int, boolean, ...)
STRING    = (206, 145, 120)     # orange-red
COMMENT   = (106, 153, 85)      # green (// and /* */)
ANNOT     = (220, 220, 170)     # pale yellow (@Override)
NUMBER    = (181, 206, 168)     # light green
OPERATOR  = (212, 212, 212)
TRAFFIC_R = (255, 95, 86)
TRAFFIC_Y = (255, 189, 46)
TRAFFIC_G = (39, 201, 63)

KEYWORDS = {
    "abstract", "assert", "boolean", "break", "byte", "case", "catch",
    "char", "class", "const", "continue", "default", "do", "double",
    "else", "enum", "extends", "final", "finally", "float", "for",
    "if", "implements", "import", "instanceof", "int", "interface",
    "long", "native", "new", "null", "package", "private", "protected",
    "public", "return", "short", "static", "super", "switch",
    "synchronized", "this", "throw", "throws", "transient", "try",
    "void", "volatile", "while", "true", "false",
}
TYPES = {"String", "Integer", "Boolean", "List", "Map", "Queue", "Set",
         "Collection", "ArrayDeque", "ArrayList", "HashMap", "HashSet",
         "Comparator", "Iterator", "Object", "Runnable", "ExecutorService",
         "Executors", "TimeUnit", "AtomicInteger", "Person", "Staff",
         "Visitor", "Attraction", "Ride", "Show", "Toilet", "Park",
         "ParkIO", "Inspectable", "Comparable", "IllegalArgumentException",
         "IOException", "NumberFormatException", "InterruptedException"}

def tokenize(line):
    """Return list of (text, color) for a single code line."""
    tokens = []
    i = 0
    n = len(line)
    # comment-only line
    stripped = line.lstrip()
    if stripped.startswith("//"):
        return [(line, COMMENT)]
    while i < n:
        ch = line[i]
        # string literal
        if ch == '"':
            j = i + 1
            while j < n and line[j] != '"':
                if line[j] == '\\':
                    j += 1
                j += 1
            j = min(j + 1, n)
            tokens.append((line[i:j], STRING))
            i = j
            continue
        # annotation
        if ch == '@':
            m = re.match(r'@\w+', line[i:])
            if m:
                tokens.append((m.group(0), ANNOT))
                i += len(m.group(0))
                continue
        # inline comment
        if ch == '/' and i + 1 < n and line[i+1] == '/':
            tokens.append((line[i:], COMMENT))
            break
        # identifier / keyword
        if ch.isalpha() or ch == '_':
            m = re.match(r'[A-Za-z_][A-Za-z0-9_]*', line[i:])
            word = m.group(0)
            if word in KEYWORDS:
                tokens.append((word, KEYWORD))
            elif word in TYPES:
                tokens.append((word, TYPE))
            else:
                tokens.append((word, TEXT))
            i += len(word)
            continue
        # number
        if ch.isdigit():
            m = re.match(r'\d+', line[i:])
            tokens.append((m.group(0), NUMBER))
            i += len(m.group(0))
            continue
        # operator / punctuation (single char)
        tokens.append((ch, OPERATOR))
        i += 1
    return tokens

def render_code_image(code, filename, font_size=18, title=None):
    lines = code.split("\n")
    # drop a single trailing empty line
    while lines and lines[-1].strip() == "":
        lines.pop()

    font = ImageFont.truetype(FONT_PATH, font_size)
    # measure
    tmp = ImageDraw.Draw(Image.new("RGB", (10, 10)))
    line_height = font_size + 8
    max_text_w = 0
    for ln in lines:
        # approximate width via textlength
        w = tmp.textlength(ln, font=font)
        max_text_w = max(max_text_w, w)

    pad_x = 20
    gutter_w = 46
    title_h = 40 if title else 0
    code_w = int(max_text_w) + pad_x * 2
    img_w = gutter_w + code_w
    img_h = title_h + line_height * len(lines) + 24

    img = Image.new("RGB", (img_w, img_h), BG)
    d = ImageDraw.Draw(img)

    # title bar
    if title:
        d.rectangle([0, 0, img_w, title_h], fill=TITLE_BG)
        # traffic lights
        cy = title_h // 2
        d.ellipse([16, cy-6, 28, cy+6], fill=TRAFFIC_R)
        d.ellipse([36, cy-6, 48, cy+6], fill=TRAFFIC_Y)
        d.ellipse([56, cy-6, 68, cy+6], fill=TRAFFIC_G)
        # filename (centered-ish)
        tf = ImageFont.truetype(FONT_PATH, font_size - 2)
        tw = d.textlength(title, font=tf)
        d.text(((img_w - tw) // 2, cy - (font_size-2)//2 - 2), title, font=tf, fill=(180, 180, 180))
        d.line([0, title_h-1, img_w, title_h-1], fill=BORDER)

    # gutter
    d.rectangle([0, title_h, gutter_w, img_h], fill=GUTTER_BG)
    d.line([gutter_w, title_h, gutter_w, img_h], fill=BORDER)

    y = title_h + 12
    for idx, ln in enumerate(lines, start=1):
        # line number
        d.text((10, y), str(idx), font=font, fill=LN_COLOR)
        # tokens
        x = gutter_w + pad_x
        for text, color in tokenize(ln):
            d.text((x, y), text, font=font, fill=color)
            x += d.textlength(text, font=font)
        y += line_height

    img.save(filename)
    return (img_w, img_h)

# ---- The 8 code snippets (one per slide) ----
SNIPPETS = [
    # 1. Encapsulation -> Person.java constructor
    ("person_encapsulation.png", "Person.java", """public abstract class Person {
    private final String id;
    private final String name;
    private final int age;

    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("[0-9]+"))
            throw new IllegalArgumentException(
                "ID must contain digits only: " + id);
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException(
                "Name must not be blank.");
        if (age < 0)
            throw new IllegalArgumentException(
                "Age must not be negative: " + age);
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
}"""),

    # 2. Inheritance -> Staff / Visitor extends Person
    ("person_inheritance.png", "Staff.java & Visitor.java", """// Staff and Visitor both extend Person
public class Staff extends Person {
    private final String jobTitle;
    private final boolean fullTime;

    public Staff(String id, String name, int age,
                 String jobTitle, boolean fullTime) {
        super(id, name, age);          // reuse the base
        this.jobTitle = jobTitle;
        this.fullTime = fullTime;
    }
}

public class Visitor extends Person
        implements Comparable<Visitor> {
    private final String loyaltyTier;
    private final String ticketType;

    public Visitor(String id, String name, int age,
                   String loyaltyTier, String ticketType) {
        super(id, name, age);          // reuse the base
        this.loyaltyTier = loyaltyTier;
        this.ticketType = ticketType;
    }
}"""),

    # 3. Polymorphism -> Ride vs Show canRunCycle
    ("ride_show_polymorphism.png", "Ride.java & Show.java", """// Ride: runs only when someone is waiting
public class Ride extends Attraction {
    @Override
    protected boolean canRunCycle() {
        if (waitingCount() == 0) {
            System.out.println(getName()
                + " refuses to run: no one is waiting.");
            return false;
        }
        return true;
    }
}

// Show: runs even to an empty house
public class Show extends Attraction {
    @Override
    protected boolean canRunCycle() {
        return true;
    }
}"""),

    # 4. Abstraction -> abstract class + Inspectable interface
    ("abstract_inspectable.png", "Inspectable.java", """// Abstract base: no "generic" attraction
public abstract class Attraction implements Inspectable {
    protected abstract boolean canRunCycle();
}

// Interface: a contract for unrelated types
public interface Inspectable {
    void close();
    void open();
    void setInspectionResult(boolean passed);
    boolean isClosed();
    Boolean getInspectionResult();
}

// A toilet is inspectable, but NOT an attraction
public class Toilet implements Inspectable {
    private final String id;
    private final String name;
}"""),

    # 5. Collections 1/2 -> ArrayDeque + ArrayList
    ("collections_deque_list.png", "Attraction.java", """import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public abstract class Attraction implements Inspectable {
    // FIFO waiting line - no fixed limit
    private final Queue<Visitor> waitingLine;

    // history - allows duplicates, keeps order
    private final List<Visitor> history;

    protected Attraction(String id, String name, int capacity) {
        this.waitingLine = new ArrayDeque<>();
        this.history = new ArrayList<>();
    }

    public void joinLine(Visitor v) {
        waitingLine.add(v);            // enqueue
    }

    public Visitor serveNext() {
        return waitingLine.poll();     // dequeue (FIFO)
    }
}"""),

    # 6. Collections 2/2 -> HashMap + HashSet
    ("collections_map_set.png", "Park.java", """import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Park {
    // constant-time lookup by ID
    private final Map<String, Attraction> attractions;

    public Park() {
        this.attractions = new HashMap<>();
    }

    public Attraction findById(String id) {
        return attractions.get(id);    // O(1), no scanning
    }

    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction a : attractions.values())
            distinct.addAll(a.getHistory());
        return distinct.size();        // de-duplicated by ID
    }
}"""),

    # 7. Summary -> class architecture diagram
    ("class_architecture.png", "Class Architecture", """Person (abstract)                Attraction (abstract)
  |__ Staff                        |__ Ride
  |__ Visitor                      |__ Show

Inspectable (interface)
  implemented by ->  Ride, Show, Toilet

Visitor  implements Comparable<Visitor>
Attraction implements Inspectable
Toilet    implements Inspectable

Park  --- manages --->  Map<String, Attraction>
ParkIO --- saves/loads --->  Park

AssignmentTwo.main()  ->  runs the whole simulation"""),
]

import os
os.makedirs("assets", exist_ok=True)

if __name__ == "__main__":
    for filename, title, code in SNIPPETS:
        w, h = render_code_image(code, f"assets/{filename}",
                                 font_size=17, title=title)
        print(f"OK {filename}: {w}x{h}")
    print("All code screenshots rendered.")
