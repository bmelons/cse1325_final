package cse1325final;

import java.io.*;
import java.util.ArrayList;
import java.util.Properties;

public class DataFile {
    private static final String USER_FILE = "users.dat";
    private static final String TEST_FILE = "tests.dat";

    // save users to disk
    public static void saveUsers(ArrayList<User> users) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            out.writeObject(users);
        }
    }

    // load users from disk
    public static ArrayList<User> loadUsers() throws IOException, ClassNotFoundException {
        File file = new File(USER_FILE);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<User>) in.readObject();
        }
    }

    // save tests to disk
    public static void saveTests(ArrayList<Test> tests) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(TEST_FILE))) {
            out.writeObject(tests);
        }
    }

    // load tests from disk
    public static ArrayList<Test> loadTests() throws IOException, ClassNotFoundException {
        File file = new File(TEST_FILE);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Test>) in.readObject();
        }
    }

    // load authorization codes by key (e.g. a key of "ADMIN_AUTH_CODE")
    public static String getAuthCode(String key) throws IOException {
        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream("auth.txt")) {
            properties.load(input);
        }

        String code = properties.getProperty(key);

        if (code == null || code.trim().isEmpty()) {
            throw new IOException("Missing authorization code: " + key);
        }

        return code.trim();
    }
}
