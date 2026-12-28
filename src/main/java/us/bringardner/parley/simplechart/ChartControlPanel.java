package us.bringardner.parley.simplechart;

import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import us.bringardner.parley.simplechart.shape.MyShape;

public class ChartControlPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ChartPanel chartPanel;
	
	private JCheckBox chckbxShowValues;
	private JCheckBox chckbxShowIcons;
	private JPanel southPanel;
	private JSlider slider;
	private JButton btnNewButton;


	
	public static void main(String [] args) {
		
		final JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		
		
		IDataset dds = new Dataset();
		
		dds.addSeries(new BarSeries("Test3",
				new double [] {100   ,110 ,250 ,310 ,302 ,357 ,491 },
				new ISample [] {
						new DoubleSample(82),new DoubleSample(91),new DoubleSample(200),
						new DoubleSample(120),new DoubleSample(130),new DoubleSample(140),new DoubleSample(150) }
				));
		 
		dds.addSeries(ChartPanel.createSeries("Test4"));
		dds.addSeries(ChartPanel.createSeries("Test5"));
		dds.addSeries(ChartPanel.createSeries("Test6"));
		dds.addSeries(ChartPanel.createSeries("Test7"));
		dds.addSeries(ChartPanel.createSeries("Test8"));
		dds.addSeries(ChartPanel.createSeries("Test9"));
		dds.addSeries(ChartPanel.createSeries("Test10"));

		ChartPanel chart = new ChartPanel();
		//chart.setDataset(dds);
		chart.setXLabelRenderer(new TimeXLabelRenderer());
		chart.setShowSampleValue(false);
		ChartControlPanel cp = new ChartControlPanel(chart);
		cp.setDetaSet(dds);
		
		frame.getContentPane().add(cp);
	
		frame.pack();
		frame.setLocationRelativeTo(null);
		SwingUtilities.invokeLater(new Runnable() {
	
			@Override
			public void run() {
				frame.setVisible(true);
			}
		});
	}
	/**
	 * Create the panel.
	 * @param chart 
	 *  
	 */
	public ChartControlPanel(ChartPanel chart) {
		chartPanel = chart;
		//chart.setShowLedger(false);
		setLayout(new BorderLayout(0, 0));
		JPanel northPanel = new JPanel();
		add(northPanel, BorderLayout.NORTH);

		chckbxShowIcons = new JCheckBox("Show Icons");
		chckbxShowIcons.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				if(chartPanel != null ) {
					chartPanel.setShowIcon(chckbxShowIcons.isSelected());
					revalidate();
					repaint();
				}
			}
		});
		
		slider = new JSlider();
		slider.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				double val = (double)slider.getValue()/(double)slider.getMaximum();
				val /= 0.5;
				chartPanel.setScale(val);
				chartPanel.repaint();
			}
		});
		
		btnNewButton = new JButton("Reset Scale");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				chartPanel.setOrigin(new Point(0,0));
				slider.setValue(slider.getMaximum()/2);
				revalidate();
				repaint();
			}
		});
		northPanel.add(btnNewButton);
		slider.setToolTipText("Zoom");
		slider.setMajorTickSpacing(1);
		slider.setMinimum(1);
		northPanel.add(slider);
		
		
		northPanel.add(chckbxShowIcons);

		chckbxShowValues = new JCheckBox("Show Values");
		chckbxShowValues.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				if(chartPanel != null ) {
					chartPanel.setShowSampleValue(chckbxShowValues.isSelected());
					revalidate();
					repaint();
				}
			}
		});
		
		
		northPanel.add(chckbxShowValues);
		
		JScrollPane scrollPane = new JScrollPane();
		add(scrollPane, BorderLayout.CENTER);
		
		scrollPane.setViewportView(chartPanel);
		
		southPanel = new JPanel();
		add(southPanel, BorderLayout.SOUTH);
		

	}

	public void setChart(ChartPanel chart) {
		chartPanel = chart;
		chckbxShowValues.setSelected(chart.isShowSampleValue());
		chckbxShowIcons.setSelected(chart.isShowIcon());
		setDetaSet(chart.getDataset());
	}
	
	public void setDetaSet(IDataset data) {
		SwingUtilities.invokeLater(new Runnable() {

			@Override
			public void run() {
				chartPanel.setDataset(data);
				southPanel.removeAll();
				for( ISeries s : data.getSeries()) {
					JCheckBox box = new JCheckBox(s.getName());
					box.setSelected(s.isVisable());
					box.setBorderPainted(true);
					box.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							actionLegendButtonChangedState(e,s);
						}
					});
					 BufferedImage bufferedImage = new BufferedImage(20, 20,BufferedImage.TYPE_4BYTE_ABGR);
					 Graphics2D g = (Graphics2D) bufferedImage.getGraphics();
					 
					 g.setColor(s.getColor());
					 MyShape icon = s.getSampleIconRendere().getIcon();
					 
					 icon.draw(g,10,10,10);
					 g.dispose();
					 //icon.draw(g, start, y-(iconSize/2), 8);
					ImageIcon imageIcon = new ImageIcon(bufferedImage);
					box.setIcon(imageIcon);
					
					southPanel.add(box);
				}
				chartPanel.repaint();
				
			}
			
		});
		
	}
	
	protected void actionLegendButtonChangedState(ActionEvent e, ISeries s) {
		Object obj = e.getSource();
		if (obj instanceof JCheckBox) {
			JCheckBox box = (JCheckBox) obj;
			ISeriesEditDialog d = new ISeriesEditDialog();
			if( d.edit(s)) {
				box.setText(s.getName());
				 BufferedImage bufferedImage = new BufferedImage(20, 20,BufferedImage.TYPE_4BYTE_ABGR);
				 Graphics2D g = (Graphics2D) bufferedImage.getGraphics();
				 
				 g.setColor(s.getColor());
				 MyShape icon = s.getSampleIconRendere().getIcon();
				 
				 icon.draw(g,10,10,10);
				 g.dispose();
				 //icon.draw(g, start, y-(iconSize/2), 8);
				ImageIcon imageIcon = new ImageIcon(bufferedImage);
				box.setIcon(imageIcon);
				
				chartPanel.repaint();
			}
			// checked means visible; the click has already toggled the box
			box.setSelected(s.isVisable());
		} 		
	}

}
