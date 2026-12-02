package cse1325final;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import cse1325final.Backend.InvalidPermissionsException;
import cse1325final.Backend.InvalidTestException;

public class Frontend {

    private enum MainMenuStates {
        TESTS, SCORES, EDU_GRADEBOOK,
    }

    private static final String[] TEST_COLUMNS = { "Test Name", "Author", "Question #" };
    private static final float[] TEST_COLUMN_WIDTH_RATIO = { 0.5f, 0.3f, 0.2f };
    private static final String[] SCORE_COLUMNS = { "Test Name", "Score" };
    private static final float[] SCORE_COLUMN_WIDTH_RATIO = { 0.35f, 1 - 0.35f };
    private static JFrame frame;
    private static JMenuBar menuBar;
    public static Backend backend;

    private static JPanel navbarPanel = new UIFlowPanel();
    private static JPanel actionPanel = new UIFlowPanel();

    private static JLabel loginStatus;
    private static UIList list;

    private static JButton deleteButton;
    private static JButton editButton;
    private static JButton createButton;
    private static JMenuItem authButton;
    private static JComboBox<User> studentComboBox;

    private static ArrayList<Test> listedTests;
    private static MainMenuStates state;

    private static ButtonGroup navTab = new ButtonGroup();
    private static JToggleButton testsMenuButton;
    private static JToggleButton scoresMenuButton;
    private static JToggleButton eduGradebookButton;

    public static void main(String[] args) {
        System.out.println("Intializing"); // makin' sure this method even runs before any real code is written, ->
        // -> reloaded the project freshly cloned into a new workspace, $git diff shows
        // no differences so i think we're good
        backend = new Backend();

        frame = makeMainFrame();
        menuBar = makeMenuBar();
        frame.setJMenuBar(menuBar);

        // SETUP, probably move to a new block if we don't end up needing to keep these
        // variables around
        // UI elements

        // navbar setup, state controllers are toggle buttons that

        testsMenuButton = makeStateController(MainMenuStates.TESTS, "View Tests");
        scoresMenuButton = makeStateController(MainMenuStates.SCORES, "Your Scores");
        scoresMenuButton.setEnabled(false);
        eduGradebookButton = makeStateController(MainMenuStates.EDU_GRADEBOOK, "Gradebook");
        eduGradebookButton.setVisible(false);

        // log-in buttons
        actionPanel = new UIFlowPanel();
        makeLowerActionPanelButtons(actionPanel, false);
        // current login status
        loginStatus = new JLabel("Logged out");
        actionPanel.add(loginStatus);

        // the list that holds tests and scores dynamically
        list = new UIList("", TEST_COLUMNS);
        list.bindMouseAdapter(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                int getSelectedRow = list.getSelectedRow();
                if (event.getClickCount() == 1) {
                    onSelected(getSelectedRow);
                }
                if (event.getClickCount() == 2) {
                    onConfirmed(getSelectedRow);
                }
            }
        });

        frame.add(navbarPanel, BorderLayout.PAGE_START);
        frame.add(list, BorderLayout.CENTER);
        frame.add(actionPanel, BorderLayout.PAGE_END);
        setState(MainMenuStates.TESTS);

        testsMenuButton.setSelected(true);
        frame.setVisible(true);

    }

    public static void onSelected(int index) { // for single clicks
        if (!Backend.isLoggedIn() || index < 0 || listedTests == null || index >= listedTests.size()) {
            return;
        }
        switch (state) {
        case TESTS:
            Test selected = listedTests.get(index);
            User user = Backend.getCurrentUser();
            if (user == null) {
                return;
            }
            boolean hasOwnership = Backend.getOwnership(selected);
            if (editButton != null) {
                editButton.setEnabled(hasOwnership);
            }
            if (deleteButton != null) {
                deleteButton.setEnabled(hasOwnership);
            }
            break;

        default:
            if (editButton != null) {
                editButton.setEnabled(false);
            }
            break;
        }

    }

    public static void onConfirmed(int index) {
        // for double clicks/ok button
        if (!Backend.isLoggedIn()) {
            return;
        }
        User user = Backend.getCurrentUser();
        if (user == null) {
            return;
        }
        PermissionLevel permission = user.getPermissionLevel();
        switch (state) {
        case TESTS:
            Test selected = listedTests.get(index);
            boolean hasOwnership = selected.getAuthorId() == user.getID();
            if (permission == PermissionLevel.EDUCATOR) {
                if (hasOwnership) {
                    openTestEditor(selected);
                }
                break;
            }

            openTest(selected);
            break;

        default:
            break;
        }

        return;
    }

    /**
     * updates ui elements based on the current user or the current LACK of user
     */
    public static void updateAvailability() {
        boolean isLoggedIn = Backend.isLoggedIn();
        list.setEnabled(isLoggedIn);

    }

    public static void populateTests() {
        ArrayList<Test> tests = Backend.getAvailableTests();
        listedTests = tests;
        list.setColumns(TEST_COLUMNS);
        list.setColumnWidths(TEST_COLUMN_WIDTH_RATIO);
        for (Test test : tests) {
            String authorName = Backend.getAuthorName(test.getAuthorId());
            Integer questionCount = test.getQuestions().size();
            Object[] data = { test.getName(), authorName, questionCount.toString() };
            list.addRow(data);
        }
        updateAvailability();
    }

    public static void populateScore() {
        if (Backend.getCurrentUser() == null) {
            return;
        }
//		System.out.println(backend.getCurrentUser().toString());
        User user = Backend.getCurrentUser();
        populateScore(user);

    }

    public static void populateScore(User user) {
        if (user == null) {
            return;
        }
        boolean gradebookMode = state == MainMenuStates.EDU_GRADEBOOK;
        ArrayList<Integer> recordIds = user.getTestsTaken();
        ArrayList<Test> testsTaken = new ArrayList<>();
        for (Integer id : recordIds) {
            Test fetchedTest = Backend.getTest(id);
            testsTaken.add(fetchedTest);
        }
        list.setColumns(SCORE_COLUMNS);
        list.setColumnWidths(SCORE_COLUMN_WIDTH_RATIO);
        for (Test test : testsTaken) {
            boolean doesUserOwnTest = test.getAuthorId() == Backend.getCurrentUser().getID();
            boolean isStudent = backend.getCurrentUser().getPermissionLevel().equals(PermissionLevel.STUDENT);
            if (!doesUserOwnTest && !isStudent) {
                continue;
            }
            TestRecord crecord = Backend.getRecord(test, user.getID());
            double formattedScore = floor(crecord.getScore() * 10000) / 100;
            Object[] data = { test.getName(), formattedScore };
            list.addRow(data);
        }
    }

    public static void populateStudentComboBox() {
        if (studentComboBox == null) {
            return;
        }
        studentComboBox.removeAllItems();
        User[] students = Backend.getAllStudents();
        for (User student : students) {
            studentComboBox.addItem(student);
        }
    }

    public static double floor(double x) {
        int truncated = (int) x;
        // if x is negative and had a decimal part, subtract 1
        if (x < 0 && x != truncated) {
            return truncated - 1;
        }
        return truncated;
    }

    // submenus

    public static UIQuestionPopup openTest(Test test) {
        if (!Backend.isLoggedIn()) {
            return null;
        }
        UIQuestionPopup testing = new UIQuestionPopup(frame, test);
        testing.setVisible(true);
        return testing;
    }

    private static UITestQuestionView openTestEditor(Test test) {
        if (!Backend.isLoggedIn()) {
            return null;
        }
        UITestQuestionView tqv = new UITestQuestionView(frame, test);
        tqv.setVisible(true);
        populateTests();
        return tqv;
    }

    // debug

    public static UIQuestionPopup openDebugTestMenu() {
        if (!Backend.isLoggedIn()) {
            return null;
        }
        UIQuestionPopup testing = new UIQuestionPopup(frame, Backend.getAvailableTests().get(0));
        testing.setVisible(true);
        return testing;
    }

    public static UITestQuestionView openDebugEditor() {
        if (!Backend.isLoggedIn()) {
            debugTeacherLogin();
        }
        return openTestEditor(Backend.getTest(1));
    }

    public static void debugTeacherLogin() {
        backend.login("teacher", "teacher");
    }

    private static JFrame makeMainFrame() {
        // internal helper for readability
        // very boilerplate

        // using border layout so we can have sometihng like the following

        // file | other | menu | options (JMenubar)
        // ---------- page selector(PAGE_START, FlowLayout) --------
        // LIST_(Center)_______________
        // |list element |
        // |list element |
        // |list element |
        // |list element |
        // ----------------------------
        // action bar (PAGE_END, FlowLayout) account stuff, close, select
        // ---------------------------------------------------------

        JFrame frame = new JFrame("Testing Software");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(660, 780);
        frame.setMinimumSize(new Dimension(550, 650));

        // learned you have to do a workaround to give the content a margin between it
        // and the border of the app
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(new EmptyBorder(10, 20, 10, 20));
        frame.setLayout(new BorderLayout(10, 10));
        frame.setContentPane(content);

        return frame;
    }

    private static JMenuBar makeMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem ae;
        ae = new JMenuItem("Exit");
        fileMenu.add(ae);

        ae.addActionListener(e -> frame.dispose());

        menuBar.add(fileMenu);

        return menuBar;
    }

    public static void makeEducatorComponents() {
        makeEditButton();
        makeDeleteButton();
        makeCreateButton();
        makeAuthEditorButton();
        makeStudentComboBox();
        eduGradebookButton.setVisible(true);
    }

    public static void deleteEducatorComponents() {
        clearButtons();
        eduGradebookButton.setVisible(false);
    }

    private static JToggleButton makeStateController(MainMenuStates associatedState, String text) {
        JToggleButton button = new JToggleButton(text);
        button.addActionListener(e -> setState(associatedState));
        navTab.add(button);
        navbarPanel.add(button);
        return button;
    }

    private static void editAuth() {
        String current = Backend.getAuthCode();
        if (current == null) {
            current = "N/A";
        }
        UITextInput dialog = new UITextInput(frame, "Change Authcode",
                "Enter the new Authcode (Currently '" + current + "'):");
        String code = dialog.showDialog();
        if (code == null) {
            return;
        }
        try {
            Backend.setAuthCode(code);
        } catch (IOException e) {

            e.printStackTrace();
        }

    }

    private static void makeStudentComboBox() {
        if (studentComboBox != null) {
            return;
        }
        studentComboBox = new JComboBox<>();
        studentComboBox.setVisible(false);
        list.getActionPanel().add(studentComboBox);
        studentComboBox.addActionListener(e -> {
            User selected = (User) studentComboBox.getSelectedItem();
            populateScore(selected);
        });
    }

    private static void makeAuthEditorButton() {
        authButton = new JMenuItem("Set Authentication Code");
        menuBar.getMenu(0).add(authButton);
        authButton.addActionListener(e -> {
            editAuth();
        });
    }

    private static void makeEditButton() {
        editButton = new JButton("Edit Test");
        list.getActionPanel().add(editButton);
        editButton.addActionListener(e -> {
            if (list.getSelectionStatus()) {
                onConfirmed(list.getSelectedRow());
            }
        });
    }

    private static void makeCreateButton() {
        if (createButton != null) {
            return;
        }
        createButton = new JButton("Create Test");
        list.getActionPanel().add(createButton);
        createButton.addActionListener(e -> {
            if (Backend.getCurrentUser().getPermissionLevel() == PermissionLevel.STUDENT) {
                return;
            }
            try {
                UITextInput dialog = new UITextInput(frame, "New Test", "Enter a name for the test:");
                String testName = dialog.showDialog();
                if (testName != null) {
                    Backend.createTest(testName);
                    populateTests();
                }
            } catch (InvalidPermissionsException | InvalidTestException e1) {

                e1.printStackTrace();
            }
        });

    }

    private static void makeDeleteButton() {
        if (deleteButton != null) {
            return;
        }
        deleteButton = new JButton("Delete Test");
        list.getActionPanel().add(deleteButton);
        deleteButton.addActionListener(e -> {
            if (!list.getSelectionStatus() || state != MainMenuStates.TESTS) {
                return;
            }
            int selectedRow = list.getSelectedRow();
            if (selectedRow < 0 || selectedRow >= listedTests.size()) {
                return;
            }
            Test selected = listedTests.get(selectedRow);
            try {
                Backend.deleteTest(selected);
                populateTests();
            } catch (InvalidPermissionsException | InvalidTestException e1) {
                e1.printStackTrace();
            }
        });
    }

    private static void clearButtons() {
        list.getActionPanel().removeAll();
        editButton = null;
        createButton = null;
        deleteButton = null;
        studentComboBox = null;
        if (authButton != null) {
            menuBar.getMenu(0).remove(authButton);
        }
        authButton = null;
    }

    private static void openLogin() {
        new UILoginRegister(frame, false);
    }

    private static void logout() {
        Backend.logout();
        loginStatus.setText("Logged out");
        scoresMenuButton.setVisible(true);
        scoresMenuButton.setEnabled(false);
        deleteEducatorComponents();
        setState(MainMenuStates.TESTS);
    }

    private static void openRegistry() {
        new UILoginRegister(frame, true);
    }

    private static void makeLowerActionPanelButtons(JPanel container, boolean debug) {
//		JButton temp_openTestMenu = new JButton("Testing Menu");
        JButton openLoginButton = new JButton("Login");
        JButton openRegButton = new JButton("Register");
        JButton logoutButton = new JButton("Logout");

        openLoginButton.addActionListener(e -> {
            openLogin();
            openLoginButton.setVisible(!Backend.isLoggedIn());
            openRegButton.setVisible(!Backend.isLoggedIn());
            logoutButton.setVisible(Backend.isLoggedIn());
        });
        openRegButton.addActionListener(e -> openRegistry());
        logoutButton.addActionListener(e -> {
            logout();
            openLoginButton.setVisible(!Backend.isLoggedIn());
            openRegButton.setVisible(!Backend.isLoggedIn());
            logoutButton.setVisible(Backend.isLoggedIn());
        });

        container.add(openLoginButton);
        container.add(openRegButton);
        container.add(logoutButton);
        logoutButton.setVisible(false);

        if (debug) {
            // debug button
            JButton debugButton = new JButton("Debug!");
            debugButton.setToolTipText("if this is in the finished program something is wrong");
            debugButton.addActionListener(e -> openDebugEditor());
            container.add(debugButton);
        }

    }

    public static void makeLowerActionPanelButtons(JPanel container) {
        makeLowerActionPanelButtons(container, false);
    }

    public static void onLogin() {
        User user = Backend.getCurrentUser();
        if (user == null) {
            return;
        }
        loginStatus.setText("Welcome, " + user.getFullName() + "!");
        if (user.getPermissionLevel() == PermissionLevel.EDUCATOR) {
            scoresMenuButton.setVisible(false);
            makeEducatorComponents();
        } else {
            scoresMenuButton.setVisible(true);
            scoresMenuButton.setEnabled(true);
        }
        updateAvailability();
    }

    public static ArrayList<Test> getListedTests() {
        return listedTests;
    }

    public static void setState(MainMenuStates aState) {
        if (state != null) {
            exitState(state);
        }
        state = aState;
        String newTitle = switch (state) {
        case TESTS: {
            if (editButton != null) {
                editButton.setVisible(true);
            }
            if (deleteButton != null) {
                deleteButton.setVisible(true);
            }
            if (createButton != null) {
                createButton.setVisible(true);
            }
            populateTests();
            yield "Available Tests";
        }
        case SCORES: {
            if (editButton != null) {
                editButton.setVisible(false);
            }
            if (deleteButton != null) {
                deleteButton.setVisible(false);
            }
            if (createButton != null) {
                createButton.setVisible(false);
            }
            populateScore();
            yield "Your scores";
        }
        case EDU_GRADEBOOK: {
            if (editButton != null) {
                editButton.setVisible(false);
            }
            if (deleteButton != null) {
                deleteButton.setVisible(false);
            }
            if (createButton != null) {
                createButton.setVisible(false);
            }
            if (studentComboBox != null) {
                studentComboBox.setVisible(true);
            }
            list.setColumns(SCORE_COLUMNS);
            list.setColumnWidths(SCORE_COLUMN_WIDTH_RATIO);
            populateStudentComboBox();
            yield "Gradebook";
        }
        default: {
            yield "";
        }
        };
        list.getActionPanel().revalidate();
        list.getActionPanel().repaint();
        frame.revalidate();
        frame.repaint();
        list.setTitle(newTitle);
    }

    private static void exitState(MainMenuStates aState) {
        switch (aState) {
        case TESTS: {
            break;
        }
        case SCORES: {

            break;
        }
        case EDU_GRADEBOOK: {
            if (studentComboBox != null) {
                studentComboBox.setVisible(false);
            }
            break;
        }
        default: {
            break;
        }
        }

    }

}