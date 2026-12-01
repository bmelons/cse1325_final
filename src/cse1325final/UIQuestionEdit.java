package cse1325final;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridBagLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class UIQuestionEdit extends JDialog {
    private TestQuestion linkedQuestion;
    private TestQuestion backupQuestion;

    private JTextField questionField;
    private JPanel centerPanel;
    private CardLayout cardLayout;

    // Type selection
    private UIFlowPanel typePanel;
    private ButtonGroup typeGroup;
    private JRadioButton mcTypeButton;
    private JRadioButton numTypeButton;

    // Multiple choice components
    private JPanel mcPanel;
    private ButtonGroup buttonGroup;
    private ArrayList<UIRadioField> fields;
    private UIFlowPanel mcControls;

    // Number input components
    private JPanel numPanel;
    private JTextField numberField;

    // Bottom navigation components
    private JButton cancelButton;
    private JButton confirmButton;

    private UIRadioField selectedField;

    public UIQuestionEdit(JDialog parent, TestQuestion question, int index) {
        super(parent, "", true);

        this.setSize(650, 420);
        this.setMinimumSize(getSize());
        this.setResizable(false);
        this.setLayout(new BorderLayout(10, 10));
        this.fields = new ArrayList<>();
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cancel();
            }
        });

        // 1. TOP: question text
        this.questionField = new JTextField(20);
        this.questionField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15),
                this.questionField.getBorder()));
        this.add(questionField, BorderLayout.NORTH);

        // 2. MIDDLE: cardLayout swaps between the two question types
        this.cardLayout = new CardLayout();
        this.centerPanel = new JPanel(cardLayout);
        this.centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        // Card A: Multiple Choice
        this.mcPanel = new JPanel();
        this.mcPanel.setLayout(new BoxLayout(mcPanel, BoxLayout.Y_AXIS));
        this.buttonGroup = new ButtonGroup();

        // Card B: Number Input
        this.numPanel = new JPanel(new GridBagLayout());
        this.numberField = new JTextField(10);
        this.numPanel.add(new JLabel("Answer: "));
        this.numPanel.add(numberField);

        this.centerPanel.add(mcPanel, "MULTIPLE_CHOICE");
        this.centerPanel.add(numPanel, "NUMBER");
        add(this.centerPanel, BorderLayout.CENTER);

        // 3. BOTTOM: Cancel | Type Selector | Save Changes
        JPanel bottomPanel = new UIFlowPanel();
        this.typePanel = new UIFlowPanel();

        this.cancelButton = new JButton("Cancel");
        this.cancelButton.addActionListener(e -> this.cancel());

        this.typeGroup = new ButtonGroup();
        this.mcTypeButton = makeStateController(QuestionType.MULTIPLE_CHOICE, "Multiple Choice");
        this.numTypeButton = makeStateController(QuestionType.NUMBER, "Number Entry");
        makeMCQuestionControls();

        this.confirmButton = new JButton("Save Changes");
        this.confirmButton.addActionListener(e -> this.confirm());

        bottomPanel.add(cancelButton);
        bottomPanel.add(typePanel);
        bottomPanel.add(confirmButton);
        add(bottomPanel, BorderLayout.SOUTH);

        this.numberField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onNumberChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onNumberChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onNumberChanged();
            }
        });
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cancel();
            }
        });

        // initialize question state only after all UI components and listeners are
        // ready
        this.setLinkedQuestion(question);
        this.setLocationRelativeTo(parent);
    }

    private void update() {
        final TestQuestion question = this.getLinkedQuestion();
        if (question == null) {
            return;
        }

        this.clearQuestion();
        this.questionField.setText(question.getQuestion());

        QuestionType currentType = question.getQuestionType();
        this.showQuestionType(currentType);

        if (currentType == QuestionType.MULTIPLE_CHOICE) {
            this.mcTypeButton.setSelected(true);
        } else {
            this.numTypeButton.setSelected(true);
        }

        // Set current/default answer from the record
        Integer savedAnswer = question.getAnswer();
        if (currentType == QuestionType.MULTIPLE_CHOICE) {
            if (question.getOptions() != null) {
                for (int i = 0; i < question.getOptions().size(); i++) {
                    String option = question.getOptions().get(i);
                    UIRadioField radio = this.addChoice(option);
                    if (savedAnswer != null && savedAnswer == i) {
                        radio.setSelected(true);
                        this.setSelectedField(radio);
                    }
                }
            }
            updateNextMC();
        } else {
            this.numberField.setText(savedAnswer != null ? savedAnswer.toString() : "");
            onNumberChanged();
        }
        updateMCControls();

        this.mcPanel.revalidate();
        this.mcPanel.repaint();
    }

    private void updateMCControls() {
        this.mcControls.getComponent(0).setEnabled(this.getLinkedQuestion().getOptionCount() < 4);
        this.mcControls.getComponent(1).setEnabled(this.getLinkedQuestion().getOptionCount() > 1);
    }

    public void showQuestionType(QuestionType type) {
        if (type == QuestionType.MULTIPLE_CHOICE) {
            cardLayout.show(centerPanel, "MULTIPLE_CHOICE");
        } else {
            cardLayout.show(centerPanel, "NUMBER");
        }
    }

    private void onNumberChanged() {
        if (this.getLinkedQuestion() == null || this.getLinkedQuestion().getQuestionType() != QuestionType.NUMBER) {
            return;
        }
        String text = numberField.getText().trim();
        try {
            Integer.parseInt(text);
            confirmButton.setEnabled(true);
        } catch (NumberFormatException e) {
            confirmButton.setEnabled(false);
        }
    }

    private void clearQuestion() {
        this.setSelectedField(null);
        this.questionField.setText("");

        this.mcPanel.removeAll();
        this.mcPanel.add(mcControls);
        this.fields.clear();
        this.buttonGroup = new ButtonGroup();
        this.mcPanel.revalidate();
        this.mcPanel.repaint();

        this.numberField.setText("");
    }

    /**
     * makes a panel with add and remove buttons for multiple choice questions
     *
     * @return
     */
    private void makeMCQuestionControls() {
        UIFlowPanel panel = new UIFlowPanel();
        JButton add = new JButton("Add");
        JButton remove = new JButton("Remove");
        add.addActionListener(e -> addOption());
        remove.addActionListener(e -> removeOption());

        panel.add(add);
        panel.add(remove);
        this.mcControls = panel;
    }

    private JRadioButton makeStateController(QuestionType associatedType, String text) {
        JRadioButton button = new JRadioButton(text);
        if (this.getLinkedQuestion() != null) {
            button.setSelected(associatedType.equals(this.getLinkedQuestion().getQuestionType()));
        }

        button.addActionListener(e -> this.setType(associatedType));
        this.typeGroup.add(button);
        this.typePanel.add(button);
        return button;
    }

    private UIRadioField addChoice(String opt) {
        int index = this.buttonGroup.getButtonCount();
        UIRadioField radio = new UIRadioField(opt, index);
        radio.addActionListener(e -> this.setSelectedField(radio));
        this.buttonGroup.add(radio.getButton());
        this.mcPanel.add(radio);
        this.fields.add(radio);
        return radio;
    }

    public void setLinkedQuestion(TestQuestion question) {
        this.backupQuestion = new TestQuestion(question);
        this.linkedQuestion = question;
        this.update();
    }

    public void setType(QuestionType type) {
        if (this.getLinkedQuestion().getQuestionType() == type) {
            return;
        }
        this.getLinkedQuestion().setQuestion(this.questionField.getText());
        if (this.getLinkedQuestion().getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            this.saveFields();
        }
        this.getLinkedQuestion().setQuestionType(type);
        this.getLinkedQuestion().setAnswer(-1);
        if (type == QuestionType.MULTIPLE_CHOICE && this.getLinkedQuestion().getOptionCount() == 0) {
            this.getLinkedQuestion().addOption("");
        }
        this.showQuestionType(type);
        this.update();
    }

    public TestQuestion getLinkedQuestion() {
        return this.linkedQuestion;
    }

    public TestQuestion getBackup() {
        return this.backupQuestion;
    }

    public void updateNextMC() {
        if (this.getLinkedQuestion() == null
                || this.getLinkedQuestion().getQuestionType() != QuestionType.MULTIPLE_CHOICE || (confirmButton == null)) {
            return;
        }
        confirmButton.setEnabled(this.selectedField != null);
    }

    public void setSelectedField(UIRadioField field) {
        this.selectedField = field;
        updateNextMC();
    }

    public void restoreQuestion() {
        TestQuestion cur = this.getLinkedQuestion();
        TestQuestion bak = this.backupQuestion;
        cur.setAnswer(bak.getAnswer());
        cur.setOptions(bak.getOptions() != null ? new ArrayList<>(bak.getOptions()) : null);
        cur.setQuestion(bak.getQuestion());
        cur.setQuestionType(bak.getQuestionType());
    }

    public void exit() {
        this.dispose();
    }

    public void addOption() {
        if (selectedField != null) {
            getLinkedQuestion().setAnswer(selectedField.getIndex());
        }
        saveFields();
        getLinkedQuestion().addOption("");
        update();
    }

    public void removeOption() {
        int prevSelected = (selectedField != null) ? selectedField.getIndex() : -1;
        saveFields();
        getLinkedQuestion().popOption();
        int newCount = getLinkedQuestion().getOptionCount();
        getLinkedQuestion().setAnswer(prevSelected < newCount ? prevSelected : -1);
        update();
    }

    public void saveFields() {

        ArrayList<String> updatedOptions = new ArrayList<>();
        for (UIRadioField field : this.fields) {
            updatedOptions.add(field.getText());
        }
        this.getLinkedQuestion().setOptions(updatedOptions);
        this.getLinkedQuestion().setQuestion(questionField.getText());
    }

    public void apply() {
        TestQuestion question = this.getLinkedQuestion();
        if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE && selectedField != null) {
            question.setAnswer(selectedField.getIndex());
            saveFields();
        } else if (question.getQuestionType() == QuestionType.NUMBER) {
            question.setQuestion(this.questionField.getText());
            question.setAnswer(Integer.parseInt(numberField.getText().trim()));
        }
    }

    public void confirm() {
        this.apply();
        this.exit();
    }

    public void cancel() {
        this.restoreQuestion();
        this.exit();
    }
}