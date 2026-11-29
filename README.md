# StudyFlow - Smart Study Planner

A desktop application built with **Java Swing** that helps students organise academic tasks, prioritise deadlines, track productivity and plan study sessions in one place. It works completely offline: no internet, no database and no external libraries.

<!-- Add screenshots here after you take them, e.g.
![Dashboard](screenshots/dashboard.png)
-->

## Features

| Module | What it does |
|---|---|
| **Dashboard** | Live overview: pending tasks, completion %, study time, overdue count, charts, today's tasks and upcoming deadlines |
| **My Tasks** | Add, edit, delete and complete tasks. Search by title, filter by subject / status / priority, sort by deadline |
| **Smart Priority** | Ranks pending tasks with a transparent rule-based urgency score (no AI) |
| **Study Timer** | Countdown timer for a chosen task; finished sessions are recorded automatically |
| **Progress** | Overall completion ring, subject-wise completion chart and weekly study-time chart |
| **Subjects** | Create your own subjects, then see per-subject analysis and automatic insights |
| **Deadline Alerts** | A pop-up on startup listing overdue, due-today and upcoming (next 3 days) tasks |
| **Auto-save** | All data is saved automatically and loaded on the next launch |

## Smart Priority score

```
Score = Deadline urgency (D) + Importance (P) + Duration (T)
```

| Factor | Value |
|---|---|
| Deadline | Overdue 60, today 50, tomorrow 40, in 2-3 days 30, in 4-7 days 20, later 10 |
| Importance | High 20, Medium 10, Low 5 |
| Duration | 3 hours or more 10, 1-3 hours 5, under 1 hour 2 |

Example: a High-priority 3-hour task due today scores 50 + 20 + 10 = **80**.

## Tech stack

- Java (JDK 17 or newer; developed with JDK 21)
- Java Swing and AWT for the GUI, including custom 2D painting for cards, rings and charts
- Java Collections, `java.time` date API and `java.nio.file` for storage
- No external libraries

## Getting started

**Requirements:** a JDK installed (check with `javac -version`).

```bash
# 1. Clone the repository
git clone https://github.com/<your-username>/StudyFlow.git
cd StudyFlow

# 2. Compile
javac *.java

# 3. Run
java Main
```

On the first launch the app adds a few example tasks so you can explore. You can delete them at any time.

## Where is my data stored?

Data is saved as plain text in your user folder:

```
<user home>/.studyflow/data.txt
```

Delete this file (while the app is closed) to reset StudyFlow to a fresh state.

## Project structure

```
StudyFlow/
├── Main.java            Starts the application
├── MainFrame.java       Main window, sidebar navigation, startup alerts
├── Theme.java           Colours and fonts (switch green/blue theme here)
│
├── Task.java            One task (encapsulated model class)
├── Priority.java        Enum: High / Medium / Low
├── TaskType.java        Enum: Assignment / Exam / Revision / Project / Other
├── Status.java          Enum: Pending / Completed
├── TaskManager.java     CRUD, search, filter, sort, subjects, study sessions, file saving/loading
│
├── DashboardPanel.java  Dashboard screen
├── TaskPanel.java       My Tasks screen
├── TaskDialog.java      Add / Edit task form
├── PriorityPanel.java   Smart Priority screen + scoring algorithm
├── TimerPanel.java      Study Timer screen
├── ProgressPanel.java   Progress screen
├── SubjectPanel.java    Subjects screen
├── ModulePanel.java     Base class for all screens (title + subtitle)
│
├── NavButton.java       Sidebar button
├── ActionButton.java    Rounded action button
├── CardPainter.java     Shadowed white cards
├── StatCard.java        Statistic card with icon
├── ChartCard.java       Line / bar chart card
└── HeaderCard.java      Card with a coloured title bar
```

## Java concepts demonstrated

- **OOP:** classes and objects, constructors, encapsulation, inheritance (`ModulePanel`, custom Swing components), method overriding, enums, nested classes
- **Collections:** `ArrayList`, sorting with `Comparator`
- **Algorithms:** rule-based priority scoring, filtering and searching with loops
- **Exception handling:** date validation, file I/O errors, damaged data lines
- **File handling:** reading and writing structured text with `java.nio.file`
- **Date/Time API:** `LocalDate`, `ChronoUnit`, deadline calculations
- **GUI and events:** Swing components, layout managers (`BorderLayout`, `GridBagLayout`, `CardLayout`), listeners and lambdas, `javax.swing.Timer`, custom painting with Java 2D

## Switching the colour theme

Open `Theme.java`. The five accent colours have the blue values in comments next to them. Swap them to change the whole app from green to blue.

## Possible improvements

- Pomodoro mode (25 / 5 minute cycles)
- Dark theme switch
- Export tasks to CSV
- Weekly calendar view
- SQLite storage

## Author

Built by **Harshitha N** as a Java Swing project.
