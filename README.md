# Poly Execute — Integrated Multi-Language Code Execution Platform

**Poly Execute** is a full-stack Java Spring Boot web application that lets users write, compile, execute, and inspect programs across **C, C++, Java, Python, and JavaScript** from a single modern dark-themed IDE interface.

---

## 1. Key Features

- **Dark-Themed Code Editor**
  - Multi-language syntax highlighting (C, C++, Java, Python, JavaScript)
  - Synchronized line numbers & live cursor (`Ln`, `Col`) tracking
  - Automatic starter template updates when switching languages
  - Built-in curated **Sample Programs** selector with matching `stdin` inputs
  - `Tab` indentation, `Ctrl + Enter` quick run, **Template**, **Copy**, and **Clear** controls
- **Multi-Language Execution Engine**
  - Compiles & executes **C (GCC)**, **C++ (G++ 17)**, **Java (OpenJDK)**, **Python 3**, and **JavaScript (Node.js)**
  - Supports **Standard Input (`stdin`)**
  - Captures `stdout`, compilation errors, runtime errors, compilation time, and execution time
- **Security & Isolation**
  - **Docker Sandbox Mode (`DOCKER_CONTAINER`)**: Ephemeral containers with `--network=none`, `--memory`, `--cpus`, `--pids-limit`, `--read-only`, `--cap-drop=ALL`, `--security-opt=no-new-privileges:true`, and forced container cleanup on timeout.
  - **Restricted Local Sandbox Mode (`SANDBOXED_LOCAL`)**: Direct `ProcessBuilder` invocation (no shell wrapper), static security screening for dangerous host-escape APIs, stripped minimal environment variables, isolated per-job temporary directory, execution & compilation timeouts, bounded output streams, and guaranteed recursive workspace cleanup.
  - **Auto Mode (`AUTO`, default)**: Automatically uses Docker if the Docker daemon is running, or falls back to `SANDBOXED_LOCAL`.
- **Persistent Execution History**
  - Saves every execution (language, code, stdin, stdout, errors, status, timing, timestamp) in **H2** (default) or **MySQL**.
  - Filter history by language, click any entry to reload code + input + output, delete entries, or clear history.

---

## 2. Project Architecture & Package Structure

```text
poly-execute/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── samples/
│   ├── c/calculator.c
│   ├── cpp/vector_sort.cpp
│   ├── java/Main.java
│   ├── python/word_frequency.py
│   └── javascript/json_stats.js
└── src/main/
    ├── java/com/polyexecute/
    │   ├── PolyExecuteApplication.java
    │   ├── configuration/
    │   │   ├── PolyExecuteProperties.java
    │   │   ├── SandboxConfig.java
    │   │   └── WebConfig.java
    │   ├── controller/
    │   │   ├── CodeExecutionController.java
    │   │   ├── ExecutionHistoryController.java
    │   │   ├── LanguageController.java
    │   │   └── ViewController.java
    │   ├── exception/
    │   │   ├── ErrorResponse.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   ├── HistoryNotFoundException.java
    │   │   ├── PolyExecuteException.java
    │   │   ├── SandboxSecurityException.java
    │   │   ├── SandboxUnavailableException.java
    │   │   ├── UnsupportedLanguageException.java
    │   │   └── ValidationException.java
    │   ├── model/
    │   │   ├── CompilationResult.java
    │   │   ├── ExecutionHistory.java
    │   │   ├── ExecutionHistorySummary.java
    │   │   ├── ExecutionRequest.java
    │   │   ├── ExecutionResponse.java
    │   │   ├── ExecutionStatus.java
    │   │   ├── LanguageTemplateResponse.java
    │   │   ├── ProcessResult.java
    │   │   ├── ProgrammingLanguage.java
    │   │   ├── SandboxMode.java
    │   │   └── SystemCapabilitiesResponse.java
    │   ├── repository/
    │   │   └── ExecutionHistoryRepository.java
    │   └── service/
    │       ├── CodeExecutionEngineService.java      # Code Execution Engine
    │       ├── CodeSubmissionService.java           # Code Submission
    │       ├── CompilationManagerService.java       # Compilation Management
    │       ├── DockerSandboxStrategy.java           # Docker Container Sandbox
    │       ├── ErrorClassificationService.java      # Error Handling
    │       ├── ExecutionHistoryService.java         # Execution History
    │       ├── LanguageDetectionService.java        # Language Detection
    │       ├── OutputManagerService.java            # Output Management
    │       ├── ProcessRunner.java                   # ProcessBuilder Runner
    │       ├── RestrictedProcessSandboxStrategy.java
    │       ├── SandboxStrategy.java
    │       └── SecurityValidator.java               # Input & Policy Validation
    └── resources/
        ├── application.properties                   # Default H2 + Sandbox config
        ├── application-mysql.properties             # Optional MySQL profile
        ├── templates/index.html                     # Main Dashboard HTML
        └── static/
            ├── css/styles.css                       # Dark Blue/Purple Responsive Theme
            └── js/app.js                            # Editor, Syntax Highlighting & API Client
```

---

## 3. Prerequisites & Compiler Installation

### Required for Backend
- **Java Development Kit (JDK) 17 or 21** (`javac` and `java` on `PATH`)
- **Apache Maven 3.9+** (`mvn` on `PATH`, or use IDE built-in Maven)

### Compilers & Interpreters for All 5 Languages
Install the tools for **Sandboxed Local** execution (or install **Docker Desktop** for container execution):

1. **C & C++ (`gcc`, `g++`)**
   - **Windows:** Install [MSYS2 / MinGW-w64](https://www.msys2.org/) or CodeBlocks MinGW and add the `bin` folder (e.g. `C:\msys64\ucrt64\bin` or `C:\Program Files\CodeBlocks\MinGW\bin`) to `PATH`.
   - **Linux (Ubuntu/Debian):** `sudo apt update && sudo apt install -y build-essential`
   - **macOS:** `xcode-select --install`
2. **Java (`javac`, `java`)**
   - Included automatically with JDK 17 / 21 ([Adoptium Eclipse Temurin](https://adoptium.net/)).
3. **Python 3 (`python` / `python3`)**
   - **Windows / macOS:** Download from [python.org](https://www.python.org/downloads/) (check *"Add Python to PATH"*).
   - **Linux:** `sudo apt install -y python3`
4. **JavaScript (`node`)**
   - Download Node.js LTS from [nodejs.org](https://nodejs.org/).
5. **Docker (Recommended for Production / Full Container Isolation)**
   - Install [Docker Desktop](https://www.docker.com/products/docker-desktop/) and pre-pull images:
     ```bash
     docker pull gcc:13-bookworm
     docker pull eclipse-temurin:21-jdk-jammy
     docker pull python:3.12-slim
     docker pull node:22-slim
     ```

Verify all tools:
```bash
java -version
mvn -version
gcc --version
g++ --version
python --version
node --version
```

> **Note:** If a compiler is installed in a non-standard directory, you can set its path explicitly in `src/main/resources/application.properties` under `polyexecute.tools.*`.

---

## 4. Database Configuration

### Option A: H2 Database (Default — Zero Setup)
By default, Poly Execute uses an embedded **H2 file database** stored at `./data/polyexecute`.
- No external database installation is required.
- H2 Web Console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/polyexecute`, User: `sa`, Password: empty).

### Option B: MySQL Database
1. Ensure MySQL Server is running on `localhost:3306`.
2. Update credentials in `src/main/resources/application-mysql.properties` if needed (`spring.datasource.username` / `spring.datasource.password`).
3. Start the application with the `mysql` profile:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```
   Hibernate will automatically create the `poly_execute` database and `execution_history` table.

---

## 5. Running the Application

### From Command Line (Maven)
```bash
cd poly-execute
mvn clean test
mvn spring-boot:run
```
Open your browser at: **http://localhost:8080**

### From IntelliJ IDEA
1. Open IntelliJ IDEA → **File → Open** → select the `poly-execute` folder (containing `pom.xml`).
2. Wait for Maven dependencies to sync automatically.
3. Ensure **Project SDK** is set to JDK 17 or 21 (**File → Project Structure → Project**).
4. Open `src/main/java/com/polyexecute/PolyExecuteApplication.java`.
5. Click the green **Run** button next to `main(String[] args)`.
6. Open `http://localhost:8080` in your browser.

### From Eclipse IDE / Spring Tool Suite (STS)
1. Open Eclipse → **File → Import → Maven → Existing Maven Projects**.
2. Browse to the `poly-execute` directory and click **Finish**.
3. Wait for Maven build & dependency download to complete.
4. Right-click `PolyExecuteApplication.java` → **Run As → Java Application** (or **Spring Boot App**).
5. Open `http://localhost:8080` in your browser.

---

## 6. REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/` | Serves the Poly Execute web dashboard |
| `GET` | `/api/languages` | Lists supported languages, templates, samples, and availability |
| `GET` | `/api/languages/{lang}/template` | Returns default template & samples for a language |
| `POST` | `/api/execute` | Validates, compiles, executes code, and saves history |
| `GET` | `/api/system/capabilities` | Returns active sandbox mode, limits, and runtime availability |
| `GET` | `/api/history` | Lists recent execution history (supports `?language=` & `?limit=`) |
| `GET` | `/api/history/{id}` | Fetches full source code, stdin, stdout, and errors for an entry |
| `DELETE` | `/api/history/{id}` | Deletes a single execution history entry |
| `DELETE` | `/api/history` | Clears all execution history |

---

## 7. Sample Programs Included

Ready-to-run sample files are located in `samples/` and are also available directly from the **Samples** dropdown in the UI:
- `samples/c/calculator.c` — Reads two integers via `stdin` and prints sum & product
- `samples/cpp/vector_sort.cpp` — Sorts a `std::vector<int>` read from `stdin`
- `samples/java/Main.java` — Computes stream sum from space-separated integers in `stdin`
- `samples/python/word_frequency.py` — Counts word frequencies using `collections.Counter`
- `samples/javascript/json_stats.js` — Parses numbers from `stdin` and prints JSON summary stats
