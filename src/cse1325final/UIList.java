package cse1325final;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

public class UIList extends JPanel {
    // like most ui prefix classes, extends a jcomponent so you can add this as a
    // child of something else

    // will be sure to document as this is developed,
    // we have *not* worked with JTables in class, so i need to make this class
    // workable by whoever ends up writing the pieces of frontend that use it

    private String title;
    private JLabel titleLabel;
    private String[] columns;
//	private boolean isEditing;
//	private String specifiedType;
//	private Object[] elements;
//	private String searchColumn;
    // private JTextField searchBar;
    private JTable table;
    private DefaultTableModel columnModel; // column manager
    private JPanel actionPanel;

    public UIList(String aTitle) {
        super();
        this.setLayout(new BorderLayout(3, 3));
        this.setBorder(new LineBorder(Color.LIGHT_GRAY, 2));

        this.columnModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Prevents editing on all cells
            }
        }; // empty columns
        this.table = new JTable(this.columnModel);

        this.title = (aTitle == null) ? "Unconfigured Table" : aTitle;
        this.titleLabel = new JLabel(this.title);

        // action panel
        this.actionPanel = new UIFlowPanel();
        this.actionPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

//		JButton selectButton = new JButton("Open");
//		selectButton.addActionListener(e -> onConfirmed());

        JScrollPane tableContainer = new JScrollPane(table);

        add(this.titleLabel, BorderLayout.PAGE_START);
        add(tableContainer, BorderLayout.CENTER);
        add(this.actionPanel, BorderLayout.PAGE_END);
    }

    public void bindMouseAdapter(MouseAdapter mouseAdapter) {
        this.table.addMouseListener(mouseAdapter);
    }

    /**
     * returns -1 if none are selected
     */
    public int getSelectedRow() {
        return this.table.getSelectedRow();
    }

    /**
     * checks whether or not is a row selected
     * 
     * @return true if a row is selected; false if a row is not selected
     */
    public boolean getSelectionStatus() {
        return this.getSelectedRow() != -1;
    }

    public UIList(String aTitle, String[] columns) {
        this(aTitle);
        this.setColumns(columns);
    }

    public UIList() {
        this("--");
    }

    public String[] getColumns() {
        return columns;
    }

    public void setColumns(String[] aColumns) {
        this.columns = aColumns;
        this.columnModel.setColumnCount(0);
        this.columnModel.setRowCount(0);
        for (String column : this.columns) {
            columnModel.addColumn(column);
        }
    }

    public void setColumnWidth(int index, int pxWidth) {
        this.table.getColumn(index).setPreferredWidth(pxWidth);
    }

    public void setColumnWidths(int pxWidthArray[]) {
        for (int index = 0; index < pxWidthArray.length; index++) {
            int width = pxWidthArray[index];
            this.table.getColumnModel().getColumn(index).setPreferredWidth(width);
        }
    }

    public void setColumnWidths(float pxWidthRatios[]) {
        int pxWidthArray[] = columnRatioToWidth(pxWidthRatios);
        setColumnWidths(pxWidthArray);
        System.out.println("allegedly set widths");
//		for (int index = 0; index < pxWidthArray.length; index++) {
//			int width = pxWidthArray[index];
//			System.out.println(index);
//			this.table.getColumn(index).setPreferredWidth(width);
//		}
    }

    public int[] columnRatioToWidth(float ratios[]) {
        int len = ratios.length;
        int[] widths = new int[len];
        int componentWidth = this.table.getSize().width;

        int total = 0;
        for (int i = 0; i < len; i++) {
            float unroundedWidth = ratios[i] * componentWidth;
            int roundedWidth = (int) Math.floor(unroundedWidth);
            widths[i] = roundedWidth;
            total += roundedWidth;
        }
        // accounting for weird ratios that result in a total column width that doesnt
        // match the component
        int j = 0;
        while (total < componentWidth) {
            // if the table is narrower than its supposed to be, size a column down by a
            // pixel until it is
            widths[j] += 1;
            total += 1;
            j = (j + 1) % len; // raise j and loop around if the index is higher than the length of the array
        }
        while (total > componentWidth) {
            // if the table is narrower than its supposed to be, size it down until it is
            widths[j++] -= 1;
            total -= 1;
            j = (j + 1) % len;
        }

        return widths;

    }

    public void addRow(Object[] rowData) {
        this.columnModel.addRow(rowData);
        return;
    }

    public void setTitle(String aTitle) {
        this.title = aTitle;
        this.titleLabel.setText(aTitle);
    }

    public JPanel getActionPanel() {
        return this.actionPanel;
    }

    /**
     * passes to list's jtable
     */
    public void setEnabled(boolean enabled) {
        this.table.setEnabled(enabled);

    }

}
