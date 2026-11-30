package cse1325final;

import java.util.ArrayList;
import java.io.*;

public class Backend {
    private static final DataManager dataManager = new DataManager(false,false);

    // Only one user can be logged in at a time
    private static User currentUser;

    // Account restrictions
    private static final int PASSWORD_MINIMUM_LENGTH = 3;
    private static final int PASSWORD_MAXIMUM_LENGTH = 20;

    private static final int USERNAME_MINIMUM_LENGTH = 3;
    private static final int USERNAME_MAXIMUM_LENGTH = 20;

	// Exceptions
    public static final class PasswordLengthException extends Exception {
        public PasswordLengthException() {
            super("Password must be greater than "
                    + PASSWORD_MINIMUM_LENGTH
                    + " characters and less than "
                    + PASSWORD_MAXIMUM_LENGTH + " characters.");
        }
    }

    public static final class UsernameLengthException extends Exception {
        public UsernameLengthException() {
            super("Username must be greater than "
                    + USERNAME_MINIMUM_LENGTH
                    + " characters and less than "
                    + USERNAME_MAXIMUM_LENGTH + " characters.");
        }
    }

    public static final class IncompatibleRecordException extends Exception {
        public IncompatibleRecordException() {
            super("The TestRecord does not match the given Test.");
        }
    }

    public static final class InvalidPermissionsException extends Exception {
        public InvalidPermissionsException(PermissionLevel found, PermissionLevel expected) {
            super("Invalid permissions. Found " + found + " but expected " + expected + ".");
        }

        public InvalidPermissionsException(PermissionLevel found) {
            super("Invalid permissions: " + found);
        }

        public InvalidPermissionsException() {
            this(PermissionLevel.NONE);
        }
    }

    public static final class InvalidAuthorizationException extends Exception {
        public InvalidAuthorizationException() {
            super("Invalid authorization code.");
        }
    }

    public static final class DuplicateUsernameException extends Exception {
        public DuplicateUsernameException() {
            super("That username is already in use.");
        }
    }

    public static final class InvalidTestException extends Exception {
        public InvalidTestException(String message) {
            super(message);
        }
    }

	// Authentication
    public boolean login(String username, String password) {

        User user = dataManager.getUser(username);

        if (user == null) {
            return false;
        }

        if (!password.equals(user.getPassword())) {
            return false;
        }

        if (user.getPermissionLevel() == PermissionLevel.NONE) {
            return false;
        }

        currentUser = user;
        Frontend.onLogin();
        return true;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public static String getAuthCode() {
    	try {
			return DataFile.getAuthCode();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	return null;
    }
    
    public static void setAuthCode(String code) throws IOException {
    	DataFile.setAuthCode(code);
    }
	
	// Registration
    public User register(
            String username,
            String password,
            String firstName,
            String lastName,
            PermissionLevel permissionLevel,
            String authCode)
            throws PasswordLengthException,
                   UsernameLengthException,
                   InvalidPermissionsException,
                   InvalidAuthorizationException,
                   DuplicateUsernameException
	{
        if (username == null || username.length() <= USERNAME_MINIMUM_LENGTH || username.length() >= USERNAME_MAXIMUM_LENGTH) {
            throw new UsernameLengthException();
        }

        if (password == null || password.length() <= PASSWORD_MINIMUM_LENGTH || password.length() >= PASSWORD_MAXIMUM_LENGTH) {
            throw new PasswordLengthException();
        }

        if (firstName == null || firstName.trim().isEmpty() || lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("First and last names cannot be empty.");
        }

        if (dataManager.getUser(username) != null) {
            throw new DuplicateUsernameException();
        }

        if (permissionLevel == null) {
            permissionLevel = PermissionLevel.STUDENT;
        }

        if (permissionLevel == PermissionLevel.NONE) {
            throw new InvalidPermissionsException();
        }

        if (permissionLevel == PermissionLevel.EDUCATOR) {
            authorizeEducator(authCode);
        }

        User newUser = new User(firstName.trim(), lastName.trim(), username, password);

        newUser.setPermissionLevel(permissionLevel);
        newUser.setID(generateUserID());

        dataManager.addUser(newUser);

        return newUser;
    }

    public void authorizeEducator(String authCode) throws InvalidAuthorizationException {
        try {
            String correctCode = DataFile.getAuthCode();

            if (!correctCode.equals(authCode)) {
                throw new InvalidAuthorizationException();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load authorization codes.", e);
        }
    }

	// Permissions
    private static void requireLogin() throws InvalidPermissionsException {
        if (currentUser == null) {
            throw new InvalidPermissionsException();
        }
    }

    private static void requirePermission(PermissionLevel expected) throws InvalidPermissionsException {
        requireLogin();

        if (currentUser.getPermissionLevel() != expected) {
            throw new InvalidPermissionsException(currentUser.getPermissionLevel(), expected);
        }
    }

	// ID generation
    private static int generateUserID() {
        int highestID = 0;

        for (User user : dataManager.getUsers()) {
            if (user.getID() > highestID) {
                highestID = user.getID();
            }
        }

        return highestID + 1;
    }

    private static int generateTestID() {
        int highestID = 0;

        for (Test test : dataManager.getTests()) {
            if (test.getId() > highestID) {
                highestID = test.getId();
            }
        }

        return highestID + 1;
    }
	
    public static String getAuthorName(int authorID) {
    	User user = dataManager.getUser(authorID);
    	if (user == null) {
    		return "Unknown User";
    	}
    	return user.getFullName();
    }
    
	// Test creation
    public static Test createTest(String name) throws InvalidPermissionsException, InvalidTestException {
        requirePermission(PermissionLevel.EDUCATOR);

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidTestException("Test name cannot be empty.");
        }

        Test test = new Test(generateTestID(), name.trim(), currentUser.getID());

        dataManager.addTest(test);

        return test;
    }
    
    public static void deleteTest(Test test) throws InvalidPermissionsException, InvalidTestException {
        requirePermission(PermissionLevel.EDUCATOR);

        if (test == null) {
            throw new InvalidTestException("Test not found.");
        }

        if (!getOwnership(test)) {
            throw new InvalidPermissionsException(currentUser.getPermissionLevel(), PermissionLevel.EDUCATOR);
        }

        dataManager.removeTest(test.getId());
        dataManager.saveTestData();
    }

	// Question management
    public static void addQuestion(int testID, TestQuestion question) throws InvalidPermissionsException, InvalidTestException {
        requirePermission(PermissionLevel.EDUCATOR);

        Test test = dataManager.getTest(testID);

        if (test == null) {
            throw new InvalidTestException("Test not found.");
        }

        if (test.getAuthorId() != currentUser.getID()) {
            throw new InvalidPermissionsException(currentUser.getPermissionLevel(), PermissionLevel.EDUCATOR);
        }

        if (question == null) {
            throw new InvalidTestException("Question cannot be empty.");
        }

        test.addQuestion(question);

        recalculateTestScores(test);
        dataManager.saveTestData();
    }

    public void removeQuestion(int testID, int questionIndex) throws InvalidPermissionsException, InvalidTestException {
        requirePermission(PermissionLevel.EDUCATOR);

        Test test = dataManager.getTest(testID);

        if (test == null) {
            throw new InvalidTestException("Test not found.");
        }

        if (test.getAuthorId() != currentUser.getID()) {
            throw new InvalidPermissionsException(currentUser.getPermissionLevel(), PermissionLevel.EDUCATOR);
        }

        if (questionIndex < 0 || questionIndex >= test.getQuestionCount()) {
            throw new InvalidTestException("Invalid question index.");
        }

        test.removeQuestion(questionIndex);

        recalculateTestScores(test);
        dataManager.saveTestData();
    }

	// Test retrival
    public static ArrayList<Test> getAvailableTests() {
        return dataManager.getTests();
    }
    
    public static User[] getAllStudents() {
    	return dataManager.getAllStudents();
    }

    public static Test getTest(int testID) {
        return dataManager.getTest(testID);
    }

    public static Test getTest(String name) {
        return dataManager.getTest(name);
    }
    
    public static boolean getOwnership(Test test) {
    	return test.getAuthorId() == currentUser.getID();
    }
    
    public static TestRecord getRecord(Test test, int userID) {
    	for (TestRecord record : test.getResults()) {
    		if (record.getUserId() == userID) return record;
    	}
    	return null;
    }
	
	// Test submission
    public TestRecord submitTest(int testID, ArrayList<Integer> answers)
            throws InvalidPermissionsException,
                   InvalidTestException,
                   IncompatibleRecordException
	{
        requirePermission(PermissionLevel.STUDENT);

        Test test = dataManager.getTest(testID);

        if (test == null) {
            throw new InvalidTestException("Test not found.");
        }

        if (answers == null) {
            throw new InvalidTestException("Answers cannot be null.");
        }

        double score = calculateScore(answers, test);

        TestRecord record = new TestRecord(
            currentUser.getID(),
            testID,
            answers,
            score
        );

        dataManager.addTestRecord(record);
       

        return record;
    }
    public void submitTest(TestRecord record)
            throws InvalidPermissionsException,
                   InvalidTestException,
                   IncompatibleRecordException
	{
        requirePermission(PermissionLevel.STUDENT);

        Test test = dataManager.getTest(record.getTestId());
        ArrayList<Integer> answers = record.getAnswers();

        if (test == null) {
            throw new InvalidTestException("Test not found.");
        }

        if (record.getAnswers() == null) {
            throw new InvalidTestException("Answers cannot be null.");
        }

        double score = calculateScore(answers, test);
        record.setScore(score);

        dataManager.addTestRecord(record);

        return;
    }

	// Grading
    public static double calculateScore(TestRecord record, Test test) throws IncompatibleRecordException {
        if (record == null) {
            throw new IllegalArgumentException("Test record cannot be null.");
        }

        return calculateScore(record.getAnswers(), test);
    }

    public static double calculateScore(ArrayList<Integer> answers, Test test) throws IncompatibleRecordException {
        if (test == null || answers == null) {
            throw new IllegalArgumentException("Test and answers cannot be null.");
        }

        ArrayList<TestQuestion> questions = test.getQuestions();

        if (questions.size() != answers.size() || questions.isEmpty()) {
            throw new IncompatibleRecordException();
        }

        int correctAnswers = 0;

        for (int i = 0; i < questions.size(); i++) {
            TestQuestion question = questions.get(i);
            Object submittedAnswer = answers.get(i);

            if ((submittedAnswer instanceof Integer) && question.isCorrect((Integer) submittedAnswer)) {
                correctAnswers++;
            }
        }

        return (double) correctAnswers / questions.size();
    }

	// Test results
    public ArrayList<TestRecord> getCompletedTests() throws InvalidPermissionsException {
        requireLogin();

        if (currentUser.getPermissionLevel() == PermissionLevel.STUDENT) {
            return dataManager.getCompletedTests(currentUser.getID());
        }

        throw new InvalidPermissionsException(currentUser.getPermissionLevel(), PermissionLevel.STUDENT);
    }

	// retroactive grading
    private static void recalculateTestScores(Test test) {
        for (TestRecord record : test.getResults()) {
            try {
                double newScore = calculateScore(record, test);
                record.setScore(newScore);
            } catch (IncompatibleRecordException e) {
                // record no longer matches the test
                record.setScore(0.0);
            }
        }
    }
    

}
