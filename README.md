# Spin the Globe 🌎
### A holiday picker made by Team Visa

The application uses:
  - `gradle` to build the project
  - `thymeleaf` for templating
  - `flyway` to manage `postgres` db migrations
  - `playwright` for feature testing
  - `datafaker` to generate fake names for testing
  - `junit5` for unit testing
  - `zitadel` and `spring-security` for authentication and user management
  - `lombok` to generate getters and setters for us

  ### QuickStart Instructions

- Click "Use this template" to create a copy of this repo on your GitHub account.
- Open the codebase in an IDE like InteliJ or VSCode
  - If using IntelliJ, accept the prompt to install the Lombok plugin (if you don't get prompted, press command and comma
  to open the Settings and go to Plugins and search for Lombok made by Jetbrains and install).
- Create two new Postgres databases called `spintheglobe_development` and `spintheglobe_test`
- The project includes the Gradle wrapper (`./gradlew`), which downloads the right version of Gradle for you
- [Set up a Zitadel app](https://journey.makers.tech/pages/zitadel), then put your Zitadel instance's address (`issuer-uri`) and
  your app's `client-id` into `src/main/resources/application.yml`
- Build the app and start the server, using the Gradle command `./gradlew bootRun`
> The database migrations will run automatically at this point
- Visit `http://localhost:8080/` to sign up

### Running the tests

- Make sure the `spintheglobe_test` database exists
- Run the tests with `./gradlew test`. The tests start the app themselves, so you don't need it running

Playwright downloads the browser it needs the first time you run the tests, which can take a minute or two.

> All the tests should pass. If one or more fail, read "Common Setup Issues" below.

### Writing tests with a signed-in user

When you use the app for real, you sign in through Zitadel. Doing that in a test would be slow and would need the
internet, so the tests skip it. Instead, every request in a test comes from a test user (`test-user@example.com`) who is
already signed in. This is set up in `config/TestSecurityConfiguration.java` in the test folder.

The app expects every signed-in person to have a row in the `users` table. `feature/PostTest.java` shows how to set
this up: before each test it saves a `User` for the test user, and after each test it empties the database. Your tests can then use the site
through Playwright and check the database afterwards.

If your test needs the test user's email address, use `TestSecurityConfiguration.TEST_USER_EMAIL` rather than typing it
out. You can also save extra users and posts through the repositories to test what happens with more than one user.

`config/AnonymousAccessTest.java` is different: it uses the app's real security setup to check that someone who isn't
signed in gets sent to Zitadel.

### Common Setup Issues

### Validation errors when trying to run

Means local db isn't up to date to most recent migration.
Drop the databases with
`dropdb spintheglobe_development` and `dropdb spintheglobe_test`.
Re-create the databases with
`createdb spintheglobe_development` and `createdb spintheglobe_test`.

#### Postgres connection refused

Both databases need to exist and be reachable at `localhost:5432`. The migrations run when the app starts, so the
databases must be there first.

#### Playwright can't download a browser

The first test run downloads a browser. If your network blocks the download, see the
[Playwright docs](https://playwright.dev/java/docs/browsers) for how to install it yourself.

## Existing features

This app already has a few basic features
* A user can enter their holiday preferences
* A user is given a holiday location that best fits entered preferences

### What is Zitadel?
Zitadel is a service that handles user authentication and authorisation for you, it will store data related to that such
as username, passwords, 2 factor codes, oauth details (e.g. log in with google) etc, but you still need to store all the information you want to
about the user e.g. favourite ice cream flavour, pet name etc. It’s not a database of users, it’s an auth handling service.

Using a third-party service means you don’t have to worry about protecting critical information like login data and gives
you automatic features like oauth integration for free. This can save businesses a lot of time and money.

## Design

This app uses the repository pattern. The repository pattern separates the business logic of models from the responsibility of connecting to the database and making queries. Take a look in the `src/main/java/repository` and you'll find `PostRepository` which generates and executes queries to Create, Read, Update and Delete (CRUD) posts. Depending on what you've built in the past, it might or might not feel familiar to you.
