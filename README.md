NOTE: TURN THIS INTO A _***PDF***_ WHEN THE PROJECT IS DONE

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
| FR-01 | Educator - Add test |
| FR-02 | Educator - Add Question |
| FR-03 | Educator - Display Tests |
| FR-04 | Educator - Display Questions |
| FR-05 | Educator - Enter Test Editor |
| FR-06 | Student - Take Test |
| FR-07 | Accounts - Create Educator Account |
| FR-08 | Accounts - Create Student Account |
| FR-09 | Accounts - Account Sign-in |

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

[TODO]

## UML Diagram
The UML diagram included in this project is `Group7_FinalUML.pdf`

[TODO]

## Testing Checklist
A check next to the description indicates that the test passed.

[TODO]

- [X] Create sample users
- [X] Create sample tests
- [X] Register sample users with sample test data
- [X] `tests.dat` loads/stores from/to disk
- [X] `users.dat` loads/stores from/to disk
- [X] Program can read from `auth.txt` to authenticate educator accounts, otherwise will fall back on a default authentication code


## Known Issues/Software Limitations
No software limitations found.

## Potential Future Enhancements
[TODO]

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
[TODO] - primarily just the Swing/Java APIs