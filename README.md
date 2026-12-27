# Trade API

Open this folder in VS Code. Install Git and a JDK 21, then set JAVA_HOME to
the JDK folder. Maven is included through the wrapper.

1. Press Ctrl+Shift+X and search for @recommended. Install GitLens, Language
   Support for Java by Red Hat, and Debugger for Java.
2. Run Java: Configure Java Runtime from Ctrl+Shift+P and select JDK 21.
   Open a fresh terminal and verify Java 21 with `.\mvnw.cmd -v`.
3. Press Ctrl+Shift+B to run the tests and package the app.
4. Press F5 and select Trade API to build and debug on 127.0.0.1 port 8081.
   Use Ctrl+F5 to run without debugging. Stop with Shift+F5 before rebuilding.
5. Use the requests in [.vscode/demo.http](.vscode/demo.http) for port 8081.
   The first valid POST creates a trade. Use its returned ID for GET requests.
   The in-memory H2 database resets on restart.

For Git, open Source Control with Ctrl+Shift+G. Review each diff, stage changes
with +, enter a message, and commit. Use the command palette to open the
GitLens Commit Graph. Check the branch in the status bar before pushing.

## Windows terminal

```powershell
.\mvnw.cmd -B package
java -jar target/trade-api-1.0.0.jar --server.port=8081
```

Stop the terminal server with Ctrl+C before using F5 on the same port.
The default port without the override is 8080, as used in demo.http.
