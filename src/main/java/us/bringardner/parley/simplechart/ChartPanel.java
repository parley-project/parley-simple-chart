package us.bringardner.parley.simplechart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.JColorChooser;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import us.bringardner.parley.simplechart.shape.MyShape;

public class ChartPanel extends JPanel {

	private static final long serialVersionUID = 1L;


	class DebugData {
		String name;
		Point p;
		Color color;
	}

	List<DebugData> debugData = new ArrayList<>();

	class XLabel {
		public XLabel(ISeries series, Rectangle rectangle) {
			this.series = series;
			this.rectangle = rectangle;
		}
		ISeries series;
		Rectangle rectangle;
	}

	IDataset dataset= new Dataset(); 
	LineTool tool ;



	public static void main2(String [] args) {

		final JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


		ISeries s1 = new Series("Test",
				new double [] {10   ,200 ,250 ,400 ,310 ,333 ,343 },
				new ISample [] {new DoubleSample(34.2),new DoubleSample(20.0),new DoubleSample(22.0),
						new DoubleSample(24.0),new DoubleSample(30.0),new DoubleSample(25.0),new DoubleSample(21.0 )}
				);

		IDataset dds = new Dataset();
		dds.addSeries(s1);

		/*
		dds.addSeries(createSeries("Test2"));

		dds.addSeries(new BarSeries("Test3",
				new double [] {100   ,110 ,250 ,310 ,302 ,357 ,491 },
				new double [] {82,91,200,120,130,140,150 }
				));

		dds.addSeries(createSeries("Test4"));


		dds.addSeries(createSeries("Test5"));
		dds.addSeries(createSeries("Test6"));
		dds.addSeries(createSeries("Test7"));
		dds.addSeries(createSeries("Test8"));
		dds.addSeries(createSeries("Test9"));
		dds.addSeries(createSeries("Test10"));
		 */

		ChartPanel chart = new ChartPanel();
		chart.setDataset(dds);

		frame.getContentPane().add(chart);

		frame.pack();
		frame.setLocationRelativeTo(null);
		SwingUtilities.invokeLater(new Runnable() {

			@Override
			public void run() {
				frame.setVisible(true);
			}
		});
	}

	static ISeries createSeries(String name) {
		ISeries ret = new Series(name);
		Random ra = new Random();
		int len = 20;//ra.nextInt(20);
		/*
		while(len < 10 ) {
			len = ra.nextInt(20);
		}
		 */

		for(int idx=0; idx < len; idx++ ) {
			int x = ra.nextInt(500);
			int y = ra.nextInt(50);
			ret.addSample(x, y);
		}


		return ret;
	}

	static ISeries createHiLoSeries(String name) {
		HiLoSeries ret = new HiLoSeries(name);
		Random ra = new Random();
		int len = 20;
		Calendar cal = Calendar.getInstance();


		for(int idx=0; idx < len; idx++ ) {
			int y = ra.nextInt(500);
			int minutes = ra.nextInt(50);
			cal.add(Calendar.MINUTE, minutes);

			int h = ra.nextInt(30);
			int l = ra.nextInt(30);

			ret.addSample(cal.getTimeInMillis(),y-l,y,y+h);			
		}


		return ret;
	}

	public void setDataset(IDataset dataset) {
		this.dataset = dataset;
		repaint();
	}

	//  exposed values
	private LabelRenderer yrenderer = new DefaultYLabelRenderer();
	private LabelRenderer xrenderer = new DefaultXLabelRenderer();
	private int xpad=90;
	// the space above the data, as set; ypad adds the room the title takes
	private int topMargin=20;
	private int ypad=20;
	private int xlimit;
	private int ylimit;
	int testX = 600;
	private boolean showLedger = false;
	private boolean showSampleValue = true;
	private Point origin = new Point(0, 0);
	private String title;
	private String xAxisTitle;
	private String yAxisTitle;
	private Point touchPoint;
	private Point marker = null;
	private Point movePoint;
	private Point selectPoint;
	// in fractions of a chart unit: when zoomed far in, a whole unit is many pixels
	private Rectangle2D.Double selected;


	//  internal only
	private Point toolTipLocation;
	private XLabel legend[]=new XLabel[0];
	private XLabel popup;
	private boolean showIcon=true;
	private boolean showAxis=true;
	private double scale=1.0;
	private JPopupMenu popupmenu;
	private JPopupMenu legendMenu;
	// the press was one that asks for a menu, so the click does nothing else
	private boolean menuClick;
	// Ctrl-click on a Mac: its menu waits for the release, as Ctrl-drag selects an area
	private boolean menuOnRelease;
	// the axes, legend and data as last drawn, so that moving the mouse does not draw them again
	private transient BufferedImage chartImage;
	private volatile boolean chartImageCurrent;
	private transient double chartImageScale;
	private transient AffineTransform chartImageView;
	// the tooltip delays belong to the whole application: changed only while the mouse is here
	private boolean tooltipDelaysChanged;
	private int savedInitialDelay;
	private int savedDismissDelay;

	private void showTooltipsAtOnce() {
		if( !tooltipDelaysChanged ) {
			ToolTipManager manager = ToolTipManager.sharedInstance();
			savedInitialDelay = manager.getInitialDelay();
			savedDismissDelay = manager.getDismissDelay();
			manager.setInitialDelay(0);
			manager.setDismissDelay(Integer.MAX_VALUE);
			tooltipDelaysChanged = true;
		}
	}

	private void restoreTooltipDelays() {
		if( tooltipDelaysChanged ) {
			ToolTipManager manager = ToolTipManager.sharedInstance();
			manager.setInitialDelay(savedInitialDelay);
			manager.setDismissDelay(savedDismissDelay);
			tooltipDelaysChanged = false;
		}
	}

	@Override
	public void removeNotify() {
		// no mouse exit arrives if the panel is taken away under the mouse
		restoreTooltipDelays();
		super.removeNotify();
	}

	/**
	 * No tooltip, rather than an empty one, outside the data
	 */
	@Override
	public String getToolTipText(MouseEvent e) {
		String text = super.getToolTipText(e);
		return text == null || text.isEmpty() ? null : text;
	}



	public Point getOrigin() {
		return origin;
	}

	public void setOrigin(Point origin) {
		this.origin = origin;
	}

	public double getScale() {
		return scale;
	}

	public void setScale(double scale) {
		this.scale = scale;
	}

	/**
	 * Zoom in (a negative rotation) or out, keeping what is under the mouse where it is
	 */
	private void zoomAt(Point at, double rotation) {
		if( selected != null ) {
			selected = null;
		}
		double next = Math.max(1.0, Math.min(3.0, scale*Math.pow(1.1, -rotation)));
		// back at normal size the whole chart is in its place again
		origin = next == 1.0 ? new Point(0, 0)
				: new Point((int) Math.round(at.x-(at.x-origin.x)*next/scale),
						(int) Math.round(at.y-(at.y-origin.y)*next/scale));
		scale = next;
		repaintOverlay();
	}

	/**
	 * The selected area, moved as far as it is being dragged but not off the chart
	 */
	private Rectangle2D.Double pannedSelection() {
		if( touchPoint == null || movePoint == null ) {
			return selected;
		}
		return movedSelection(touchPoint.x-movePoint.x, touchPoint.y-movePoint.y);
	}

	/**
	 * The selected area moved by a distance on the screen, stopping at the edges of the chart
	 */
	private Rectangle2D.Double movedSelection(double right, double down) {
		double x = selected.x + right*selected.width/getWidth();
		double y = selected.y + down*selected.height/getHeight();
		return new Rectangle2D.Double(Math.max(0, Math.min(x, getWidth()-selected.width)),
				Math.max(0, Math.min(y, getHeight()-selected.height)), selected.width, selected.height);
	}

	/**
	 * Show the whole chart at normal size again: no selected area, zoom or pan
	 */
	public void resetZoom() {
		selected = null;
		origin = new Point(0, 0);
		scale = 1.0;
		repaint();
	}

	/**
	 * The part of the chart between two points on the screen, or null if there is none
	 */
	private Rectangle chartArea(Point from, Point to) {
		Point a = toChart(from);
		Point b = toChart(to);
		int x1 = Math.min(a.x, b.x);
		int y1 = Math.min(a.y, b.y);
		int x2 = Math.max(a.x, b.x);
		int y2 = Math.max(a.y, b.y);
		Rectangle ret = new Rectangle(x1, y1, x2-x1, y2-y1).intersection(new Rectangle(0, 0, getWidth(), getHeight()));
		return ret.isEmpty() ? null : ret;
	}

	/**
	 * The place in the chart that is showing at a point on the screen, allowing for
	 * zoom, pan and a selected area
	 */
	private Point toChart(Point screen) {
		if( selected != null && getWidth() > 0 && getHeight() > 0 ) {
			return new Point((int) (selected.x + screen.x*selected.width/getWidth()),
					(int) (selected.y + screen.y*selected.height/getHeight()));
		}
		return new Point((int) translateX(screen.x), (int) translateY(screen.y));
	}

	/**
	 * The same mouse event, at the place in the chart. Tools get these, so what they
	 * draw stays with the data when the chart is zoomed or panned.
	 */
	private MouseEvent inChart(MouseEvent e) {
		Point p = toChart(e.getPoint());
		return new MouseEvent(this, e.getID(), e.getWhen(), e.getModifiersEx(), p.x, p.y,
				e.getClickCount(), e.isPopupTrigger(), e.getButton());
	}

	double translateX(double x) {
		double ret = (x - origin.x) / scale;


		return ret; //x / scale;
	}

	double translateY(double y) {
		double ret =  (y - origin.y) / scale;

		return ret;
	}



	/**
	 * Every repaint requested from outside the panel draws the data again, so call
	 * repaint() after changing the data
	 */
	@Override
	public void repaint(long tm, int x, int y, int width, int height) {
		chartImageCurrent = false;
		super.repaint(tm, x, y, width, height);
	}

	/**
	 * For changes that leave the data alone: mouse position, zoom and pan
	 */
	private void repaintOverlay() {
		super.repaint(0L, 0, 0, getWidth(), getHeight());
	}

	/**
	 * Create the panel.
	 */
	public ChartPanel() {
		setPreferredSize(new Dimension(1200, 600));
		setLayout(null);


		legendMenu = new JPopupMenu("Actions");
		JMenuItem item = new JMenuItem("Change Color");
		item.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if( popup != null ) {
					changeSeriesColor(popup);
				}
			}
		});

		legendMenu.add(item);

		addMouseWheelListener(new MouseWheelListener() {

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {

				if( touchPoint == null && (e.isControlDown() || e.isMetaDown()) ) {
					zoomAt(e.getPoint(), e.getPreciseWheelRotation());
				} else if( touchPoint == null && selected == null && scale <= 1.0 ) {
					// nothing to move here, so let a scroll pane around the chart have it
					Container outer = getParent();
					while( outer != null && outer.getMouseWheelListeners().length == 0 ) {
						outer = outer.getParent();
					}
					if( outer != null ) {
						outer.dispatchEvent(SwingUtilities.convertMouseEvent(ChartPanel.this, e, outer));
					}
				} else if( selected != null && touchPoint != null ) {
					return;
				} else if( touchPoint != null ) {
					scale += e.getPreciseWheelRotation();
					if( scale < .5) {
						scale = .5;
					} else if( scale > 3) {
						scale = 3;

					}
					repaintOverlay();
				} else {
					// the small steps of a trackpad must not be rounded away
					double rotation = e.getPreciseWheelRotation();
					int step = (int) Math.signum(rotation) * Math.max(1, (int) Math.round(Math.abs(rotation)*16));
					// shift is how a sideways scroll arrives
					boolean sideways = e.isShiftDown();
					if( selected != null ) {
						selected = movedSelection(sideways ? step : 0, sideways ? 0 : step);
					} else if( sideways ) {
						origin.x -= step;
					} else {
						origin.y -= step;
					}
					repaintOverlay();
				}

			}
		});

		addMouseListener(new MouseAdapter() {

			@Override
			public void mouseEntered(MouseEvent e) {
				showTooltipsAtOnce();
			}

			@Override
			public void mouseExited(MouseEvent e) {
				restoreTooltipDelays();
			}

			@Override
			public void mousePressed(MouseEvent e) {
				menuClick = false;
				menuOnRelease = false;
				if( tool != null ) {
					MouseEvent forTool = inChart(e);
					tool.mousePressed(forTool);
					if( forTool.isConsumed()) {
						repaintOverlay();
						return;
					}
				} 
				menuClick = e.getButton() == 3 || e.isPopupTrigger();
				if( menuClick && e.getButton() != 1 ) {
					openMenu(e.getPoint());
				} else if( e.getButton() == 1 ) {
					menuOnRelease = menuClick;
					touchPoint = e.getPoint();
					setCursor(new Cursor(Cursor.HAND_CURSOR));
				} else if( e.getButton() == 2 ) {
					touchPoint = e.getPoint();
					setCursor(new Cursor(Cursor.S_RESIZE_CURSOR));
					//System.out.println("set zoom="+zoomPoint);
				}
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if( tool != null ) {
					MouseEvent forTool = inChart(e);
					tool.mouseReleased(forTool);
					if( forTool.isConsumed()) {
						repaintOverlay();
						return;
					}
				} 

				if( menuOnRelease && touchPoint != null && touchPoint.distance(e.getPoint()) < 4 ) {
					movePoint = selectPoint = null;
					openMenu(e.getPoint());
				}

				if( e.getButton() == 1 ) {
					if( touchPoint != null ) {
						if( movePoint != null && selected != null ) {
							selected = pannedSelection();
						} else if( movePoint != null ) {
							origin.x -= touchPoint.x-movePoint.x;
							origin.y -= touchPoint.y-movePoint.y;
						} else if( selectPoint != null && Math.abs(selectPoint.x-touchPoint.x) >= 8
								&& Math.abs(selectPoint.y-touchPoint.y) >= 8 ) {
							// anything smaller is a shaky click, not an area
							Rectangle area = chartArea(touchPoint, selectPoint);
							selected = area == null ? null
									: new Rectangle2D.Double(area.x, area.y, area.width, area.height);
						}
					}
					setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
				} else if( e.getButton() == 2 ) {
					//System.out.println("Clear zoom="+zoomPoint);
					setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
				}
				repaintOverlay();
				touchPoint = movePoint = selectPoint = null;
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if( menuClick ) {
					return;
				}
				if( tool != null ) {
					MouseEvent forTool = inChart(e);
					tool.mouseClicked(forTool);
					if( forTool.isConsumed()) {
						repaint();
						return;
					}
				}

				if( selected != null ) {
					selected = null;
					repaintOverlay();
					return;
				}
				int x = (int) translateX(e.getX());
				int y = (int) translateY( e.getY());
				XLabel label = null;

				for (XLabel r : legend) {
					if(r.rectangle.contains(x,y)) {
						label = r;
						break;
					}
				}

				if( label != null ) {
					if( e.getButton() == 1 ) {
						label.series.setVisable(!label.series.isVisable());
						repaint();
					}
				} else if( (e.getButton() == 1 || e.getButton() == 2) && e.getClickCount()==2 ) {
					//System.out.println("doube clicked");
					origin = new Point(0,0);
					scale = 1.0;
					repaintOverlay();
				} else {
					/*
					System.out.println("No label at "+x+","+y);
					int max = dataset.getMaxSampleSize();
					if( max <= 0 ) {
						dataset.setMaxSampleSize(16);
					} else {
						dataset.setMaxSampleSize(max-1);						
					}
					dataset.removOverflow();
					dataset.calculateMaxValues();
					repaint();
					 */
				}
			}
		});

		addMouseMotionListener(new MouseMotionListener() {


			@Override
			public void mouseMoved(MouseEvent e) {
				if( tool != null ) {
					MouseEvent forTool = inChart(e);
					tool.mouseMoved(forTool);
					if( forTool.isConsumed()) {
						repaintOverlay();
						return;
					}
				}
				//selected = null;
				int x = (int) translateX(e.getX());
				int y = (int) translateY(e.getY());

				if( selected != null ) {
					doMouseMovedSelected(e,e.getX(),e.getY());
				} else 
					if( showAxis) {
						if( x >= xpad && y <= ylimit && x>=xpad && y >= ypad) {
							double xval = dataset.getValForPoint(x-xpad, xlimit,dataset.getMinX(), dataset.getMaxX(), xpad);
							double yval = dataset.getValForPoint(ylimit-y, ylimit,dataset.getMinY(), dataset.getMaxY(), ypad);
							String tip = xrenderer.format(xval)+" , "+yrenderer.format(yval);//+" ypad="+ypad+" ylimit="+ylimit+" y="+y;
							setToolTipText(tip);
							toolTipLocation = new Point(x-30,y-30);
						} else {
							setToolTipText("");
							toolTipLocation = null;
						}
					}
				repaintOverlay();

			}

			@Override
			public void mouseDragged(MouseEvent e) {
				if( tool != null ) {

					MouseEvent forTool = inChart(e);
					tool.mouseDragged(forTool);
					if( forTool.isConsumed()) {
						repaintOverlay();
						return;

					}
				}

				if( SwingUtilities.isLeftMouseButton(e) ) {
					if(touchPoint != null ) {
						// with the whole chart showing there is nothing to pan, so a drag selects
						boolean select = e.isControlDown()
								|| (selected == null && scale <= 1.0 && isShowAxis());
						if( !select ) {
							if( selected == null && scale <= 1.0 ) {
								return;
							}
							movePoint = e.getPoint();
							repaintOverlay();				

						} else {
							selectPoint = e.getPoint();
							repaintOverlay();									
						}
					}
				} 
			}
		});

		popupmenu = new JPopupMenu("Edit");   
		// the marker shows where the menu was opened, so it goes when the menu does
		popupmenu.addPopupMenuListener(new PopupMenuListener() {
			@Override
			public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
			}

			@Override
			public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
				marker = null;
				repaintOverlay();
			}

			@Override
			public void popupMenuCanceled(PopupMenuEvent e) {
			}
		});
		JMenuItem cut = new JMenuItem("Save as Image");  
		cut.addActionListener(new AbstractAction() {

			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				actionSaveAsImage();

			}
		});
		JMenuItem copy = new JMenuItem("Copy");
		copy.addActionListener(new AbstractAction() {

			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				actionCopyImage();

			}
		});

		JMenuItem paste = new JMenuItem("Paste");
		paste.addActionListener(new AbstractAction() {

			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				System.out.println("Paste");

			}
		});

		popupmenu.add(cut); 
		popupmenu.add(copy); 
		popupmenu.add(paste);  
	}

	/**
	 * The menu for what is at a point on the panel: the series' own on its name in
	 * the legend, otherwise the chart's
	 */
	private void openMenu(Point at) {
		Point inChart = toChart(at);
		for (XLabel label : legend) {
			if( label.rectangle.contains(inChart) ) {
				popup = label;
				showMenu(legendMenu, at);
				return;
			}
		}
		marker = inChart;
		showMenu(popupmenu, at);
	}

	protected void showMenu(JPopupMenu menu, Point at) {
		menu.show(this, at.x, at.y);
	}

	/**
	 * Write the chart to a PNG file: the axes, legend and data, without the
	 * crosshair and marker that follow the mouse
	 */
	protected void writeImage(File file) throws IOException {
		writePng(renderImage(), file);
	}

	/**
	 * Draw the chart into an image. Call this on the UI thread, like any painting.
	 */
	private BufferedImage renderImage() {
		// as sharp as on the screen the panel is on
		GraphicsConfiguration screen = getGraphicsConfiguration();
		double pixelScale = screen == null ? 1 : pixelScale(screen.getDefaultTransform().getScaleX());
		BufferedImage image = new BufferedImage(pixels(getWidth(), pixelScale), pixels(getHeight(), pixelScale),
				BufferedImage.TYPE_INT_RGB);
		Graphics2D g2 = image.createGraphics();
		try {
			g2.scale(pixelScale, pixelScale);
			paintData(g2);
		} finally {
			g2.dispose();
		}
		return image;
	}

	protected void writePng(BufferedImage image, File file) throws IOException {
		// one at a time, so that two saves can not mix in the same file
		synchronized (ChartPanel.class) {
			if( !ImageIO.write(image, "png", file) ) {
				throw new IOException("There is nothing here that can write a PNG file");
			}
		}
	}

	/**
	 * Draw the chart now and write the file on another thread, so that a large
	 * image or a slow disk does not freeze the window
	 *
	 * @return the thread that is writing the file
	 */
	protected Thread saveImageInBackground(final File file) {
		final BufferedImage image = renderImage();
		Thread writer = new Thread("Save chart image") {
			@Override
			public void run() {
				try {
					writePng(image, file);
				} catch(IOException | RuntimeException exc) {
					exc.printStackTrace();
					SwingUtilities.invokeLater(new Runnable() {
						@Override
						public void run() {
							showSaveFailure(file, exc);
						}
					});
				}
			}
		};
		writer.start();
		return writer;
	}

	/**
	 * Put a picture of the whole chart, as Save as Image would write it, on the clipboard
	 */
	protected void actionCopyImage() {
		if( getWidth() <= 0 || getHeight() <= 0 ) {
			return;
		}
		final BufferedImage image = renderImage();
		Transferable picture = new Transferable() {
			@Override
			public DataFlavor[] getTransferDataFlavors() {
				return new DataFlavor[] { DataFlavor.imageFlavor };
			}

			@Override
			public boolean isDataFlavorSupported(DataFlavor flavor) {
				return DataFlavor.imageFlavor.equals(flavor);
			}

			@Override
			public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
				if( !isDataFlavorSupported(flavor) ) {
					throw new UnsupportedFlavorException(flavor);
				}
				return image;
			}
		};
		try {
			clipboard().setContents(picture, null);
		} catch (IllegalStateException e) {
			// another program has the clipboard busy
			showCopyFailure(e);
		}
	}

	protected Clipboard clipboard() {
		return getToolkit().getSystemClipboard();
	}

	protected void showCopyFailure(Exception exc) {
		JOptionPane.showMessageDialog(this, "Could not copy the chart: "+exc.getMessage(),
				"Copy", JOptionPane.ERROR_MESSAGE);
	}

	protected void showSaveFailure(File file, Exception exc) {
		JOptionPane.showMessageDialog(this, "Could not save "+file+": "+exc.getMessage(),
				"Save as Image", JOptionPane.ERROR_MESSAGE);
	}
	File saveAsFile=null;


	protected void actionSaveAsImage() {
		JFileChooser fc = new JFileChooser();
		if( saveAsFile!=null) {
			fc.setSelectedFile(saveAsFile);
		}
		if( fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
			return;
		}
		File file = fc.getSelectedFile();
		if( file.exists() && JOptionPane.showConfirmDialog(this,
				file.getName()+" already exists. Replace it?", "Save as Image",
				JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION ) {
			return;
		}
		saveAsFile = file;
		saveImageInBackground(file);
	}

	protected void doMouseMovedSelected(MouseEvent e, int x1, int y1) {

		double w = getWidth()/selected.getWidth();
		double h = getHeight()/selected.getHeight();

		int x = (int) (x1/w);
		int y = (int) (y1/h);


		//  x 600=1:10  - 804= 2:11
		// marker x=  676 = 1:33

		int realX = (int) selected.x;
		int realX2 = (int) (selected.x+selected.width);

		double topXVal = dataset.getValForPoint(realX-xpad, xlimit,dataset.getMinX(), dataset.getMaxX(), xpad);

		double botXVal = dataset.getValForPoint(realX2-xpad, xlimit,dataset.getMinX(), dataset.getMaxX(), xpad);

		double xrange = botXVal - topXVal;


		double xperc = ((double)(x)/(double)selected.width);
		double xval = ((xrange*xperc)+topXVal);
		SimpleDateFormat fmt = new SimpleDateFormat("HH:mm");

		//String tip = xrenderer.format(0)+","+yrenderer.format(top);
		String tip = "range="+xrange+" xperc="+xperc
				+" realX="+realX+" topXVAl="+fmt.format(new Date((long)topXVal))
				+" realX2="+realX2+" botXVAl="+fmt.format(new Date((long)botXVal))
				+" xval="+fmt.format(new Date((long)xval))
				;

		// bottom  = 426=$80.40 top = 132=326.80
		// marker 396 = 105.54



		int realY = (int) selected.y;
		int realY2 = (int) (selected.y+selected.height);

		double topYVal = dataset.getValForPoint(ylimit-realY, ylimit,dataset.getMinY(), dataset.getMaxY(), ypad);

		double botYVal = dataset.getValForPoint(ylimit-realY2, ylimit,dataset.getMinY(), dataset.getMaxY(), ypad);

		double yrange = topYVal - botYVal;



		double yperc = 1.0-((double)(y)/(double)selected.height);
		double yval = (yrange*yperc)+botYVal;




		tip = "range="+yrange+" yperc="+yperc
				+" real="+realY+" topVAl="+topYVal
				+" real2="+realY2+" botVAl="+botYVal
				+" val="+yval
				;

		tip = xrenderer.format(xval)+","+yrenderer.format(yval);
		setToolTipText(tip);
		// the crosshair is drawn on the chart, which is showing only the selected area
		Point inChart = toChart(new Point(x1, y1));
		toolTipLocation = new Point(inChart.x-30, inChart.y-30);

	}

	public LabelRenderer getYLabelRenderer() {
		return yrenderer;
	}

	public void setYLabelRenderer(LabelRenderer yrenderer) {
		chartImageCurrent = false;
		this.yrenderer = yrenderer;
	}

	public LabelRenderer getXLabelRenderer() {
		return xrenderer;
	}

	public void setXLabelRenderer(LabelRenderer xrenderer) {
		chartImageCurrent = false;
		this.xrenderer = xrenderer;
	}

	public String getTitle() {
		return title;
	}

	/** The heading above the chart; null or empty for none */
	public void setTitle(String title) {
		this.title = title;
		chartImageCurrent = false;
		repaint();
	}

	public String getXAxisTitle() {
		return xAxisTitle;
	}

	/** What the numbers along the bottom are; null or empty for none */
	public void setXAxisTitle(String xAxisTitle) {
		this.xAxisTitle = xAxisTitle;
		chartImageCurrent = false;
		repaint();
	}

	public String getYAxisTitle() {
		return yAxisTitle;
	}

	/** What the numbers up the side are; null or empty for none */
	public void setYAxisTitle(String yAxisTitle) {
		this.yAxisTitle = yAxisTitle;
		chartImageCurrent = false;
		repaint();
	}

	/**
	 * Show names along the bottom: the first belongs to x = 1, the second to x = 2,
	 * and so on. With no names, the numbers come back.
	 */
	public void setXAxisNames(String... names) {
		setXLabelRenderer(names == null || names.length == 0
				? new DefaultXLabelRenderer()
				: new NameXLabelRenderer(names));
		repaint();
	}

	public int getXpad() {
		return xpad;
	}

	public void setXpad(int xpad) {
		chartImageCurrent = false;
		this.xpad = xpad;
	}

	public int getYpad() {
		return ypad;
	}

	public void setYpad(int ypad) {
		chartImageCurrent = false;
		this.topMargin = ypad;
		this.ypad = ypad;
	}

	/** Whether the legend is shown under the chart */
	public boolean isShowLegend() {
		return isShowLedger();
	}

	public void setShowLegend(boolean showLegend) {
		setShowLedger(showLegend);
		repaint();
	}

	public boolean isShowLedger() {
		return showLedger;
	}

	public void setShowLedger(boolean showLedger) {
		chartImageCurrent = false;
		this.showLedger = showLedger;
	}

	public boolean isShowSampleValue() {
		return showSampleValue;
	}

	public void setShowSampleValue(boolean showSampleValue) {
		chartImageCurrent = false;
		this.showSampleValue = showSampleValue;
	}

	public IDataset getDataset() {
		return dataset;
	}

	private void changeSeriesColor(XLabel xl) {
		Color newColor = JColorChooser.showDialog(
				this,
				"Choose Series Color",
				xl.series.getColor());
		if( newColor != null ) {
			xl.series.setColor(newColor);
			repaint();
		}

	}

	public Point getToolTipLocation(MouseEvent e) {
		return toolTipLocation;
	}

	/**
	 * How many screen pixels there are to one unit of the panel: 2 on a Retina screen
	 */
	private static double pixelScale(double scale) {
		scale = Math.abs(scale);
		return scale > 1 ? Math.min(scale, 4) : 1;
	}

	private static int pixels(int length, double pixelScale) {
		return (int) Math.ceil(length*pixelScale);
	}

	/**
	 * The drawn data as it is to be shown, with a pixel for each pixel of the screen,
	 * drawn again only if it is out of date or the size or the zoom and pan changed
	 */
	private BufferedImage chartImage(double pixelScale, AffineTransform view) {
		int w = pixels(getWidth(), pixelScale);
		int h = pixels(getHeight(), pixelScale);
		boolean sameSize = chartImage != null && chartImage.getWidth() == w && chartImage.getHeight() == h
				&& chartImageScale == pixelScale;
		if( !sameSize || !chartImageCurrent || !view.equals(chartImageView) ) {
			if( !sameSize ) {
				chartImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
				chartImageScale = pixelScale;
			}
			// set first so that a change made while drawing is not lost
			chartImageCurrent = true;
			chartImageView = view;
			boolean drawn = false;
			Graphics2D g2 = chartImage.createGraphics();
			try {
				g2.scale(pixelScale, pixelScale);
				// zooming out or panning leaves parts of the panel the chart does not cover
				g2.setColor(Color.white);
				g2.fillRect(0, 0, getWidth(), getHeight());
				// lines and text are drawn at the zoomed size, not enlarged afterwards
				g2.transform(view);
				paintData(g2);
				drawn = true;
			} finally {
				g2.dispose();
				if( !drawn ) {
					chartImageCurrent = false;
				}
			}
		}
		return chartImage;
	}

	public void paintChart(Graphics2D g2) {
		paintData(g2);
		paintOverlay(g2);
	}

	private void paintData(Graphics2D g2) {

		int w = getWidth();
		int h = getHeight();
		ypad = topMargin;


		g2.setColor(Color.white);
		g2.fillRect(0, 0, w, h);

		xlimit = w-xpad;
		// the title, the name of the x axis and the legend each take room from the data
		int lineHeight = g2.getFontMetrics().getHeight();
		if( hasText(title) ) {
			ypad += g2.getFontMetrics(titleFont(g2)).getHeight();
		}
		ylimit = h-40-(showLedger ? lineHeight : 0)-(hasText(xAxisTitle) ? lineHeight : 0);
		dataset.removOverflow();
		dataset.calculateMaxValues();


		//g2.scale(1.1, 1.1);

		if( showAxis ) {
			paintYAxis(g2);
			paintXAxis(g2);
		}

		if( showLedger) {
			paintLedgend(g2);
		} else {
			// nothing left to click where it was
			legend = new XLabel[0];
		}

		paintTitles(g2);

		dataset.render(g2, xlimit, xpad, ylimit, ypad,showSampleValue,showIcon);
	}

	private static boolean hasText(String text) {
		return text != null && !text.isEmpty();
	}

	private static Font titleFont(Graphics2D g2) {
		Font font = g2.getFont();
		return font.deriveFont(Font.BOLD, font.getSize2D()+4);
	}

	private void paintTitles(Graphics2D g) {
		// a copy, so the font and rotation used here do not affect the data
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setColor(Color.black);
			FontMetrics fm = g2.getFontMetrics();
			// centered on the data, not on the panel
			int middleX = (xpad+xlimit)/2;
			if( hasText(xAxisTitle) ) {
				// under the line of numbers
				g2.drawString(xAxisTitle, middleX-fm.stringWidth(xAxisTitle)/2, ylimit+2*fm.getHeight()+4);
			}
			if( hasText(yAxisTitle) ) {
				// reading upwards, at the left edge
				Graphics2D side = (Graphics2D) g2.create();
				side.translate(fm.getAscent()+4, (ypad+ylimit)/2);
				side.rotate(-Math.PI/2);
				side.drawString(yAxisTitle, -fm.stringWidth(yAxisTitle)/2, 0);
				side.dispose();
			}
			if( hasText(title) ) {
				g2.setFont(titleFont(g2));
				FontMetrics large = g2.getFontMetrics();
				g2.drawString(title, middleX-large.stringWidth(title)/2, large.getAscent()+4);
			}
		} finally {
			g2.dispose();
		}
	}

	/**
	 * What follows the mouse, drawn on top of the data
	 */
	private void paintOverlay(Graphics2D g2) {
		if( toolTipLocation != null && selectPoint == null ) {
			//toolTipLocation = new Point(x-30,y-30);
			int x = toolTipLocation.x+30;
			int y = toolTipLocation.y+30;

			g2.setColor(Color.black);
			g2.setStroke(new BasicStroke(1.0f));

			g2.drawLine(x, ypad, x, ylimit);
			g2.drawLine(xpad, y, xlimit, y);

		}


		if( marker != null ) {
			g2.setColor(Color.orange);
			g2.drawOval(marker.x-5, marker.y-5, 10, 10);
		}

	}



	@Override
	public void paint(Graphics g1) {
		if( getWidth() <= 0 || getHeight() <= 0 ) {
			return;
		}


		Graphics2D g2 = (Graphics2D) g1;
		// for what is drawn where the mouse is, whatever the zoom
		Graphics2D screen = (Graphics2D) g2.create();
		// while it is being dragged, draw a quarter of the pixels so that it keeps up
		double pixelScale = movePoint != null ? 1 : pixelScale(g2.getTransform().getScaleX());
		int width = getWidth();
		int height = getHeight();
		int x = origin.x;
		int y = origin.y;
		if( touchPoint != null ) {
			if( movePoint != null ) {
				x -= touchPoint.x-movePoint.x;
				y -= touchPoint.y-movePoint.y;
			} 
		}  

		if( selected != null ) {
			// the panel may have shrunk since the area was selected
			Rectangle2D.Double inside = new Rectangle2D.Double();
			Rectangle2D.intersect(selected, new Rectangle(0, 0, width, height), inside);
			selected = inside;
		}
		// where each part of the chart goes on the panel
		AffineTransform zoom = new AffineTransform();
		Rectangle2D.Double area = null;
		if( selected != null && selected.width>0 && selected.height>0) {
			area = pannedSelection();
			zoom.scale(width/area.getWidth(), height/area.getHeight());
			zoom.translate(-area.x, -area.y);
		} else {
			selected = null;
			zoom.translate(x, y);
			zoom.scale(scale, scale);
		}
		BufferedImage img = chartImage(pixelScale, zoom);


		//System.out.println("drag="+x+","+y+" zoom="+zoomPoint+" touch="+touchPoint);


		g2.drawImage(img, 0, 0, width, height, 0, 0, pixels(width, pixelScale), pixels(height, pixelScale), null);

		// the crosshair and tools are placed on the chart, so they follow the zoom
		Graphics2D overlay = (Graphics2D) g2.create();
		try {
			overlay.transform(zoom);
			overlay.clip(area != null ? area : new Rectangle(0, 0, width, height));
			paintOverlay(overlay);
			if( tool != null ) {
				tool.draw(overlay);
			}
		} finally {
			overlay.dispose();
		}

		if( touchPoint != null ) {
			if( selectPoint != null ) {
				screen.setColor(Color.black);
				// a rectangle with a negative size is not drawn, so start at the top left
				screen.draw3DRect(Math.min(touchPoint.x, selectPoint.x), Math.min(touchPoint.y, selectPoint.y),
						Math.abs(selectPoint.x-touchPoint.x), Math.abs(selectPoint.y-touchPoint.y), true);
			} 
		}
		screen.dispose();


	}


	private static double[] evenValues(double min, double range, int parts) {
		double[] values = new double[parts+1];
		for (int idx = 0; idx <= parts; idx++) {
			values[idx] = range * (idx*(1.0/parts)) + min;
		}
		return values;
	}

	private void paintXAxis(Graphics2D g2) {
		int numLines = 10;
		double minX = dataset.getMinX();
		double maxX = dataset.getMaxX();
		double range = (maxX-minX);

				g2.setColor(Color.gray);
		g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_SQUARE,BasicStroke.JOIN_MITER,1.0f,new float[] { 8.0f, 3.0f, 2.0f, 3.0f },0.0f));

		// a log scale keeps equal parts: round numbers would be round logs
		double[] values = dataset.isLogScale()
				? evenValues(minX, range, numLines)
				: xrenderer.getAxisValues(minX, maxX, numLines);
		for(double val : values) {
			// on a log scale the axis values are logs
			double real = dataset.isLogScale() ? Math.exp(val) : val;
			int x = dataset.getPointFromValue(real, xlimit,minX, maxX, xpad)+xpad;
			xrenderer.render(g2, x, ylimit, real);
		}
	}

	private void paintYAxis(Graphics2D g2) {
		double maxY = dataset.getMaxY();
		double minY = dataset.getMinY();

				// grid lines
		g2.setColor(Color.gray);
		g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_SQUARE,BasicStroke.JOIN_MITER,1.0f,new float[] { 8.0f, 3.0f, 2.0f, 3.0f },0.0f));
		int numLines = 10;

		double range = (maxY-minY);

		double[] values = dataset.isLogScale()
				? evenValues(minY, range, numLines)
				: yrenderer.getAxisValues(minY, maxY, numLines);
		// bars are centered on their x, so the first one reaches left of the data
		int left = xpad-barOverhang();

		for(double val : values) {
			double real = dataset.isLogScale() ? Math.exp(val) : val;
			int yy = dataset.getPointFromValue(real, ylimit,minY, maxY, ypad);
			int y = ylimit-yy;
			g2.drawLine(left, y,xlimit, y);
			yrenderer.render(g2, left, y, real);
		}

	}

		/**
	 * How far left of the first sample the widest visible bar reaches, with a
	 * little space; 0 without bars
	 */
	private int barOverhang() {
		int overhang = 0;
		for (ISeries s : dataset.getSeries()) {
			if( s instanceof BarSeries && s.isVisable() ) {
				overhang = Math.max(overhang, ((BarSeries)s).getBarWidth()/2+3);
			}
		}
		return overhang;
	}

	private void paintLedgend(Graphics2D g) {
		// a copy, in case a series is added while drawing
		List<ISeries> list = new ArrayList<>(dataset.getSeries());

		legend = new XLabel[list.size()];
		if( list != null && list.size()>0) {
			//  divide the width with the names;
			int w = getWidth();
			int iconSize = 10;
			int pad = 2;
			FontMetrics fm = g.getFontMetrics();

			int legendSize = 0;
			for(ISeries s : list) {
				legendSize+= iconSize+pad+fm.getStringBounds(s.getName(), g).getWidth()+pad;
			}

			int center = w/2;
			int start = center - (legendSize/2);
			int y = getHeight()-fm.getDescent()-9;
			int fontH = fm.getHeight();
			int idx = 0;

			g.setStroke(new BasicStroke(1.0f));

			for(ISeries s : list) {
				String name = s.getName();
				if( s.isVisable()) {
					g.setColor(dataset.getColorForSeries(name));
				} else {
					g.setColor(Color.lightGray);
				}
				// a series added straight to getSeries() has no icon
				if( s.getSampleIconRendere() != null ) {
					MyShape icon = s.getSampleIconRendere().getIcon();
					icon.draw(g, start, y-(iconSize/2), 8);
				}
				//  put the label below the y point and centered on the x line
				g.setColor(Color.black);
				g.drawString(name, start+iconSize+pad , y);
				int end = (int) (start+iconSize+(pad*5)+fm.getStringBounds(name, g).getWidth());
				Rectangle rect = new Rectangle(start-(iconSize/2), y-fm.getAscent()-6, end-start, fontH+12);
				XLabel l = new XLabel(s,rect);
				legend[idx++] = l;
				g.setColor(Color.ORANGE);
				g.drawRect(rect.x,rect.y,rect.width,rect.height);
				start = end;
			}
		}

	}

	public static void main(String [] args) {

		final JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


		//ISeries s = createDateSeries("Test");

		IDataset dds = new Dataset();
		//dds.addSeries(s);

		double keys [] = {1.630550168689E12,1.630551968689E12,1.630553468689E12,1.630554128689E12,1.630555868689E12,1.630558328689E12,1.630558808689E12,1.630559408689E12,1.630560488689E12,1.630560788689E12,1.630562468689E12,1.630562768689E12,1.630564868689E12,1.630566368689E12,1.630567328689E12,1.630568168689E12,1.630568648689E12};
		ISample values [] = {new DoubleSample(300.0),new DoubleSample(362.0),
				new DoubleSample(357.0),new DoubleSample(244.0),new DoubleSample(53.0),
				new DoubleSample(302.0),new DoubleSample(10.0),new DoubleSample(318.0),
				new DoubleSample(190.0),new DoubleSample(107.0),new DoubleSample(276.0),
				new DoubleSample(89.0),new DoubleSample(180.0),new DoubleSample(31.0),new DoubleSample(221.0),
				new DoubleSample(277.0),new DoubleSample(242.0)};
		dds.addSeries(new Series("test", keys, values));

		//dds.addSeries(createHiLoSeries("HiLo"));

		//dds.addSeries(createSeries("Test2"));

		/*
		dds.addSeries(createSeries("Test2"));

		dds.addSeries(new BarSeries("Test3",
				new double [] {100   ,110 ,250 ,310 ,302 ,357 ,491 },
				new double [] {82,91,200,120,130,140,150 }
				));

		dds.addSeries(createSeries("Test4"));
		dds.addSeries(createSeries("Test5"));
		dds.addSeries(createSeries("Test6"));
		dds.addSeries(createSeries("Test7"));
		dds.addSeries(createSeries("Test8"));
		dds.addSeries(createSeries("Test9"));
		dds.addSeries(createSeries("Test10"));
		 */


		ChartPanel chart = new ChartPanel();
		chart.setDataset(dds);
		chart.setXLabelRenderer(new TimeXLabelRenderer());
		chart.setYLabelRenderer(new CurrencyYLabelRenderer());
		chart.setShowSampleValue(false);
		chart.setShowIcon(false);
		frame.getContentPane().add(chart);

		frame.pack();
		frame.setLocationRelativeTo(null);
		SwingUtilities.invokeLater(new Runnable() {

			@Override
			public void run() {
				frame.setVisible(true);
			}
		});
	}

	@SuppressWarnings("unused")
	private static ISeries createDateSeries(String name) {
		//SimpleDateFormat fmt = new SimpleDateFormat("yyyy-dd-MM HH:mm");
		ISeries ret = new Series(name);
		Random ra = new Random();
		//  how many samples
		int len = ra.nextInt(20);
		while(len < 10 ) {
			len = ra.nextInt(20);
		}

		Calendar cal = Calendar.getInstance();

		for(int idx=0; idx < len; idx++ ) {
			int y = ra.nextInt(500);
			int minutes = ra.nextInt(50);
			cal.add(Calendar.MINUTE, minutes);

			ret.addSample(cal.getTimeInMillis(),y);
		}
		Map<Double, ISample> samples = ret.getSamples();

		for(Double key : samples.keySet()) {
			System.out.print(""+key+",");
		}
		System.out.println();
		for(ISample key : samples.values()) {
			System.out.print(""+key.asDouble()+",");
		}

		return ret;
	}

	public XLabel[] getLegend() {
		return legend;
	}

	public void setLegend(XLabel[] legend) {
		this.legend = legend;
	}


	public boolean isShowAxis() {
		return showAxis;
	}

	public void setShowAxis(boolean showAxis) {
		chartImageCurrent = false;
		this.showAxis = showAxis;
	}

	public boolean isShowIcon() {
		return showIcon;
	}

	public void setShowIcon(boolean showIcon) {
		chartImageCurrent = false;
		this.showIcon = showIcon;
	}

	public Point getSelectPoint() {
		return selectPoint;
	}

	public void setSelectPoint(Point selectPoint) {
		this.selectPoint = selectPoint;
	}

	public void addTool(LineTool tool) {
		// puts the cursor back first, so the new tool does not remember the old tool's
		closeTool();
		this.tool = tool;
		tool.init(this);

	}

	public void closeTool() {
		if( tool != null ) {
			tool.close();
			tool = null;
			repaint();
		}

	}
}
