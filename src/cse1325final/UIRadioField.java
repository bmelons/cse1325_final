package cse1325final;

import java.awt.event.ActionListener;

import javax.swing.JRadioButton;
import javax.swing.JTextField;

public class UIRadioField extends UIFlowPanel {

    private JRadioButton button;
    private JTextField textField;
    private Integer index;

    public UIRadioField(String text, Integer index) {
        super();
        this.index = index;
        this.button = new JRadioButton();
        this.textField = new JTextField(text, 10);
        add(this.button);
        add(this.textField);
    }

    public UIRadioField(Integer index) {
        this("", index);
    }

    public void setText(String text) {
        textField.setText(text);
    }

    public String getText() {
        return textField.getText();
    }

    public void addActionListener(ActionListener l) {
        button.addActionListener(l);
    }

    public JRadioButton getButton() {
        return this.button;
    }

    public void setSelected(boolean isSelected) {
        this.getButton().setSelected(isSelected);
    }

    public Integer getIndex() {
        return this.index;
    }

}
