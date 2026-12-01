package cse1325final;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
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
    @SuppressWarnings("unchecked")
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
    @SuppressWarnings("unchecked")
    public static ArrayList<Test> loadTests() throws IOException, ClassNotFoundException {
        File file = new File(TEST_FILE);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Test>) in.readObject();
        }
    }

    public static String getAuthCode() throws IOException {
        Properties properties = new Properties();
        File file = new File("auth.txt");

        if (!file.exists()) {
            setAuthCode("1234");
        }

        try (FileInputStream input = new FileInputStream("auth.txt")) {
            properties.load(input);
        }

        String code = properties.getProperty("EDUCATOR_AUTH_CODE");

        if (code == null || code.trim().isEmpty()) {
            throw new IOException("Missing authorization code for key EDUCATOR_AUTH_CODE");
        }

        return code.trim();
    }

    public static void setAuthCode(String code) throws IOException {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Authorization code cannot be null or empty");
        }

        Properties properties = new Properties();
        File file = new File("auth.txt");

        properties.setProperty("EDUCATOR_AUTH_CODE", code.trim());

        try (FileOutputStream output = new FileOutputStream(file)) {
            properties.store(output, "Authorization Configuration");
        }
    }
}
