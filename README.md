# Creature Nexus

Creature Nexus is a browser-based strategy and deck-building game built with Java, Spring Boot, Thymeleaf, JPA/Hibernate, and MySQL.

The player creates creatures, organizes them into a valid deck, and starts a match against a randomly selected computer deck. Each match consists of 3, 5, or 7 rounds. In every round, the player chooses one creature from their hand and the computer chooses a creature from its deck. Attack, defense, and elemental advantages determine the result. The side that wins the most rounds wins the match.

The application also stores completed match results and provides a match history.

## Table of contents

- [What the application does](#what-the-application-does)
- [Technology stack](#technology-stack)
- [Application structure](#application-structure)
- [Data model](#data-model)
- [Deck and match rules](#deck-and-match-rules)
- [Pages and routes](#pages-and-routes)
- [Requirements](#requirements)
- [Database setup](#database-setup)
- [Environment configuration](#environment-configuration)
- [Run the application](#run-the-application)
- [Run the tests](#run-the-tests)
- [Initial data](#initial-data)
- [Resetting and updating data](#resetting-and-updating-data)
- [Uploaded images](#uploaded-images)
- [Main gameplay flow](#main-gameplay-flow)
- [Important implementation notes](#important-implementation-notes)
- [Project directories](#project-directories)

## What the application does

Creature Nexus provides five main areas:

1. **Creature catalog**
   - View all creatures.
   - Filter creatures by Fire, Water, or Grass.
   - Create, edit, or delete creatures.
   - Assign an element and attack and defense values.
   - Upload a JPG or PNG image or use a default elemental image.

2. **Deck builder**
   - Create personal decks.
   - Edit personal decks.
   - Duplicate decks.
   - Delete personal decks.
   - View the computer's protected predefined decks.

3. **Match setup**
   - Enter a player alias.
   - Choose a personal deck.
   - Choose a short (3 rounds), normal (5 rounds), or long (7 rounds) match.

4. **Combat**
   - Begin with three cards in hand.
   - Play one card from the hand each round.
   - Replace the played card with one of the remaining cards after the round.
   - View the player's and computer's card choices.
   - View the elemental and strength calculation for the previous round.
   - Abandon a match without saving it.

5. **Match history**
   - View completed matches from newest to oldest.
   - Filter the history by 3, 5, or 7 rounds.
   - Review aliases, deck names, score, draws, date, and final result.

## Technology stack

### Backend

- Java 21
- Spring Boot 4.1.2
- Spring MVC
- Spring Data JPA
- Hibernate
- Jakarta Persistence
- Spring Validation
- MySQL Connector/J
- Apache Maven

### Frontend

- Server-rendered Thymeleaf templates
- HTML5
- CSS
- A small JavaScript resource
- Uploaded or static creature images

### Database

- MySQL in normal application mode
- H2 in MySQL compatibility mode for tests

## Application structure

The project follows a conventional Spring MVC and service-layer architecture:

```text
Browser
  -> NexusController
  -> NexusService
  -> Spring Data repositories
  -> JPA/Hibernate entities
  -> MySQL
```

The Thymeleaf templates render the views on the server. Match state is kept separately from MySQL while a match is active.

### Main packages

```text
src/main/java/com/dwes/proyectonexus/
├── Config/
│   ├── InitialDataConfig.java
│   └── UploadConfig.java
├── Controller/
│   └── NexusController.java
├── Model/
│   ├── Creature.java
│   ├── Deck.java
│   ├── Element.java
│   └── MatchResult.java
├── Repository/
│   ├── CreatureRepository.java
│   ├── DeckRepository.java
│   ├── ElementRepository.java
│   └── MatchResultRepository.java
└── Service/
    └── NexusService.java
```

## Data model

### Element

The `elements` table stores the available creature elements.

Element names used internally by the game are:

- `Fuego`
- `Agua`
- `Planta`

The frontend translates these names into Fire, Water, and Grass.

An element has:

- A numeric ID.
- A unique name.

### Creature

The `creatures` table stores each creature.

A creature has:

- An ID.
- An optional reference code used by initial data.
- A unique name.
- An element.
- An attack value from 1 to 10.
- A defense value from 1 to 10.
- An image path.
- The decks in which it appears.

Creature cost is not stored as a separate database field. It is calculated as:

```text
cost = attack + defense
```

### Deck

The `decks` table stores personal and predefined decks.

A deck has:

- An ID.
- An optional reference code.
- A name.
- A predefined/computer flag.
- An optional creation date.
- A many-to-many relationship with creatures.

The relationship is stored in a join table named `deck_creatures`, with `deck_id` and `creature_id`.

Personal decks created by the user have `predefined = false`. Computer decks loaded by the application have `predefined = true`.

### MatchResult

The `match_results` table stores each completed match.

A match result includes:

- Completion date and time.
- Player alias.
- Player deck name.
- Rival deck name.
- Match length.
- Player wins.
- Rival wins.
- Draws.
- Final result.

Abandoned matches are not persisted.

## Deck and match rules

All deck rules are centralized as constants in `NexusService`.

| Rule | Value |
|---|---:|
| Cards in a deck | 8 |
| Maximum deck cost | 100 |
| Minimum cards of each element | 2 |
| Minimum attack | 1 |
| Maximum attack | 10 |
| Minimum defense | 1 |
| Maximum defense | 10 |
| Cards in hand at match start | 3 |
| Short match | 3 rounds |
| Normal match | 5 rounds |
| Long match | 7 rounds |
| Defense divisor | 2 |
| Elemental advantage bonus | +2 |
| Elemental disadvantage penalty | -1 |
| Maximum creature name length | 60 characters |
| Maximum deck name length | 60 characters |
| Maximum player alias length | 60 characters |
| Maximum uploaded image size | 1 MB |

### Valid personal deck

A personal deck is valid only when it has:

- Exactly 8 distinct creatures.
- A total cost of 100 points or less.
- At least 2 Fire creatures.
- At least 2 Water creatures.
- At least 2 Grass creatures.

Creatures cannot be repeated in the same deck.

### Round calculation

For each round:

```text
player power = player attack + (player defense / 2) + player elemental bonus
rival power  = rival attack + (rival defense / 2) + rival elemental bonus
```

Integer division is used for half of defense. For example, defense 5 contributes 2, and defense 9 contributes 4.

Elemental relationships are:

- Fire beats Grass: +2
- Grass beats Water: +2
- Water beats Fire: +2
- Fire loses to Water: -1
- Grass loses to Fire: -1
- Water loses to Grass: -1
- The same element has no elemental bonus or penalty.

The creature with the higher resulting power wins the round. Equal power is a draw.

### Match result

The final result is determined by total round wins:

- More player wins than rival wins: Victory
- More rival wins than player wins: Defeat
- The same number of wins: Draw

## Pages and routes

| Route | Method | Purpose |
|---|---|---|
| `/` or `/inicio` | GET | Home page |
| `/reglas` | GET | Combat and deck rules |
| `/cartas` | GET | Creature catalog and element filter |
| `/cartas/nueva` | GET | New creature form |
| `/cartas` | POST | Create a creature |
| `/cartas/{id}/editar` | GET | Edit creature form |
| `/cartas/{id}` | POST | Update a creature |
| `/cartas/{id}/eliminar` | POST | Delete a creature |
| `/mazos` | GET | Personal and computer decks |
| `/mazos/nuevo` | GET | New deck form |
| `/mazos` | POST | Create a deck |
| `/mazos/{id}/editar` | GET | Edit deck form |
| `/mazos/{id}` | POST | Update a deck |
| `/mazos/{id}/eliminar` | POST | Delete a personal deck |
| `/mazos/{id}/duplicar` | GET | Duplicate a deck |
| `/nueva-partida` | GET | Match setup page |
| `/nueva-partida` | POST | Start a match |
| `/combate/{id}` | GET | Active combat page |
| `/combate/{id}/jugar` | POST | Play a combat round |
| `/combate/{id}/abandonar` | POST | Abandon a match |
| `/resultado/{id}` | GET | Final match result |
| `/historial` | GET | Match history and round filter |

## Requirements

- JDK 21 or newer
- Maven 3.9 or newer, or the included Maven wrapper
- MySQL 8 or a compatible MySQL server
- A MySQL database and application user
- `DB_PASSWORD` available in the environment

The Maven wrapper files are included, so a separate Maven installation is not strictly necessary.

## Database setup

The default JDBC URL is:

```text
jdbc:mysql://localhost:3306/creatures_nexus
```

Create the database and application user before starting the application. Adjust names and passwords according to your local environment:

```sql
CREATE DATABASE creatures_nexus;
CREATE USER 'creatures_app'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON creatures_nexus.* TO 'creatures_app'@'localhost';
FLUSH PRIVILEGES;
```

Hibernate is configured with:

```properties
spring.jpa.hibernate.ddl-auto=update
```

This allows Hibernate to create or update the database tables according to the JPA entities. It does not delete existing application data.

## Environment configuration

The main database password is read from the `DB_PASSWORD` environment variable.

PowerShell:

```powershell
$env:DB_PASSWORD="your_password"
```

Command Prompt:

```cmd
set DB_PASSWORD=your_password
```

Linux or macOS:

```bash
export DB_PASSWORD="your_password"
```

The remaining database settings are in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/creatures_nexus
spring.datasource.username=creatures_app
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.servlet.multipart.max-file-size=1MB
spring.servlet.multipart.max-request-size=1MB
```

## Run the application

### Windows PowerShell

```powershell
$env:DB_PASSWORD="your_password"
.\mvnw.cmd spring-boot:run
```

### Windows Command Prompt

```cmd
set DB_PASSWORD=your_password
mvnw.cmd spring-boot:run
```

### Linux or macOS

```bash
export DB_PASSWORD="your_password"
./mvnw spring-boot:run
```

When startup succeeds, open:

```text
http://localhost:8080/
```

The application can also be run from IntelliJ IDEA using `ProyectoNexusApplication.main(...)`.

## Run the tests

Tests use the `test` profile and an in-memory H2 database in MySQL compatibility mode.

```powershell
.\mvnw.cmd test
```

Or:

```bash
./mvnw test
```

The test configuration is in `src/test/resources/application-test.properties`.

The current test suite contains a Spring context-loading test. It verifies that the application can start using the test profile and its in-memory database.

## Initial data

The application loads initial elements, creatures, and predefined decks when Spring creates `InitialDataConfig`.

The loader uses JPA repositories and creates data only when a matching element or creature reference code does not already exist.

The project includes CSV files under `docs/datos-iniciales/`:

- `tipos_carta.csv` — element names
- `cartas_iniciales.csv` — creature codes and attributes
- `mazos_predefinidos.csv` — predefined deck names
- `composicion_mazos.csv` — the creature codes assigned to each predefined deck

These files describe the intended initial dataset.

**Current implementation detail:** `InitialDataConfig` currently contains Java arrays with the initial elements, creatures, and deck compositions. It does not parse the CSV files automatically. Changing a CSV file does not change the database until the Java loader or an additional CSV import implementation is updated.

## Resetting and updating data

### Reset all application data

If initial records already exist, `@PostConstruct` will not replace creatures merely by changing them in the array or by restarting. Existing creatures are found by reference code and are preserved.

To fully rebuild the initial database:

```sql
USE creatures_nexus;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE deck_creatures;
TRUNCATE TABLE match_results;
TRUNCATE TABLE decks;
TRUNCATE TABLE creatures;
TRUNCATE TABLE elements;
SET FOREIGN_KEY_CHECKS = 1;
```

Afterward, restart the application. `InitialDataConfig` recreates the initial elements, creatures, and predefined decks.

Use `TRUNCATE` only when all existing application data can be deleted. `TRUNCATE TABLE match_results` removes match history. `TRUNCATE TABLE decks` removes personal decks. `TRUNCATE TABLE creatures` removes user-created creatures.

### Update one creature or deck

- Use `/cartas/{id}/editar` for creatures that do not belong to a deck.
- Use `/mazos/{id}/editar` for personal decks.
- Predefined decks cannot be edited or deleted in the user interface.

Creatures used by at least one deck cannot be edited or deleted.

## Uploaded images

When a creature is created or edited with an uploaded image:

- The file must be JPG, JPEG, or PNG.
- The maximum file size is 1 MB.
- A random UUID is assigned as the file name.
- The file is saved in the `uploads/` directory.
- The database stores a URL such as `/uploads/<generated-name>.jpg`.

`UploadConfig` exposes:

- `/uploads/**` for files stored in `uploads/`
- `/js/**` for JavaScript resources from `src/main/resources/js/`

Default creature images are stored under `src/main/resources/static/img/criaturas/`.

## Main gameplay flow

1. Open `/cartas`.
2. Create or review creatures.
3. Open `/mazos`.
4. Create a personal deck with 8 distinct cards.
5. Make sure the deck contains at least 2 cards of each element and costs no more than 100 points.
6. Open `/nueva-partida`.
7. Enter an alias.
8. Select a personal deck.
9. Choose 3, 5, or 7 rounds.
10. For every round, choose a creature from the hand.
11. The computer randomly selects a creature from the selected rival deck.
12. The player and rival cards are resolved using attack, half defense, and elemental modifiers.
13. The played player card is discarded and a new card is added to the hand when cards remain.
14. After the final round, the match result is saved.
15. Open `/historial` to review completed matches.

## Important implementation notes

- **Active matches are stored in memory.** `NexusService` uses a `ConcurrentHashMap`; restarting or stopping the application removes active matches.
- **Only completed matches are saved to MySQL.** Abandoning a match does not create a `MatchResult`.
- **The match ID restarts from 1 for each application process**, because it uses an in-memory `AtomicLong`.
- **The rival deck is chosen randomly** from predefined decks.
- **The player deck is shuffled** when a match starts.
- **The rival deck is shuffled** when a match starts.
- **A selected card can be played once** in a match because played cards move to the discarded list.
- **Creatures used in decks are protected** from editing and deletion.
- **Predefined decks are protected** from editing and deletion.
- **The uploaded-image resource location is relative to the application working directory.** Normal execution uses the project root and the `uploads/` directory.
- **The JavaScript deck-selection script is currently commented out** in `src/main/resources/static/js/mazo.js`; server-side validation in `NexusService` remains authoritative.
- **Element names are stored in Spanish.** The templates display translated English labels such as Fire, Water, and Grass.
- **Some UI messages and explanatory strings remain in Spanish or mix Spanish and English.** The overall frontend and README are intended to be English, while internal database values and several service validations use Spanish identifiers and messages.
- **The CSV files are not currently imported at runtime.** Initial data is loaded from Java arrays in `InitialDataConfig`.

## Project directories

| Directory | Purpose |
|---|---|
| `src/main/java` | Java application source |
| `src/main/resources/templates` | Thymeleaf server-side pages |
| `src/main/resources/static` | CSS, fonts, images, and static JavaScript |
| `src/main/resources/js` | JavaScript resource also exposed by `UploadConfig` |
| `src/test/java` | Spring test sources |
| `src/test/resources` | H2 test database configuration |
| `docs/datos-iniciales` | CSV source data and development guides |
| `docs` | Assignment, rubric, development documentation, and reference material |
| `uploads` | User-uploaded creature images |
| `target` | Maven build output |
