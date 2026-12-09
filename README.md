<div align="center">

<img src="docs/assets/readme-banner.svg" width="100%" alt="GHSS Smart Result Manager — student records and exam results" />

# GHSS Ugali Smart Result Manager

**An Android application project for class, student, examination and academic result management.**

![Kotlin](https://img.shields.io/badge/Kotlin-Android-9575CD?style=flat-square&logo=kotlin&logoColor=white) ![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-3A83F1?style=flat-square&logo=jetpackcompose&logoColor=white) ![Room](https://img.shields.io/badge/Database-Room%20SQLite-4CC9AF?style=flat-square) ![Testing](https://img.shields.io/badge/Testing-JUnit%20%2B%20Robolectric-B8A0FF?style=flat-square)

[Overview](#overview) · [Features](#features) · [Architecture](#architecture) · [Setup](#running-the-project) · [Safety](#privacy-and-security-notes)

</div>

## Overview

GHSS Ugali Smart Result Manager explores a digital workflow for organizing classes, students, exams, marks and result calculations. It is structured as a Kotlin / Jetpack Compose Android application with local Room persistence and unit tests around result calculations.

> **Status:** Academic/portfolio project, not a verified production school system. Do not use with real student records without appropriate authorization, privacy safeguards, security review and reliable backups.

## Features

| Module | Functionality visible in the source |
| --- | --- |
| Academic structure | Classes, sections, students, subjects and academic years |
| Exams | Exam creation, subject configuration and marks entry |
| Calculations | Grades, percentages, result remarks and ranking logic |
| Dashboards | Class and student views and performance charts |
| Export | CSV export of results; shareable result-card images and ZIP generation |
| Configuration | Teacher settings and grade thresholds |
| Local storage | Room database with DAO and repository layers |
| Tests | JUnit calculation-engine test cases and Android testing scaffolding |

## Technology and architecture

- **Platform:** Native Android
- **Language / UI:** Kotlin, Jetpack Compose and Material 3
- **Data:** Room (SQLite), DAOs and `SchoolRepository`
- **Architecture:** Screens → `SchoolViewModel` → repository → Room
- **Logic:** `CalculationEngine`, `ExcelHelper` (CSV handling), `ResultCardGenerator`
- **Testing:** JUnit, Robolectric and Android UI testing dependencies

```text
app/src/
├── main/java/com/example/
│   ├── data/db/              # Room database / DAO
│   ├── data/model/           # School and examination entities
│   ├── data/repository/      # Data operations
│   ├── ui/screens/           # Teacher-facing workflows
│   ├── ui/viewmodel/         # SchoolViewModel
│   └── util/                 # Calculations, CSV and result cards
├── test/java/com/example/    # Unit and Robolectric tests
└── androidTest/              # Instrumentation test scaffolding
```

## Running the project

1. Clone the repository and open it in Android Studio.
2. Sync Gradle and use the compatible Android SDK and toolchain versions specified in the project.
3. Verify all dependencies and environment configuration; do not commit real API credentials.
4. Build and run on an Android emulator or a test device.
5. Execute the calculation-focused unit tests before introducing changes to grading or ranking.

The repository contains Gradle project and version-catalog files, but **a clean build and the full tests have not been independently verified for this portfolio review**. The Gradle wrapper JAR is also not present in the inspected tree; you may need a compatible local Gradle installation or to restore wrapper files.

## Privacy and security notes

**Important before any real-school use or public deployment:**

- Teacher settings currently define a default PIN and disabled PIN enforcement by default. This must be replaced or hardened.
- The Room database currently uses `fallbackToDestructiveMigration()`, which can cause loss of stored records on incompatible schema upgrades.
- Android backup and data extraction settings should be reviewed to prevent unintended exposure of student data.
- Use **synthetic student records only** in demo screenshots, test databases and public documentation.
- Verify school name/logo usage and publication permissions before making the repository public.
- This project should not be represented as an audited or production-ready system.

## Testing and engineering roadmap

- [ ] Complete a clean Android Studio build and record toolchain instructions
- [ ] Run unit tests; add tests for grade boundaries, ties and empty datasets
- [ ] Add non-destructive Room schema migration and backup/restore checks
- [ ] Strengthen PIN protection and protect sensitive information
- [ ] Add a synthetic-data demo, screenshots and short walkthrough
- [ ] Add automated build / test checks with GitHub Actions
- [ ] Document contributions and scope of real-world use accurately

## Credits

An academic software project. Credit any school partners, collaborators and AI-assisted development tools appropriately; school branding and real student information must not be published without permission.

---

<div align="center"><sub>Making academic workflows easier to explore, test and improve.</sub></div>
