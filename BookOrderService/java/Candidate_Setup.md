## Environment Setup
To be completed before the interview starts, so that the setup is working.

### 1. Install Java JDK 17+

- Download from [Oracle JDK Downloads](https://www.oracle.com/java/technologies/downloads/) — select **JDK 17** (or newer), Windows x64 `.exe` / `.msi` installer.
- Run the installer. It automatically sets `JAVA_HOME` and adds Java to `PATH`.
- Verify in a new terminal:
  ```
  java -version
  javac -version
  ```

### 2. Install Apache Maven 3.8+

- Download the **Binary zip archive** from [maven.apache.org/download.cgi](https://maven.apache.org/download.cgi).
- Extract to a permanent location (e.g., `C:\tools\apache-maven-3.9.6`).
- Add Maven's `bin` folder to your system `PATH`:
  - Search **"Environment Variables"** in Windows Start → Edit the `Path` variable → Add `C:\tools\apache-maven-3.9.6\bin`.
- Verify in a new terminal:
  ```
  mvn -version
  ```

### 3. Install Visual Studio Code

- Download from [code.visualstudio.com](https://code.visualstudio.com/) and install.

### 4. Install Required VS Code Extensions

Open VS Code, go to the Extensions panel (`Ctrl+Shift+X`), and install these:

| Extension | Publisher | Purpose |
|-----------|-----------|---------|
| **Extension Pack for Java** | Microsoft | Java language support, debugging, Maven integration (installs several sub-extensions automatically) |
| **GitHub Copilot** | GitHub | AI code completions (inline suggestions) |
| **GitHub Copilot Chat** | GitHub | AI chat panel for explaining code, asking questions, debugging help |

> **Tip:** Searching "Extension Pack for Java" will install everything you need for Java development in one click (Language Support, Debugger, Maven, Test Runner, etc.).

### 5. Set Up GitHub Copilot (Free License)

1. **Create a GitHub account** (if you don't have one) at [github.com/signup](https://github.com/signup).
2. **Activate Copilot Free** at [github.com/github-copilot/signup](https://github.com/github-copilot/signup) — choose the **Free** plan (no credit card required; includes 2,000 completions and 50 chat messages per month).
3. **Sign in to VS Code** — after installing the GitHub Copilot extensions, click the Copilot icon in the bottom-right status bar → **Sign in to GitHub** → authorize in your browser.
4. **Verify it's working:**
   - Open any `.java` file and start typing — you should see ghost-text suggestions (press `Tab` to accept).
   - Open Copilot Chat with `Ctrl+Alt+I` (or click the chat icon in the sidebar) — ask a question to confirm it responds (please do not overuse if using a free license to keep quota available for the interview).

### 6. Verify setup
Create a simple Java project and test that your setup is working - code compiles, tests run, debugger works.
