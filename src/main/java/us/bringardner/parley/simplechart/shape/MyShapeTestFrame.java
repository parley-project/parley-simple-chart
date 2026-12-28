package us.bringardner.parley.simplechart.shape;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class MyShapeTestFrame extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MyShapeTestFrame frame = new MyShapeTestFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	MyShape shape;
	private JComboBox<String> comboBox;
	private JPanel drawPanel;
	
	/**
	 * Create the frame.
	 */
	public MyShapeTestFrame() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 744, 489);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);
		
		drawPanel = new JPanel(){
			private static final long serialVersionUID = 1L;

			@Override
			public void paint(Graphics g) {
				Graphics2D g2 = (Graphics2D) g;
				
				g2.setColor(Color.white);
				g2.fillRect(0, 0, getWidth(), getHeight());
				g2.setColor(Color.red);
				int ce = (int) getBounds().getCenterX();
				int cy = (int) getBounds().getCenterY();
				
				g2.drawRect(ce-50, cy-50, 100, 100);
				
				if( shape != null ) {
					g2.setColor(Color.blue);
					shape.draw(g2, ce, cy, 100);
				}
				
			}
		};
		contentPane.add(drawPanel, BorderLayout.CENTER);
		
		JPanel panel = new JPanel() ;
		contentPane.add(panel, BorderLayout.NORTH);
		
		 comboBox = new JComboBox<>();
		comboBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionChangeShape();
			}
		});
		comboBox.setModel(new DefaultComboBoxModel<>(new String[] {"Circle", "Polygon", "Rectangle", "Star", "StarBurst", "Triangle"}));
		comboBox.setSelectedIndex(1);
		panel.add(comboBox);
	}

	protected void actionChangeShape() {
		
		int idx = comboBox.getSelectedIndex();
		//System.out.println("idx="+idx);
		switch (idx) {
		case 0: shape = new Circle();break;
		case 1: shape = new Polygon();break;
		case 2: shape = new Rectangle();break;
		case 3: shape = new Star();break;
		case 4: shape = new StarBurst();break;
		case 5: shape = new Triangle();break;
		
			

		default:
			break;
		}
		
		drawPanel.updateUI();
	}

}
