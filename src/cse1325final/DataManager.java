package cse1325final;

import java.io.IOException;
import java.util.ArrayList;

public class DataManager {
    // Stored data
    private ArrayList<User> users;
    private ArrayList<Test> tests;
    private boolean isUsingPlaceholders; // prevents saving to files

    public DataManager() {
        users = new ArrayList<>();
        tests = new ArrayList<>();

        importUsers();
        importTests();
        this.isUsingPlaceholders = false;
    }

    public DataManager(boolean usePlaceholderTestData, boolean usePlaceholderUserData) {
        this.isUsingPlaceholders = usePlaceholderTestData || usePlaceholderUserData;
        if (usePlaceholderTestData) {
            tests = PlaceholderData.getTests();
        } else {
            tests = new ArrayList<>();
            importTests();
        }

        if (usePlaceholderUserData) {
            users = PlaceholderData.getUsers();
        } else {
            users = new ArrayList<>();
            importUsers();
        }
    }

    // User management
    public void addUser(User user) {
        if (user == null || getUser(user.getUsername()) != null) {
            return;
        }

        users.add(user);
        saveUserData();
    }

    public User[] getAllStudents() {
        ArrayList<User> students = new ArrayList<>();
        for (User user : users) {
            if (user.getPermissionLevel() == PermissionLevel.STUDENT) {
                students.add(user);
            }
        }
        return students.toArray(new User[0]);
    }

    public User getUser(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }

        return null;
    }

    public User getUser(int id) {
        for (User user : users) {
            if (user.getID() == id) {
                return user;
            }
        }

        return null;
    }

    public boolean removeUser(int id) {
        User user = getUser(id);

        if (user == null) {
            return false;
        }

        users.remove(user);

        // remove the student's attempts from all tests
        for (Test test : tests) {
            ArrayList<TestRecord> results = test.getResults();

            results.removeIf(record -> record.getUserId() == id);

            test.setResults(results);
        }

        saveUserData();
        saveTestData();

        return true;
    }

    public ArrayList<User> getUsers() {
        return new ArrayList<>(users);
    }

    // Test management
    public void addTest(Test test) {
        if (test == null || getTest(test.getId()) != null) {
            return;
        }

        tests.add(test);
        saveTestData();
    }

    public Test getTest(String name) {
        for (Test test : tests) {
            if (test.getName().equals(name)) {
                return test;
            }
        }

        return null;
    }

    public Test getTest(int id) {
        for (Test test : tests) {
            if (test.getId() == id) {
                return test;
            }
        }

        return null;
    }

    public boolean removeTest(int id) {
        Test test = getTest(id);

        if (test == null) {
            return false;
        }

        tests.remove(test);

        // remove test from student histories
        for (User user : users) {
            user.removeTestTaken(id);
        }

        saveUserData();
        saveTestData();

        return true;
    }

    public ArrayList<Test> getTests() {
        return new ArrayList<>(tests);
    }

    // Test record management
    public void addTestRecord(TestRecord record) {
        if (record == null) {
            return;
        }

        Test test = getTest(record.getTestId());

        if (test == null) {
            return;
        }

        User user = getUser(record.getUserId());

        if (user == null) {
            return;
        }
        // checking if user has taken test
        TestRecord existingRecord = null;
        ArrayList<TestRecord> arrayList = test.getResults();
        for (TestRecord rc : arrayList) {
            if (rc.getTestId() == record.getTestId()) {
                existingRecord = rc;
            }
        }
        
        if (existingRecord != null) {
            // get rid of the old record if it's found
            arrayList.remove(existingRecord);
            test.setResults(arrayList);
        }
        else {
            // if no old record is found, log the test in the student's list of testIDs
            user.addTestTaken(record.getTestId());
        }
        
        test.addResult(record);
        System.out.println(user.toString());

        saveUserData();
        saveTestData();
    }

    public ArrayList<TestRecord> getCompletedTests(int userId) {
        ArrayList<TestRecord> completed = new ArrayList<>();

        for (Test test : tests) {
            for (TestRecord record : test.getResults()) {
                if (record.getUserId() == userId) {
                    completed.add(record);
                }
            }
        }

        return completed;
    }

    // File importing
    private void importUsers() {
        try {
            users = DataFile.loadUsers();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load users.", e);
        }
    }

    private void importTests() {
        try {
            tests = DataFile.loadTests();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load tests.", e);
        }
    }

    // File exporting
    public void saveUserData() {
        if (isUsingPlaceholders) {
            return;
        }

        try {
            DataFile.saveUsers(users);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save users.", e);
        }
    }

    public void saveTestData() {
        if (isUsingPlaceholders) {
            return;
        }

        try {
            DataFile.saveTests(tests);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save tests.", e);
        }
    }
}
