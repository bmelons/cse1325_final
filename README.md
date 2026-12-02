# Testing Software
by CSE 1325 003 - Group 7

Submission date: 1 December 2026

### Team Members
- Andrew Gowan
- Taylor Lynch
- Great Okunola
- Preston Truxillo

## Project Overview

## Key Features and Core Functions

| Feature | Name/Description |
| --- | --- |
| FR-01 | (Educator) Add Test |
| FR-02 | (Educator) Add Test Question |
| FR-03 | Display Tests |
| FR-04 | Display Questions |
| FR-05 | (Educator) Enter Test Editor |
| FR-06 | (Student) Take Test |
| FR-07 | (Accounts) Create Educator Account |
| FR-08 | (Accounts) Create Student Account |
| FR-09 | (Accounts) Account Sign-in |

## Software Requirements
- Program was developed and tested on Java 26+ (but should work on any reasonably "recent" version)
- Swing GUI framework

## Installation Process/Running Instructions
### Downloading Source Code
To download and run the project you will need access to Java 17 or newer's JDK, access to Git will speed up the process.
Either download the source as a zip, or run the following command in a directory to download the source code
```
git clone https://github.com/bmelons/cse1325_final.git
```
### Compiling and Running
To compile and the project, enter the directory of the closed project and run:
```
javac -d bin -sourcepath src src/cse1325final/Frontend.java 
java -cp bin cse1325final.Frontend
```

Alternatively, you can run the source code directly:
```
java src/cse1325final/Frontend.java
```

## Usage Guide
### FR-07, FR-08: Creating a User Account
- Click `Register`.
- Depending on the account type, click on the button next to either `Student` or `Educator`.
- Enter user details.

For educator accounts, you must enter an authorisation code. The default is `1234`, but it is highly recommended to create a file called `auth.txt` and enter the code there as such:
```env
EDUCATOR_AUTH_CODE=YourCodeHere
```

If the default code is entered, `auth.txt` will be generated with `EDUCATOR_AUTH_CODE` filled in with the default code for you.

### FR-09: Account Sign-in
- Click on `Login` and enter the details for the user whose account you want to access. If the credentials are correct, you will be logged in

### FR-01: Add Test
- Make sure you are logged in as an educator.
- Click `Create Test`.
- You will be prompted to enter a name for this test. Enter one and click `Confirm.`
- This will create an empty test.

### FR-02, FR-05: Add and Edit Test Questions
- Make sure you are logged in as an educator.
- Select a test in the list and click `Edit Test`. You can also double-click on a test.
- Here you can `Add`, `Remove`, or `Edit` Test questions. Each test question will have question text, a question type (multiple choice or numeric), and a correct answer.

### FR-03: Display Test
In the `View Tests` tab, tests are displayed in a list. For students, double-clicking on any test will begin the test. For educators, three additional menu buttons are found below the list in the bottom bar. You can click on `Edit Test` to edit a selected test, `Delete Test` to delete a test, or `Create Test` to create a new test as described above. Double-clicking on a test while logged in as an educator will also send you into the test editing UI.

In the `Gradebook` tab, test grades are displayed. For students, test scores for each test the student has taken will be listed. For educators, test scores for the currently selected student will be listed. You can change the selected student via the dropdown in the bottom bar.

### FR-04, FR-06: Take Test
- Make sure you are logged in as a student.
- Go to the `View Tests` tab and double-click on any test seen in the listing.
- For every question in the test, answer the question and click `Submit` to move onto the next question or end the test.

## UML Diagram
The UML diagram included in this project is `Group7_FinalUML.pdf`

Brief of important classes implemented:
### `Frontend`
- Consolidates interface
- Owns `Backend`
### `Backend`
- Organises user registration, logic and processing, and file I/O
- Owns `DataManager` and `DataFile`
### `DataManager`
- Manages individual data pieces
- Owns `Test`, `User`, etc.
### `TestRecord`
- Keeps track of user test data

etc. More details can be found in the attached UML diagram.

## Testing Checklist

Testers: Taylor Lynch, Preston Truxillo

Test Date: 1 December 2026

| Related FR | Test Input / Action | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| FR-01 | Log in as an educator and create a test with a valid name. | A new, empty test is created and displayed in the test list. | Test successfully created and displayed. | OK |
| FR-02 | Open a test editor and add a multiple-choice and numeric question with valid answers. | Both questions are added to the selected test. | Questions successfully added. | OK |
| FR-03 | Open the View Tests tab. | Available tests are displayed in the test list. | Tests successfully displayed. | OK |
| FR-04 | Open a test containing questions. | Questions are displayed when taking the test. | Questions successfully displayed. | OK |
| FR-05 | Log in as an educator, select a test, and enter the editor. | The selected test opens in the editing interface. | Test editor successfully opened. | OK |
| FR-06 | Log in as a student, take a test, and submit answers. | Answers are processed, the test is completed, and the resulting grade is recorded. | Test successfully completed and results recorded. | OK |
| FR-07 | Register an educator account using valid information and the correct authorization code. | An educator account is created successfully. | Educator account successfully created. | OK |
| FR-08 | Register a student account using valid information. | A student account is created successfully. | Student account successfully created. | OK |
| FR-09 | Sign in using valid account credentials. | The user is authenticated and granted access to the application. | Successfully authenticated. | OK |
| FR-01, FR-02 | Attempt to create a test or question with missing or invalid information. | Invalid input is rejected or prevented from being submitted. | Invalid input was rejected and not saved. | OK |
| FR-07, FR-08 | Attempt to register an account with missing information or an invalid educator authorization code. | Registration is rejected. | Registration was rejected with an error or prompt to retry. | OK |
| FR-09 | Attempt to sign in with an incorrect OKword or nonexistent account. | Authentication fails and access is denied. | Login failed and access was denied. | OK |
| FR-01, FR-02, FR-06, FR-07, FR-08, FR-09 | Integration: Create accounts, create a test with questions, sign in as a student, complete the test, and view the resulting grade. | The application correctly handles the complete workflow, including account, test, and grade data. | End-to-end workflow completed and grade recorded as expected. | OK |
| FR-01, FR-03, FR-07, FR-08 | Create sample users and tests, then restart the application and check whether the data persists. | User and test data are successfully saved to and loaded from disk. | `users.dat` and `tests.dat` successfully loaded and stored data. | OK |
| FR-07 | Provide an authorization code through `auth.txt`, then test educator registration. Also verify the default-code fallback when the file is absent. | The application reads the configured authorization code or falls back to the default code. | Both configuration and default-code behavior verified. | OK |

## Known Issues/Software Limitations
No software limitations found.

## Potential Future Enhancements
- Potentially add string question response types for short answer responses/manual educator review
- Software theming
- Question order randomisation
- Load questions from a pool of related questions

## Credits, File Contributions, and Development Log
### Invididual File Contributions
| File | Contributor(s) |
| ---  | --- |
| `Backend.java` | Andrew Gowan, Great Okunola |
| `DataFile.java` | Great Okunola |
| `DataManager.java` | Andrew Gowan, Great Okunola |
| `Frontend.java` | Andrew Gowan |
| `QuestionType.java` | Andrew Gowan |
| `Test.java` | Andrew Gowan, Great Okunola |
| `TestQuestion.java` | Great Okunola |
| `TestRecord.java` | Andrew Gowan, Great Okunola |
| `UIFlowPanel.java` | Andrew Gowan |
| `UIList.java` | Andrew Gowan |
| `UILoginRegister.java` | Andrew Gowan |
| `UIQuestionEdit.java` | Andrew Gowan |
| `UITestQuestionView.java` | Andrew Gowan |
| `User.java`   | Great Okunola |

### Primary Development Responsibilities
- Andrew Gowan: frontend, user registration
- Great Okunola: backend, data management
- Taylor Lynch, Preston Truxillo: testing, bug reporting

### Development Record
Development began by working on the smallest components first, including the user and test data. Minimal backend data management was also implemented to get a feel for the API design.

Afterwards, development split here: Andrew worked on frontend code, while Great worked further on data management backend code. Placeholder user data was used here as the storing of user data was not complete yet.

In the ending stages, Andrew finalised the UI and registration code and Great handled the file load/stores for test and registration data. Educator account authentication was also completed.

### Challenges and Lessons
A challenge we ran into involved figuring out how best to store data, especially for iteration purposes. At first we planned to use a linked list, but then realised that creating an array of each node just to iterate on them was not efficient.

Instead, we simply used arrays, specifically the built-in `ArrayList`. That way, data could be stored contiguously while also being able to expand it.

Another challenge we encountered was figuring out how to store user data. Formatting it manually with a custom-defined format seemed like a lot of effort that could easily be wasted if one careless change was made.

To overcome this, we simply used the built-in `Serializable`. Thanks to the design of our individual components being intended to store data in the first place (users, tests, etc.), we could make them implement `Serializable` to write Java objects as binary files and read them back at runtime. This abstracted the format for us and saved us time trying to create a format, as the format was tied to our code by Java.

### Design Changes
No significant design changes were made from the first submission of our project.

## References
- [java.util.ArrayList](https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/util/ArrayList.html)
- [java.util.Properties](https://docs.oracle.com/javase/8/docs/api/java/util/Properties.html)
- [java.io.Serializable](https://docs.oracle.com/javase/8/docs/api/java/io/Serializable.html)
- [Swing Framework](https://docs.oracle.com/javase/8/docs/api/javax/swing/package-summary.html)
