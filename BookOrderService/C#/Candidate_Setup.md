# Candidate Setup — C# Project

Complete these steps **before** the interview begins.

---

## 1. Install .NET 8 SDK

- Download from [dotnet.microsoft.com/download](https://dotnet.microsoft.com/en-us/download) — select **.NET 8** (or newer), Windows x64 installer.
- Run the installer.
- Verify in a **new** terminal:
  ```
  dotnet --version
  ```

## 2. Install Visual Studio Code

- Download from [code.visualstudio.com](https://code.visualstudio.com/) and install.

## 3. Install Required VS Code Extensions

Open VS Code, go to the Extensions panel (`Ctrl+Shift+X`), and install these:

| Extension | Publisher | Purpose |
|-----------|-----------|---------|
| **C# Dev Kit** | Microsoft | C# language support, debugging, solution explorer, test runner (installs the base C# extension automatically) |
| **GitHub Copilot** | GitHub | AI code completions (inline suggestions) |
| **GitHub Copilot Chat** | GitHub | AI chat panel for explaining code, asking questions, debugging help |

> **Tip:** Searching "C# Dev Kit" will install the full C# development experience in one click (IntelliSense, debugging, project management, test explorer, etc.).

## 4. Set Up GitHub Copilot (Free License)

1. **Create a GitHub account** (if you don't have one) at [github.com/signup](https://github.com/signup).
2. **Activate Copilot Free** at [github.com/github-copilot/signup](https://github.com/github-copilot/signup) — choose the **Free** plan (no credit card required; includes 2,000 completions and 50 chat messages per month).
3. **Sign in to VS Code** — after installing the GitHub Copilot extensions, click the Copilot icon in the bottom-right status bar → **Sign in to GitHub** → authorize in your browser.
4. **Verify it's working:**
   - Open any `.cs` file and start typing — you should see ghost-text suggestions (press `Tab` to accept).
   - Open Copilot Chat with `Ctrl+Alt+I` (or click the chat icon in the sidebar) — ask a question to confirm it responds.

## 5. Restore Project Dependencies

1. Open the `C#/` folder in VS Code (**File → Open Folder**).
2. VS Code will detect the solution and may prompt to restore packages — click **Yes**.
3. Or manually restore in terminal:
   ```
   dotnet restore
   ```

## 6. Verify Everything Works

1. In the terminal, run:
   ```
   dotnet --version
   dotnet run --project BookstoreOrders
   ```
   The app should compile and run (with buggy output — that's expected!).
2. Run the tests:
   ```
   dotnet test
   ```
   You should see some tests fail — that's expected and part of the exercise.
