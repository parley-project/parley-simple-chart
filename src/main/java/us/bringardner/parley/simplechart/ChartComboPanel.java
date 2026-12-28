package us.bringardner.parley.simplechart;

import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import us.bringardner.parley.simplechart.shape.MyShape;


public class ChartComboPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private ChartPanel lineChartPanel;
	private ChartPanel barChartPanel;

	private JCheckBox chckbxShowValues;
	private JCheckBox chckbxShowIcons;
	private JPanel southPanel;
	private JSlider slider;
	private JButton btnNewButton;
	private JSplitPane splitPane;
	private JPanel northControlPanel;
	private JComboBox<LegendPlacement> ledgendPlacementComboBox;
	private JPanel topLedgendpanel;
	private JPanel middleLedgendPanel;
	private JPanel bottomLedgendPanel;
	private enum LegendPlacement {Top,Middel,Bottom};
	private JPanel ledgendPanel;
	private JComboBox<String> toolComboBox;
	



	public static void main(String [] args) {

		final JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);



		IDataset dds = new Dataset();

	
		dds.addSeries(ChartPanel.createSeries("Test4"));
		dds.addSeries(ChartPanel.createSeries("Test5"));
		dds.addSeries(ChartPanel.createSeries("Test6"));
		dds.addSeries(ChartPanel.createSeries("Test7"));
		dds.addSeries(ChartPanel.createSeries("Test8"));
		dds.addSeries(ChartPanel.createSeries("Test9"));
		dds.addSeries(ChartPanel.createSeries("Test10"));

		ChartComboPanel cp = new ChartComboPanel();
		cp.setMainDetaSet(dds);
		
		dds = new Dataset();

		dds.addSeries(new BarSeries("Volume",
				new double [] {100   ,110 ,250 ,310 ,302 ,357 ,491 },
				new ISample [] {
						new DoubleSample(82),new DoubleSample(91),new DoubleSample(200),
						new DoubleSample(120),new DoubleSample(130),new DoubleSample(140),new DoubleSample(150) }
				));
		cp.setSubDetaSet(dds);
		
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
	public ChartComboPanel() {


		setLayout(new BorderLayout(0, 0));

		JPanel northPanel = new JPanel();
		add(northPanel, BorderLayout.NORTH);
		northPanel.setLayout(new BorderLayout(0, 0));


		northControlPanel = new JPanel();
		northPanel.add(northControlPanel, BorderLayout.NORTH);

		chckbxShowIcons = new JCheckBox("Show Icons");
		chckbxShowIcons.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				if(lineChartPanel != null ) {
					lineChartPanel.setShowIcon(chckbxShowIcons.isSelected());
					revalidate();
					repaint();
				}
			}
		});

		slider = new JSlider();
		slider.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				if( lineChartPanel!=null) {
				double val = (double)slider.getValue()/(double)slider.getMaximum();
				val /= 0.1;
				lineChartPanel.setScale(val);
				lineChartPanel.repaint();
				}
			}
		});
		slider.setValue(slider.getMaximum()/10);
		
		btnNewButton = new JButton("Reset Scale");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if( lineChartPanel!=null) {
				lineChartPanel.setOrigin(new Point(0,0));
				lineChartPanel.setSelectPoint(null);
				slider.setValue(slider.getMaximum()/10);
				revalidate();
				repaint();
				}
			}
		});
		
		toolComboBox = new JComboBox<String>();
		toolComboBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionToolChanged();
			}
		});
		toolComboBox.setModel(new DefaultComboBoxModel<String>(new String[] {"No Tool", "Line Tool"}));
		northControlPanel.add(toolComboBox);
		northControlPanel.add(btnNewButton);
		slider.setToolTipText("Zoom");
		slider.setMajorTickSpacing(1);
		slider.setMinimum(1);
		slider.setMaximum(300);
		northControlPanel.add(slider);


		northControlPanel.add(chckbxShowIcons);

		chckbxShowValues = new JCheckBox("Show Values");
		chckbxShowValues.addChangeListener(new ChangeListener() {
			public void stateChanged(ChangeEvent e) {
				if(lineChartPanel != null ) {
					lineChartPanel.setShowSampleValue(chckbxShowValues.isSelected());
					revalidate();
					repaint();
				}
			}
		});


		northControlPanel.add(chckbxShowValues);
		
		ledgendPlacementComboBox = new JComboBox<LegendPlacement>();
		northControlPanel.add(ledgendPlacementComboBox);
		ledgendPlacementComboBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				actionLegendPlacementChanged();
			}
		});
		ledgendPlacementComboBox.setModel(new DefaultComboBoxModel<LegendPlacement>(LegendPlacement.values()));
		
		topLedgendpanel = new JPanel();
		northPanel.add(topLedgendpanel);
		ledgendPanel = topLedgendpanel;


		southPanel = new JPanel();
		add(southPanel, BorderLayout.SOUTH);
		southPanel.setLayout(new BorderLayout(0, 0));
		
		bottomLedgendPanel = new JPanel();
		southPanel.add(bottomLedgendPanel, BorderLayout.NORTH);

		splitPane = new JSplitPane();
		splitPane.setResizeWeight(0.7);
		splitPane.setOrientation(JSplitPane.VERTICAL_SPLIT);
		add(splitPane, BorderLayout.CENTER);
		JPanel tmp = new JPanel();
		splitPane.setLeftComponent(tmp);
		tmp.setLayout(new BorderLayout(0, 0));
		
		middleLedgendPanel = new JPanel();
		tmp.add(middleLedgendPanel, BorderLayout.SOUTH);
		lineChartPanel = new ChartPanel();
		tmp.add(lineChartPanel);
		
		lineChartPanel.setXLabelRenderer(new TimeXLabelRenderer());
		lineChartPanel.setShowSampleValue(false);
		lineChartPanel.setShowLedger(false);
		lineChartPanel.setShowIcon(false);

		barChartPanel = new ChartPanel();

		barChartPanel.setXLabelRenderer(new TimeXLabelRenderer());
		barChartPanel.setYLabelRenderer(new LargeNumberYLabelRenderer());
		barChartPanel.setShowSampleValue(false);
		barChartPanel.setShowIcon(false);
		barChartPanel.setShowLedger(false);
		splitPane.setRightComponent(barChartPanel);
		

	}

	protected void actionToolChanged() {
		String toolName = toolComboBox.getSelectedItem().toString();
		
		if( toolName.equals("Line Tool")) {
			LineTool tool = new LineTool();
			lineChartPanel.addTool(tool);
		} else if(toolName.equals("No Tool") ) {
			lineChartPanel.closeTool();
		}
		
	}
	
	protected void actionLegendPlacementChanged() {
		LegendPlacement placement = (LegendPlacement) ledgendPlacementComboBox.getSelectedItem();
		ledgendPanel.removeAll();
		ledgendPanel.revalidate();
		ledgendPanel.repaint();
		
		switch(placement) {
		case Top: ledgendPanel = topLedgendpanel;
			break;
		case Middel: ledgendPanel = middleLedgendPanel;
			break;
		case Bottom:ledgendPanel = bottomLedgendPanel;
			break;
		}
		buildLedgend();
	}
	
	public void setMainDetaSet(IDataset data) {
		lineChartPanel.setDataset(data);
		lineChartPanel.repaint();
		buildLedgend();
	}

	public void setSubDetaSet(IDataset data) {
		barChartPanel.setDataset(data);
		barChartPanel.repaint();
		buildLedgend();

	}

	private void buildLedgend(IDataset data) {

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
			ImageIcon imageIcon = new ImageIcon(bufferedImage);
			box.setIcon(imageIcon);

			ledgendPanel.add(box);
		}

	}

	public void buildLedgend() {
		SwingUtilities.invokeLater(new Runnable() {

			@Override
			public void run() {
				ledgendPanel.removeAll();
				if( lineChartPanel != null && lineChartPanel.dataset != null) {
					buildLedgend(lineChartPanel.dataset);
				}
				if( barChartPanel != null && barChartPanel.dataset != null) {
					buildLedgend(barChartPanel.dataset);
				}
				revalidate();
				repaint();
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

				// the series may be in either chart
				lineChartPanel.repaint();
				barChartPanel.repaint();
			}
			// checked means visible; the click has already toggled the box
			box.setSelected(s.isVisable());
		} 		
	}
	public ChartPanel getLineChartPanel() {
		
		return lineChartPanel;
	}
	
	public void setXLabelRenderer(LabelRenderer renderer) {
		if( lineChartPanel != null ) {
			lineChartPanel.setXLabelRenderer(renderer);
		}
		if( barChartPanel != null ) {
			barChartPanel.setXLabelRenderer(renderer);
		}
		
	}
	public void setYLabelRenderer(LabelRenderer renderer) {
		if( lineChartPanel != null ) {
			lineChartPanel.setYLabelRenderer(renderer);
		}
		if( barChartPanel != null ) {
			barChartPanel.setYLabelRenderer(renderer);
		}
		
	}
}
