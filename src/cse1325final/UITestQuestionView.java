package cse1325final;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class UITestQuestionView extends JDialog {

    private static final String[] LIST_COLUMNS = { "ID", "Question", "Answer", "Choice Count" };
    private static final float[] LIST_COLUMN_WIDTH_RATIOS = { 0.1f, 0.5f, 0.3f, 0.1f };

    private Test linkedTest; // do not directly modify!
    private UIList list;

    private JButton editButton;
    private JButton addQButton;
    private JButton removeQButton;
    private JButton confirmButton;

    public UITestQuestionView(JFrame parent, Test test) {
        super(parent, "", true);
        this.setSize(550, 520);
        this.setLocationRelativeTo(parent);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(new EmptyBorder(10, 20, 10, 20));
        this.setContentPane(content);
// 		BoxLayout layout = new BoxLayout(this.getContentPane(), BoxLayout.Y_AXIS);

        list = new UIList();
        add(list);
        this.setLinkedTest(test);
        this.populateActions();

        this.list.bindMouseAdapter(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (event.getClickCount() == 1) {
                    onSelected();
                }
                if (event.getClickCount() == 2) {
                    editSelected();
                }
            }
        });

    }
    // actions

    public void onSelected() {
        updateButtonStatus();
    }

    public void editSelected() {
        if (!list.getSelectionStatus()) {
            return;
        }
        int selectedIndex = list.getSelectedRow();
        if (selectedIndex < 0 || selectedIndex >= linkedTest.getQuestions().size()) {
            return;
        }
        TestQuestion question = this.getLinkedTest().getQuestion(selectedIndex);
        openQuestion(question, selectedIndex);
    }

    public void addQuestion() {
        TestQuestion question = new TestQuestion("New question", QuestionType.MULTIPLE_CHOICE, 0);
        this.getLinkedTest().addQuestion(question);
        this.populateQuestions();
    }

    public void removeQuestion() {
        if (!list.getSelectionStatus()) {
            return;
        }
        int selectedIndex = list.getSelectedRow();
        if (selectedIndex < 0 || selectedIndex >= linkedTest.getQuestions().size()) {
            return;
        }
        this.getLinkedTest().removeQuestion(selectedIndex);
        this.populateQuestions();
    }

    public void updateButtonStatus() {
        if (editButton == null || addQButton == null || removeQButton == null) {
            return;
        }
        boolean isAnySelected = list.getSelectionStatus();
        this.editButton.setEnabled(isAnySelected);
        this.addQButton.setEnabled(true);
        this.removeQButton.setEnabled(isAnySelected);
    }

    // ui setup
    public void populateActions() {
        if (list == null) {
            return;
        }
        this.makeAddQButton();
        this.makeRemoveQButton();
        this.makeEditButton();
        this.makeConfirmButton();
    }

    public void populateQuestions() { // "ID","Question", "Answer", "Choice Count"
        list.setColumns(LIST_COLUMNS);
        int i = 0;
        for (TestQuestion question : this.getLinkedTest().getQuestions()) {
            String answer = "#" + (question.getAnswer() != null ? question.getAnswer().toString() : "N/A");
            if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
                Integer ansIdx = question.getAnswer();
                String txt = (ansIdx != null && ansIdx >= 0 && ansIdx < question.getOptionCount())
                        ? question.getOption(ansIdx)
                        : null;
                if (txt == null) {
                    txt = "N/A";
                }
                answer = "\"" + txt.strip() + "\"";
            }
            String count = question.getOptionCount().toString();
            if (count.equals("0")) {
                count = "#";
            }

            Object[] data = { i++, question.getQuestion(), answer, count };
            list.addRow(data);
        }
        list.setColumnWidths(LIST_COLUMN_WIDTH_RATIOS);
    }

    public void addToListButtons(Component comp) {
        list.getActionPanel().add(comp);
    }

    public void makeConfirmButton() {
        confirmButton = new JButton("Confirm");
        addToListButtons(confirmButton);
        confirmButton.addActionListener(e -> {
            close();
        });
    }

    public void makeAddQButton() {
        addQButton = new JButton("Add");
        addToListButtons(addQButton);
        addQButton.addActionListener(e -> {
            addQuestion();
        });

    }

    public void makeRemoveQButton() {
        removeQButton = new JButton("Remove");
        addToListButtons(removeQButton);
        removeQButton.addActionListener(e -> {
            removeQuestion();
        });

    }

    public void makeEditButton() {
        editButton = new JButton("Edit");
        addToListButtons(editButton);
        editButton.addActionListener(e -> {
            if (!list.getSelectionStatus()) {
                return;
            }
            editSelected();
        });
    }

    // setgets

    public Test getLinkedTest() {
        return this.linkedTest;
    }

    public void setLinkedTest(Test test) {
        this.linkedTest = test;
        if (test != null) {
            this.list.setTitle(test.getName());
            this.populateQuestions();
        }
    }

    // state control

    public void openQuestion(TestQuestion question, int selectedIndex) {
        UIQuestionEdit editor = new UIQuestionEdit(this, question, selectedIndex);
        editor.setVisible(true);
        this.populateQuestions();
        return;
    }

    public void open() { // just an abstraction or setvisible for now
        // but now i can put any code necesarry for closing here
        this.setVisible(true);
    }

    public void close() {
        this.dispose();
    }

}
