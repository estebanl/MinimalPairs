# Contributing to Minimal Pairs

Thanks for your interest in contributing to Minimal Pairs!

## Getting started

### Prerequisites
- **Java 17** for Gradle/Kotlin builds (use the included `./gradlew` wrapper)
- **Xcode on macOS** for iOS targets
- **Python 3.12** for the pronunciation scorer backend (`backend/`) and tooling scripts (`scripts/`)

### Project layout
- `composeApp/src/commonMain/` — shared Kotlin/Compose UI, domain logic, persistence, and `composeResources/`
- `composeApp/src/{androidMain,iosMain,jvmMain}/` — platform-specific implementations
- `androidApp/` — Android launcher app hosting `composeApp`
- `iosApp/` — Xcode host application
- `backend/` — FastAPI phoneme scorer service (`app/main.py` and `tests/`)
- `specs/` and `docs/` — behavior contracts and operational guides
- `third_party/` — vendored third-party assets (see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md))

## Running builds and tests

From the repository root:

```bash
# Launch desktop app
./gradlew :composeApp:run

# Run Kotlin tests (JVM + Android host — required by CI)
./gradlew :composeApp:jvmTest :composeApp:testAndroidHostTest

# Compile platform targets
./gradlew :composeApp:compileAndroidMain
./gradlew :androidApp:assembleDebug
./gradlew :composeApp:compileKotlinIosSimulatorArm64
```

For the Python backend and scripts:

```bash
python -m pip install -r backend/requirements.txt

# Run backend API tests (required by CI)
(cd backend && python -m pytest tests)

# Run script tests (required by CI)
python -m pytest scripts/tests
```

## Conventions

- Follow surrounding code style with four-space indentation (`PascalCase` for Kotlin types/composables, `camelCase` for functions/properties, `snake_case` for Python).
- Keep shared logic in `commonMain` and platform APIs in their corresponding source sets.
- Centralize Gradle dependencies in `gradle/libs.versions.toml`.
- Add regression tests for behavior changes, and update affected files in `specs/` and Room schema snapshots in `composeApp/schemas/` when applicable.
- Never commit API keys, keystores, or credentials.

## Pull requests

1. Branch off `main` and keep changes focused.
2. Use concise imperative commit subjects (e.g., `Add ...`, `Fix ...`, `Preserve ...`).
3. Ensure both CI test suites pass (`Kotlin tests (JVM + Android host)` and `Python tests (backend + scripts)`).
4. Fill out the PR template with the problem, resulting behavior, validation commands/results, and screenshots for UI changes.

## Security & conduct

- Report security vulnerabilities privately via [SECURITY.md](SECURITY.md).
- Please follow our [Code of Conduct](CODE_OF_CONDUCT.md) in all interactions.
- By contributing original code, you agree that your contributions will be licensed under the repository's [MIT License](LICENSE).
