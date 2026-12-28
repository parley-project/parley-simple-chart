package us.bringardner.parley.simplechart;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

import us.bringardner.parley.simplechart.shape.MyShape;

public class ISeriesEditDialog extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@SuppressWarnings("rawtypes")
	class ComboBoxRenderer extends JLabel
	
	implements ListCellRenderer {
		/**
		 * 
		 */
		private static final long serialVersionUID = 1L;

		public ComboBoxRenderer() {
			setOpaque(true);
			setHorizontalAlignment(CENTER);
			setVerticalAlignment(CENTER);
		}

		/*
		 * This method finds the image and text corresponding
		 * to the selected value and returns the label, set up
		 * to display the text and image.
		 */
		public Component getListCellRendererComponent(
				JList list,
				Object value,
				int index,
				boolean isSelected,
				boolean cellHasFocus) {
			//Get the selected index. (The index param isn't
			//always valid, so just use the value.)
			int selectedIndex = ((Integer)value).intValue();
			if (isSelected) {
				setBackground(list.getSelectionBackground());
				setForeground(list.getSelectionForeground());
			} else {
				setBackground(list.getBackground());
				setForeground(list.getForeground());
			}

			//Set the icon and text.  If icon was null, say so.
			ImageIcon icon = Dataset.getShapsAsIcon()[selectedIndex];
			setIcon(icon);
	
			return this;
		}

	
	}



	private final JPanel contentPanel = new JPanel();
	private JTextField nameTextField;
	private boolean canceled=false;
	@SuppressWarnings("rawtypes")
	private JComboBox iconComboBox;
	private JCheckBox showIconCheckBox;
	private JCheckBox showValueCheckBox;
	private MyShape icon;
	private Color color;
	private JButton colorButton;
	private JCheckBox hideSeriesCheckBox;
	private JCheckBox showLineCheckBox;
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			ISeriesEditDialog dialog = new ISeriesEditDialog();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	public boolean edit(ISeries series) {
		setLocationRelativeTo(null);
		setModal(true);
		// only OK applies the changes: closing the window any other way cancels
		canceled = true;
		hideSeriesCheckBox.setSelected(!series.isVisable());
		nameTextField.setText(series.getName());
		icon = series.getSampleIconRendere().getIcon();
		MyShape[] icons = Dataset.getIcons();
		
		for (int idx = 0; idx < icons.length; idx++) {
			if( icon.getName().equals(icons[idx].getName())) {
				iconComboBox.setSelectedIndex(idx);
				break;
			}
		}
		showIconCheckBox.setSelected(series.isShowIconOverride());
		showValueCheckBox.setSelected(series.isShowValueOverride());
		showLineCheckBox.setSelected(series.isDrawLine());
		
		color = series.getColor();
		colorButton.setBackground(color);
		colorButton.setOpaque(true);
		colorButton.setBorderPainted(false);
		
		setVisible(true);
		if( !canceled) {
			series.setVisable(!hideSeriesCheckBox.isSelected());
			series.setName(nameTextField.getText());
			series.setShowIconOverride(showIconCheckBox.isSelected());
			series.setShowValueOverride(showValueCheckBox.isSelected());
			series.setDrawLine(showLineCheckBox.isSelected());
			series.setColor(color);
		
			icon = icons[iconComboBox.getSelectedIndex()];
			
			series.getSampleIconRendere().setIcon(icon);
		}
		return !canceled;
	}
	
	/**
	 * Create the dialog.
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public ISeriesEditDialog() {
		setBounds(100, 100, 450, 361);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(null);
		{
			nameTextField = new JTextField();
			nameTextField.setBorder(new TitledBorder(null, "Name", TitledBorder.LEADING, TitledBorder.TOP, null, null));
			nameTextField.setBounds(96, 229, 236, 48);
			contentPanel.add(nameTextField);
			nameTextField.setColumns(10);
		}
		{

			ImageIcon[] icons = Dataset.getShapsAsIcon();
			Integer ary [] = new Integer[icons.length];
			for (int idx = 0; idx < ary.length; idx++) {
				ary[idx] = idx;
			}
			iconComboBox = new JComboBox(ary);
			iconComboBox.setBorder(new TitledBorder(null, "Icon", TitledBorder.LEADING, TitledBorder.TOP, null, null));
			iconComboBox.setBounds(91, 155, 241, 61);
			iconComboBox.setAlignmentX(CENTER_ALIGNMENT);
			iconComboBox.setRenderer(new ComboBoxRenderer());
			contentPanel.add(iconComboBox);


		}
		{
			 colorButton = new JButton("Color");
			 colorButton.setForeground(Color.white);
			 colorButton.setBackground(Color.pink);
			 
			 colorButton.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					actionEditColor();
				}
			});
			
			colorButton.setBounds(154, 41, 78, 38);
			contentPanel.add(colorButton);
		}
		{
			showIconCheckBox = new JCheckBox("Show Icon");
			showIconCheckBox.setBounds(16, 108, 128, 23);
			contentPanel.add(showIconCheckBox);
		}
		{
			showValueCheckBox = new JCheckBox("Show Value");
			showValueCheckBox.setBounds(304, 108, 128, 23);
			contentPanel.add(showValueCheckBox);
		}
		{
			hideSeriesCheckBox = new JCheckBox("Hide Series");
			hideSeriesCheckBox.setBounds(144, 6, 128, 23);
			contentPanel.add(hideSeriesCheckBox);
		}
		
		showLineCheckBox = new JCheckBox("Show Line");
		showLineCheckBox.setBounds(160, 108, 128, 23);
		contentPanel.add(showLineCheckBox);
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						canceled = false;
						dispose();
					}
				});
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
			{
				JButton cancelButton = new JButton("Cancel");
				cancelButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						canceled = true;
						dispose();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
	}


	protected void actionEditColor() {
		Color newColor = JColorChooser.showDialog(
				this,
				"Choose Series Color",
				color);
		if( newColor != null ) {
			color = newColor;
			colorButton.setBackground(color);
		}
		
	}
}



