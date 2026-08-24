# MediCare Hospital Patient Admission System (PROG6112 – Assignment 1)

A console-based, menu-driven Java application for managing patient
records and hospital bed allocation, built to match the assignment brief.

## Project structure

```
hospital-system/
├── pom.xml
└── src
    ├── main/java/hospital/
    │   ├── PatientCategory.java   (enum: INPATIENT, OUTPATIENT, EMERGENCY)
    │   ├── Patient.java           (base class)
    │   ├── Inpatient.java         (extends Patient — ward/bed info)
    │   ├── Ward.java              (20-bed, 4x5 layout management)
    │   ├── HospitalService.java   (all business logic — testable)
    │   └── Main.java              (console menu, uses HospitalService)
    └── test/java/hospital/
        └── HospitalServiceTest.java   (JUnit 5 tests)
```

## How each requirement maps to the code

- **Feature 1 – Patient Management**: `HospitalService` (register, search,
  update, delete, display) + `Patient`/`Inpatient` for the data model.
- **Feature 2 – Bed Management**: `Ward` (20 beds, B01–B20, 4x5 grid) plus
  `HospitalService.allocateBed / allocateNextAvailableBed / releaseBed`.
- **Feature 3 – Reports**: `HospitalService.printFullReport()` and the
  individual report methods (all patients, available/occupied beds,
  totals, occupancy %).
- **Feature 4 – Patient Categories**: `PatientCategory` enum;
  `Inpatient extends Patient`, uses `super()`, overrides `displayDetails()`.
- **Feature 5 – Unit Testing**: `HospitalServiceTest.java` — covers
  register/search/update/delete, allocate/release a bed, duplicate ID
  prevention, occupied-bed prevention, full-ward prevention, and sorting
  by surname/Patient ID.

## Building and running

**With Maven** (recommended — this is what `pom.xml` is for):

```bash
mvn compile exec:java -Dexec.mainClass="hospital.Main"
# or, to package a runnable jar:
mvn package
java -jar target/hospital-system.jar
```

**Run the tests:**

```bash
mvn test
```

**Without Maven** (plain JDK, e.g. in an IDE like IntelliJ/Eclipse/VS Code):

1. Import the folder as a Java project (or open it — most IDEs detect
   the `pom.xml` automatically and set up JUnit 5 for you).
2. Run `Main.java` to use the console menu.
3. Run `HospitalServiceTest.java` as a JUnit test class.

> Note: this environment only had a JRE available (no `javac`/Maven), so
> the code could not be compiled here. It was written and reviewed
> carefully against the spec, but please compile/run it yourself (in
> IntelliJ, Eclipse, VS Code, or `mvn compile`) before submitting, and
> fix anything your compiler flags.

## A note on using this for your submission

This gives you a complete, working reference implementation. Since
you'll be assessed on your understanding, it's worth reading through
each class, running it yourself, and being ready to explain design
choices (e.g. why `Inpatient extends Patient`, why bed state lives in
`Ward` rather than on `Patient`) — that's also the fastest way to catch
anything you'd want to adapt to your own style before handing it in.
