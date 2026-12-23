# Student Class Test Cases

These test cases define the checks for the `Student` implementation class. They are executed by JUnit 5 in `src/test/java/edu/university/studentmanagement/StudentTest.java`.

The results below come from this command:

```text
mvn test
```

Run recorded on 26 November 2026 at 13:44:24 +03:00. Maven Surefire reported:

```text
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0 -- edu.university.studentmanagement.StudentTest
Tests run: 36, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The full suite count of 36 includes the existing course, enrollment, and service tests as well as these student tests.

This document is the historical record of the 26 November 2026 test run. It is not the current complete project test count. The current Maven suite has 75 tests.

## TC-STU-01

- **Test Case ID:** TC-STU-01
- **Test Case Name:** Valid student creation
- **Test Objective:** Confirm that a student can be created when every field is valid.
- **Preconditions:** JUnit 5 is available and `Student` can be constructed directly.
- **Test Input:** Student ID `20232468`, first name `Ekin`, last name `Adsay`, email `ekin.devrim.adsay@university.edu`, major `Software Engineering`.
- **Test Steps:**
  1. Create a `Student` with the input above.
  2. Read the student ID, first name, last name, email, and major.
- **Expected Result:** The object is created and each getter returns the supplied value.
- **Actual Result:** `createsValidStudent` passed. The getters returned `20232468`, `Ekin`, `Adsay`, `ekin.devrim.adsay@university.edu`, and `Software Engineering`.
- **Status:** Pass

## TC-STU-02

- **Test Case ID:** TC-STU-02
- **Test Case Name:** Student ID validation
- **Test Objective:** Accept legal student IDs and reject IDs that are too short, too long, or contain illegal characters.
- **Preconditions:** A valid name, email, and major are available so only the student ID changes.
- **Test Input:** Valid IDs `AB12`, `A` followed by 19 digits, and `SE-101`. Invalid IDs `12`, a 21-character ID, `2023 2468`, and `2023_2468`.
- **Test Steps:**
  1. Create students with the three valid IDs.
  2. Attempt to create students with each invalid ID.
- **Expected Result:** Valid IDs are stored. A 4-character ID and a 20-character ID are both accepted. Invalid IDs throw `IllegalArgumentException` and the message mentions `Student ID`.
- **Actual Result:** `acceptsStudentIdAtLengthBoundaries` and `rejectsInvalidStudentId` passed. No invalid ID was stored.
- **Status:** Pass

## TC-STU-03

- **Test Case ID:** TC-STU-03
- **Test Case Name:** First name and last name validation
- **Test Objective:** Accept names made of letters, spaces, apostrophes, and hyphens, and reject names that break those rules.
- **Preconditions:** The other student fields are valid.
- **Test Input:** Valid names `Ekin Devrim` and `O'Brien-Adsay`. Invalid names `1Ekin`, `-Ekin`, `2Adsay`, and a 51-character name.
- **Test Steps:**
  1. Create a student with the valid compound names.
  2. Attempt to create students with each invalid first or last name.
- **Expected Result:** Valid names are stored unchanged. Invalid names throw `IllegalArgumentException` and the message mentions `First name` or `Last name`.
- **Actual Result:** `acceptsNamesWithSpacesApostrophesAndHyphens` and `rejectsInvalidFirstAndLastNames` passed.
- **Status:** Pass

## TC-STU-04

- **Test Case ID:** TC-STU-04
- **Test Case Name:** Email validation
- **Test Objective:** Reject addresses that do not have a valid local part, domain, and top-level domain.
- **Preconditions:** The other student fields are valid.
- **Test Input:** `not-an-email`, `ekin@`, `ekin@university`, and `@university.edu`.
- **Test Steps:**
  1. Attempt to create a student with each address.
- **Expected Result:** Every address is rejected with `IllegalArgumentException`, and the message mentions `Email`.
- **Actual Result:** `rejectsInvalidEmail` passed. None of the four addresses was stored.
- **Status:** Pass

## TC-STU-05

- **Test Case ID:** TC-STU-05
- **Test Case Name:** Major validation
- **Test Objective:** Accept a major that contains letters and has 2 to 80 characters, and reject values outside that rule.
- **Preconditions:** The other student fields are valid.
- **Test Input:** Valid majors `Software Engineering` and `SE`. Invalid majors `A`, `12`, and an 81-character value.
- **Test Steps:**
  1. Create students with the two valid majors.
  2. Attempt to create students with each invalid major.
- **Expected Result:** Valid majors are stored. Invalid majors throw `IllegalArgumentException` and the message mentions `Major`.
- **Actual Result:** `acceptsAndTrimsMajor` and `rejectsInvalidMajor` passed.
- **Status:** Pass

## TC-STU-06

- **Test Case ID:** TC-STU-06
- **Test Case Name:** Empty and null values
- **Test Objective:** Reject a missing or blank value for every student field.
- **Preconditions:** When one field is under test, the other fields are valid.
- **Test Input:** `null`, an empty string, and a whitespace-only string for student ID, first name, last name, email, and major.
- **Test Steps:**
  1. Attempt to create a student with `null` in each field.
  2. Attempt to create a student with an empty or whitespace-only value in each field.
- **Expected Result:** Each attempt throws `IllegalArgumentException` and names the missing field.
- **Actual Result:** `rejectsNullValues` and `rejectsEmptyValues` passed. The earlier `rejectsInvalidStudentInformation` test also passed for its blank student ID, first name, and major examples.
- **Status:** Pass

## TC-STU-07

- **Test Case ID:** TC-STU-07
- **Test Case Name:** Trimming whitespace
- **Test Objective:** Remove spaces from both ends of every stored field without changing the text inside the field.
- **Preconditions:** Each padded value is valid after trimming.
- **Test Input:** `  20232468  `, `  Ekin Devrim  `, `  Adsay  `, `  Ekin.Devrim.Adsay@University.EDU  `, and `  Software Engineering  `.
- **Test Steps:**
  1. Create students using the padded values.
  2. Read the stored fields.
- **Expected Result:** Stored values are `20232468`, `Ekin Devrim`, `Adsay`, the lower-case email, and `Software Engineering`.
- **Actual Result:** `trimsStudentId`, `trimsFirstAndLastNames`, `trimsAndLowercasesEmail`, `acceptsAndTrimsMajor`, and the existing `storesTrimmedStudentInformation` test passed.
- **Status:** Pass

## TC-STU-08

- **Test Case ID:** TC-STU-08
- **Test Case Name:** Email lowercase conversion
- **Test Objective:** Store the email address in lower case.
- **Preconditions:** The address is valid apart from its letter case and surrounding spaces.
- **Test Input:** `  Ekin.Devrim.Adsay@University.EDU  `.
- **Test Steps:**
  1. Create a student with that address.
  2. Read `getEmail()`.
- **Expected Result:** The stored email is `ekin.devrim.adsay@university.edu`.
- **Actual Result:** `trimsAndLowercasesEmail` passed and returned `ekin.devrim.adsay@university.edu`.
- **Status:** Pass

## TC-STU-09

- **Test Case ID:** TC-STU-09
- **Test Case Name:** getFullName()
- **Test Objective:** Confirm that the full name joins the first name and last name with one space.
- **Preconditions:** A student exists with first name `Ekin Devrim` and last name `Adsay`.
- **Test Input:** First name `Ekin Devrim`, last name `Adsay`.
- **Test Steps:**
  1. Create the student.
  2. Call `getFullName()`.
- **Expected Result:** The method returns `Ekin Devrim Adsay`.
- **Actual Result:** `buildsFullNameFromFirstAndLastName` passed. `storesTrimmedStudentInformation` also checked the same full name and passed.
- **Status:** Pass

## TC-STU-10

- **Test Case ID:** TC-STU-10
- **Test Case Name:** equals()
- **Test Objective:** Confirm that student equality depends only on the student ID.
- **Preconditions:** Three student objects can be created: one original, one with the same ID but different personal data, and one with a different ID.
- **Test Input:** ID `20232468` compared with another `20232468` student, with student `20231001`, with `null`, and with the text `20232468`.
- **Test Steps:**
  1. Compare a student with itself.
  2. Compare two students that share an ID.
  3. Compare students with different IDs.
  4. Compare a student with `null` and with a `String`.
- **Expected Result:** The same object and the same ID are equal. A different ID, `null`, and a non-student object are not equal.
- **Actual Result:** `treatsStudentsWithTheSameIdAsEqual` passed for all five comparisons.
- **Status:** Pass

## TC-STU-11

- **Test Case ID:** TC-STU-11
- **Test Case Name:** hashCode()
- **Test Objective:** Confirm that equal students have the same hash code and that the code comes from the student ID.
- **Preconditions:** Two students with ID `20232468` exist, even if their names and majors differ.
- **Test Input:** Student ID `20232468`.
- **Test Steps:**
  1. Create the two students.
  2. Compare their hash codes with each other and with `"20232468".hashCode()`.
- **Expected Result:** Both hash codes are equal, and both equal the hash code of the student ID string.
- **Actual Result:** `usesStudentIdForHashCode` passed.
- **Status:** Pass
