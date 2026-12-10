# Repository Guidelines

## Project Structure & Module Organization

This Java 17 desktop application manages boarding houses using Swing, FlatLaf, MigLayout, and SQLite. Source code lives in `src/main/java/com/bhm/`:

- `model/`: domain entities and DTOs.
- `dao/`: JDBC persistence; `service/`: business rules and workflows.
- `ui/`: frames, panels, dialogs, components, and UI helpers.
- `config/`: database initialization and themes; `util/`: validation and formatting.

SQL resources are in `src/main/resources/db/`. JUnit tests and the sample workbook generator are in `src/test/java/com/bhm/`. Excel import templates live in `mau_excel_import/`; Vietnamese user documentation is in `HUONG_DAN_SU_DUNG.md`. Maven output belongs in `target/`.

## Build, Test, and Development Commands

Use JDK 17 or newer and an installed Maven; no Maven wrapper is included. Run commands from the repository root.

- `mvn compile`: compile application sources and copy resources.
- `mvn exec:java`: launch `com.bhm.Main` after compilation; requires a graphical desktop.
- `mvn clean package -DskipTests`: create the application JAR without executing tests. Dependencies are not bundled.
- `mvn test-compile org.apache.maven.plugins:maven-surefire-plugin:3.2.5:test`: compile and run JUnit 5 tests with an explicit compatible runner; the POM does not pin Surefire.
- Add `-Dtest=FormatTest` to the test command to run one class.

## Coding Style & Naming Conventions

Follow existing Java style: four-space indentation, same-line opening braces, `PascalCase` classes, `camelCase` methods and fields, and `UPPER_SNAKE_CASE` constants. Use role suffixes such as `RoomDao`, `RoomService`, and `RoomDialog`. Keep business validation in services and SQL in DAOs. Update Swing components on the event dispatch thread. Preserve UTF-8 Vietnamese text and reuse shared formatting utilities. No formatter or lint plugin is configured.

## Testing Guidelines

Use JUnit Jupiter, name classes `*Test`, and give test methods descriptive names. Cover changed validation, persistence, calculations, or UI behavior; no coverage threshold is configured. UI tests require a display. **Run database tests only in a disposable copy:** several suites clear and reseed `data/boarding_house.db`. Do not run them against working tenant data or concurrently against one database.

## Commit & Pull Request Guidelines

This checkout has no Git metadata, so historical commit conventions cannot be verified. Use concise imperative subjects, such as `Fix invoice total calculation`. PRs should describe behavior changes, link relevant issues, and record verification commands and results. Include screenshots for UI changes and migration notes for schema changes. Exclude `target/`, local databases, and personal tenant data.
