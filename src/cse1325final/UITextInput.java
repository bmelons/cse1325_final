package cse1325final;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Frame;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class UITextInput extends JDialog {
    private JLabel promptLabel;
    private JTextField inputField;
    private JButton cancelButton;
    private JButton confirmButton;

    private String result;

    // overload constructors so it works from either a JFrame or another JDialog
    public UITextInput(Frame parent, String title, String prompt, String initialValue) {
        super(parent, title, true);
        initUI(parent, prompt, initialValue);
    }

    public UITextInput(Dialog parent, String title, String prompt, String initialValue) {
        super(parent, title, true);
        initUI(parent, prompt, initialValue);
    }

    public UITextInput(Frame parent, String title, String prompt) {
        this(parent, title, prompt, "");
    }

    public UITextInput(Dialog parent, String title, String prompt) {
        this(parent, title, prompt, "");
    }

    private void initUI(Component parent, String prompt, String initialValue) {
        this.result = null;

        this.setSize(400, 175);
        this.setMinimumSize(getSize());
        this.setResizable(false);
        this.setLayout(new BorderLayout(10, 10));

        // TOP: prompt label
        this.promptLabel = new JLabel(prompt);
        this.promptLabel.setBorder(BorderFactory.createEmptyBorder(15, 20, 0, 20));
        this.add(this.promptLabel, BorderLayout.NORTH);

        // CENTER: text input field
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));
        this.inputField = new JTextField(initialValue != null ? initialValue : "", 20);
        centerPanel.add(this.inputField, BorderLayout.CENTER);
        this.add(centerPanel, BorderLayout.CENTER);

        // BOTTOM: Cancel | Confirm
        JPanel bottomPanel = new UIFlowPanel();
        this.cancelButton = new JButton("Cancel");
        this.cancelButton.addActionListener(e -> this.cancel());

        this.confirmButton = new JButton("Confirm");
        this.confirmButton.addActionListener(e -> this.confirm());

        bottomPanel.add(this.cancelButton);
        bottomPanel.add(this.confirmButton);
        this.add(bottomPanel, BorderLayout.SOUTH);

        // Allow pressing Enter in the text field to submit
        this.getRootPane().setDefaultButton(this.confirmButton);

        // Disable Confirm if input is empty or whitespace-only
        this.inputField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onTextChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onTextChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onTextChanged();
            }
        });

        this.onTextChanged();
        this.setLocationRelativeTo(parent);
    }

    private void onTextChanged() {
        String text = this.inputField.getText().trim();
        this.confirmButton.setEnabled(!text.isEmpty());
    }

    public void confirm() {
        String text = this.inputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        this.result = text;
        this.dispose();
    }

    public void cancel() {
        this.result = null;
        this.dispose();
    }

    /**
     * opens and awaits input
     *
     * @return The input string, null if canceled/closed
     */
    public String showDialog() {
        this.inputField.selectAll();
        this.inputField.requestFocusInWindow();
        this.setVisible(true);
        return this.result;
    }
}