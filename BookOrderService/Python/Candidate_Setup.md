# Candidate Setup — Python Project

Complete these steps **before** the interview begins.

---

### 1. Install Python 3.10+

- Download from [python.org/downloads](https://www.python.org/downloads/) — select the latest **Python 3.x** Windows installer (64-bit).
- Run the installer. **Check "Add python.exe to PATH"** on the first screen before clicking Install.
- Verify in a **new** terminal:
  ```
  python --version
  pip --version
  ```

### 2. Install Visual Studio Code

- Download from [code.visualstudio.com](https://code.visualstudio.com/) and install.

### 3. Install Required VS Code Extensions

Open VS Code, go to the Extensions panel (`Ctrl+Shift+X`), and install these:

| Extension | Publisher | Purpose |
|-----------|-----------|---------|
| **Python** | Microsoft | Python language support, debugging, IntelliSense, linting |
| **Pylance** | Microsoft | Fast, feature-rich Python language server (usually installed with the Python extension) |
| **GitHub Copilot** | GitHub | AI code completions (inline suggestions) |
| **GitHub Copilot Chat** | GitHub | AI chat panel for explaining code, asking questions, debugging help |

> **Tip:** The Python extension from Microsoft will auto-install Pylance. You just need to search "Python" and install the one by Microsoft.

### 4. Set Up GitHub Copilot (Free License)

1. **Create a GitHub account** (if you don't have one) at [github.com/signup](https://github.com/signup).
2. **Activate Copilot Free** at [github.com/github-copilot/signup](https://github.com/github-copilot/signup) — choose the **Free** plan (no credit card required; includes 2,000 completions and 50 chat messages per month).
3. **Sign in to VS Code** — after installing the GitHub Copilot extensions, click the Copilot icon in the bottom-right status bar → **Sign in to GitHub** → authorize in your browser.
4. **Verify it's working:**
   - Open any `.py` file and start typing — you should see ghost-text suggestions (press `Tab` to accept).
   - Open Copilot Chat with `Ctrl+Alt+I` (or click the chat icon in the sidebar) — ask a question to confirm it responds (please do not overuse if using a free license to keep quota available for the interview).

### 5. Install Project Dependencies

1. Open the `Python/` folder in VS Code (**File → Open Folder**).
2. VS Code may prompt to select a Python interpreter — choose your Python 3.10+ installation.
3. Open a terminal in VS Code and run:
   ```
   pip install -r requirements.txt
   ```

### 6. Verify Setup

Create a simple Python project and test that your setup is working — code runs, tests pass with `pytest`, debugger works.
