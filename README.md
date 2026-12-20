# Selenium BDD framework

Browser tests written in Gherkin and run from the command line or Jenkins. You choose the environment, browser,
headless or headed mode, and tags for each run.

Built with Selenium 4, Cucumber 8, TestNG, Maven Surefire and the Page Object Model.

- [Quick start](#quick-start)
- [Run options](#run-options)
- [Environments](#environments)
- [Tags](#tags)
- [Reports](#reports)
- [Jenkins](#jenkins)
- [How it works](#how-it-works)
- [Add a test](#add-a-test)
- [Troubleshooting](#troubleshooting)

## Quick start

You need JDK 17 or later, Chrome, and internet access. The Maven Wrapper downloads Maven, and Selenium downloads
the browser driver.

Windows (PowerShell):

    .\mvnw.cmd clean test "-Dtags=@smoke"

Linux or macOS:

    sh ./mvnw clean test "-Dtags=@smoke"

This runs the smoke test against INT in headless Chrome. When it finishes, open
`target/cucumber-reports/cucumber.html`.

## Run options

Add options as `"-Dname=value"`. Keep the quotes: PowerShell can split or misread the option without them.

| Option | Values | Default |
|---|---|---|
| `env` | `INT`, `STAGE`, `PROD` | `INT` |
| `browser` | `chrome`, `edge`, `firefox` | `chrome` |
| `headless` | `true` (no window), `false` (headed) | `true` |
| `tags` | Cucumber tag expression | `not @wip` |
| `threads` | Number of scenarios to run at once | `2` |
| `base.url` | URL to use instead of the environment's own | from the config file |
| `timeout.seconds` | Longest wait for an element | from the config file (`15`) |

The defaults for the first five are in `pom.xml`.

Example, STAGE in a visible browser, one scenario at a time:

    .\mvnw.cmd clean test "-Denv=STAGE" "-Dheadless=false" "-Dtags=@regression" "-Dthreads=1"

## Environments

`env` selects a file in `src/test/resources/config`:

| `env` | File |
|---|---|
| `INT` | `int.properties` |
| `STAGE` | `stage.properties` |
| `PROD` | `prod.properties` |

**The URLs are samples.** All three open google.com with a different query string. Replace `base.url` in each file
with your real URL.

To add an environment, for example QA:

1. Add `QA` to `Environment.java`.
2. Create `qa.properties` with `base.url` and `timeout.seconds`.
3. Add `QA` to the `TEST_ENV` choices in the `Jenkinsfile`.

Do not put passwords in these files, because they are committed to Git. Use Jenkins credentials instead.

## Tags

| Tag | Use |
|---|---|
| `@google` | Every scenario in the sample feature |
| `@smoke` | Quick check that the page loads |
| `@regression` | Fuller checks |
| `@wip` | Unfinished scenarios; skipped by default |

Combine them with `and`, `or` and `not`, for example `@google and not @regression`.

Passing your own `tags` replaces the default, so `@wip` scenarios are no longer skipped. Add `and not @wip` if you
need to leave them out.

If no scenario matches, the build fails. This stops a mistyped tag from looking like a pass.

## Reports

Each run writes these files to `target/cucumber-reports`:

| File | Use |
|---|---|
| `cucumber.html` | Read in a browser; includes screenshots of failed scenarios |
| `cucumber.json` | Input for other reporting tools |
| `cucumber.xml` | Test results shown by Jenkins |

It also writes raw Allure results to `target/allure-results`. Jenkins builds the Allure report from them.

Each scenario also logs the environment, URL, browser and mode it used. `clean` deletes the previous reports.

## Jenkins

### Set up the job

1. Push this project to Git.
2. In Jenkins, create a **Pipeline** job.
3. Choose **Pipeline script from SCM**, then enter the repository and branch. Leave the script path as `Jenkinsfile`.
4. Run the job once so that Jenkins reads the parameters. That run uses the defaults.
5. From then on, use **Build with Parameters**.

### Parameters

| Jenkins parameter | Run option | Default |
|---|---|---|
| `TEST_ENV` | `env` | `INT` |
| `BROWSER` | `browser` | `chrome` |
| `HEADLESS` | `headless` | ticked |
| `TAGS` | `tags` | `@smoke` |
| `THREADS` | `threads` | `2` |

Enter `TAGS` without quotes. The same `Jenkinsfile` works on Windows and Linux agents. It shows the test results on
the build page, archives the reports, and adds Cucumber and Allure report links to each build.

### Agent requirements

- JDK 17 or later, with `JAVA_HOME` set or `java` on the `PATH`
- The browser you select
- Internet access, or internal mirrors, for Maven dependencies and browser drivers
- The Jenkins Pipeline, JUnit, Cucumber reports and Allure plugins
- An Allure installation, added under **Manage Jenkins > Tools**
- For headed runs, a desktop session. A Windows agent running as a service does not show a browser, and a Linux
  agent needs a virtual display such as Xvfb.

## How it works

    Jenkins or command line
      -> pom.xml (Surefire passes the options to the tests)
        -> TestRunner (finds scenarios that match the tags)
          -> Hooks (starts a browser for each scenario)
            -> Steps -> Page objects -> Browser
          -> Hooks (takes a screenshot on failure, closes the browser)

Java code is in `src/test/java/com/example`:

| File | Responsibility |
|---|---|
| `config/TestConfig.java` | Reads the run options and the environment file |
| `config/Environment.java` | Lists the allowed environments |
| `driver/DriverFactory.java` | Creates and closes browsers, one per thread |
| `hooks/Hooks.java` | Runs before and after each scenario |
| `pages/BasePage.java` | Shared waits and actions |
| `pages/GoogleHomePage.java` | Locators and actions for the sample page |
| `steps/GoogleHomeSteps.java` | Connects Gherkin steps to the page object; contains the assertions |
| `runner/TestRunner.java` | Starts Cucumber and sets the report locations |

Feature files are in `src/test/resources/features`.

Scenarios run in parallel, so each one must work on its own. Do not share data between them in static fields.

## Add a test

This example checks that the search box can be cleared.

**1. Write the scenario** in `google_home.feature`:

```gherkin
  @regression @clear
  Scenario: Search box can be cleared
    When I type "selenium" in the search box
    And I clear the search box
    Then the search box should contain ""
```

Only the `I clear the search box` step is new. The others already exist.

**2. Add the action** to `GoogleHomePage.java`:

```java
    public void clearSearchText() {
        visible(SEARCH_BOX).clear();
    }
```

**3. Add the step** to `GoogleHomeSteps.java`:

```java
    @When("I clear the search box")
    public void clearSearchBox() {
        homePage.clearSearchText();
    }
```

**4. Run it:**

    .\mvnw.cmd clean test "-Dtags=@clear"

For a new page, create a class in `pages` that extends `BasePage`, and a matching class in `steps`. Cucumber finds new
step classes and feature files automatically.

Conventions:

- Keep locators and browser actions in page objects, and assertions in steps.
- Use the waits in `BasePage` instead of `Thread.sleep`.
- Write each step once. Cucumber reports an error if two methods match the same step.

## Troubleshooting

| Problem | Cause and fix |
|---|---|
| `No tests were executed!` | No scenario matches `tags`. Check the spelling and the `@`. |
| `Unknown env '...'` | Use `INT`, `STAGE` or `PROD`. |
| `release version 17 not supported` | Maven is using an older JDK. Point `JAVA_HOME` to JDK 17 or later. |
| Browser or driver cannot be found | Check that the browser is installed and that the machine can download drivers. |
| Headed run shows no window in Jenkins | The agent has no desktop session. See [Agent requirements](#agent-requirements). |
| Google shows a CAPTCHA | Google can block automated searches. The samples type in the search box but do not submit. |
| Passes alone but fails with others | Run with `"-Dthreads=1"`. If that passes, scenarios are sharing data or the machine is overloaded. |
| `sun.misc.Unsafe` warnings at startup | Harmless. They come from Maven 3.9 on recent JDKs, not from the tests. |
