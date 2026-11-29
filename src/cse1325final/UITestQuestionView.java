package cse1325final;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;


public class UITestQuestionView extends JDialog {
	
	private static final String[] LIST_COLUMNS = {"ID","Question", "Answer", "Choice Count"};
	private static final float[] LIST_COLUMN_WIDTH_RATIOS = {0.1f,0.5f,0.3f,0.1f};
	
	private Test linkedTest; // do not directly modify!
	private UIList list;
	
	private JButton editButton;
	
	public UITestQuestionView(JFrame parent, Test test) {
		super();
		this.setSize(550, 520);
        this.setLocationRelativeTo(parent);
 		JPanel content = new JPanel(new BorderLayout(10,10));
 		content.setBorder(new EmptyBorder(10, 20, 10, 20));
 		this.setContentPane(content);
 		BoxLayout layout = new BoxLayout(this.getContentPane(), BoxLayout.Y_AXIS);
        
        list = new UIList();
        add(list);
        this.setLinkedTest(test);
        this.populateActions();
        
        this.list.bindMouseAdapter(new MouseAdapter() {
			public void mousePressed(MouseEvent event) {
				int getSelectedRow = list.getSelectedRow();
//				if (event.getClickCount() == 1) ;
				if (event.getClickCount() == 2) editSelected();
			}
		});
        
	}
	// actions
	public void editSelected() {
		int selectedIndex = list.getSelectedRow();
		TestQuestion question = this.linkedTest.getQuestion(selectedIndex);
		openQuestion(question,selectedIndex);
	}
	
	// ui setup
	public void populateActions() {
		if (list == null) return;
		this.makeEditButton();
	}
	
	public void populateQuestions() { //"ID","Question", "Answer", "Choice Count"
		list.setColumns(LIST_COLUMNS);
		int i = 0;
		for (TestQuestion question : linkedTest.getQuestions()) {
			String answer = "#" + question.getAnswer().toString();
			if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
				answer = "\""+question.getOption(question.getAnswer()).strip()+"\"";
				// the string concat just adds bookending quotes
			}
			String count = question.getOptionCount().toString();
			if (count.equals("0")) {
				count = "#";
			}
			
			Object[] data = {
					i++,
					question.getQuestion(),
					answer,
					count
					};
			list.addRow(data);
		}
		list.setColumnWidths(LIST_COLUMN_WIDTH_RATIOS);
	}
	
	public void addToListButtons(Component comp) {
		list.getActionPanel().add(comp);
	}
	
	public void makeEditButton() {
		editButton = new JButton("Edit");
		addToListButtons(editButton);
		editButton.addActionListener(e -> editSelected());
	}
	
	// setgets
	
	public Test getLinkedTest(Test test) {
		return this.linkedTest;
	}
	
	public void setLinkedTest(Test test) {
		this.linkedTest = test;
		this.list.setTitle(test.getName());
		this.populateQuestions();
	}
	
	
	
	// state control
	
	public void openQuestion(TestQuestion question, int selectedIndex) {
		UIQuestionEdit editor = new UIQuestionEdit(this, question, selectedIndex);
		editor.setVisible(true);
		this.populateQuestions();
		return;
	}
	
	public void open() { // just an abstraction or setvisible for now
		//TODO migrate UITestMenu to this more modular system
		// but now i can put any code necesarry for closing here
		this.setVisible(true);
	}
	
	public void close() {
		this.dispose();
	}
	
	

}
