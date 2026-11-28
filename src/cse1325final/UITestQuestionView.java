package cse1325final;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.border.LineBorder;

public class UITestQuestionView extends JDialog {
	
	private Test linkedTest; // do not directly modify!
	private UIList list;
	
	private JButton editButton;
	
	public UITestQuestionView(JFrame parent, Test test) {
		super();
		this.setSize(450, 320);
        this.setLocationRelativeTo(parent);
        this.setLayout(new BorderLayout(10, 10));
        
        list = new UIList();
        this.setLinkedTest(test);
        this.populateActions();
	}
	// actions
	public void editSelected() {
		int selectedIndex = list.getSelectedRow();
		
	}
	
	// ui setup
	public void populateActions() {
		if (list == null) return;
		this.makeEditButton();
	}
	
	
	
	public void addToListButtons(Component comp) {
		list.getActionPanel().add(comp);
	}
	
	public void makeEditButton() {
		editButton = new JButton("Edit");
		addToListButtons(editButton);
		
	}
	// setgets
	
	public Test getLinkedTest(Test test) {
		return this.linkedTest;
	}
	
	public void setLinkedTest(Test test) {
		this.linkedTest = test;
		this.list.setTitle(test.getName());
	}
	
	// state control
	
	public void open() { // just an abstraction or setvisible for now
		//TODO migrate UITestMenu to this more modular system
		// but now i can put any code necesarry for closing here
		this.setVisible(true);
	}
	
	public void close() {
		this.dispose();
	}
	
	

}
