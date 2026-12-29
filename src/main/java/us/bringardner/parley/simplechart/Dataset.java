package us.bringardner.parley.simplechart;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.ImageIcon;

import us.bringardner.parley.simplechart.shape.Circle;
import us.bringardner.parley.simplechart.shape.MyShape;
import us.bringardner.parley.simplechart.shape.Polygon;
import us.bringardner.parley.simplechart.shape.Rectangle;
import us.bringardner.parley.simplechart.shape.Star;
import us.bringardner.parley.simplechart.shape.StarBurst;
import us.bringardner.parley.simplechart.shape.Triangle;

public class Dataset implements IDataset  {
	public static Color defaultColors[] = {
			Color.blue,
			Color.black,
			Color.red,

			Color.cyan,
			Color.magenta,
			Color.orange,
			Color.pink,
			Color.green,
			Color.yellow,
	};

	public static MyShape icons [] = {
			new Rectangle(),
			new Circle(),
			new Triangle(),
			new Star(),
			new StarBurst(),
			new Polygon(),

	};

	private static ImageIcon[] shapsAsIcon;

	public static ImageIcon[] getShapsAsIcon() {
		if( shapsAsIcon == null ) {
			synchronized (icons) {
				if( shapsAsIcon == null ) {
					ImageIcon[] ret = new ImageIcon[icons.length];

					for (int idx = 0; idx < ret.length; idx++) {
						BufferedImage bufferedImage = new BufferedImage(20, 20,BufferedImage.TYPE_4BYTE_ABGR);
						Graphics2D g = (Graphics2D) bufferedImage.getGraphics();

						g.setColor(Color.blue);
						MyShape icon = icons[idx];

						icon.draw(g,10,10,10);
						g.dispose();
						//icon.draw(g, start, y-(iconSize/2), 8);
						ImageIcon imageIcon = new ImageIcon(bufferedImage);
						ret [ idx] = imageIcon;
					}
					shapsAsIcon = ret;
				}					
			}
		}

		return shapsAsIcon;
	}


	private Color colors[] = defaultColors;
	private List<ISeries> series;
	private double maxX;
	private double maxY;
	private double minX;
	private double minY;
	private int maxSampleSize = -1;
	private boolean logarithm=false;
	private boolean logScale=false;
	private Integer iconSize = null;


	public Dataset() {
		// series can be added while the chart is being drawn
		series = new CopyOnWriteArrayList<>();
	}


	@Override
	public void removOverflow() {
		if( maxSampleSize <= 0) {
			return;
		}
		// each series keeps its own newest samples
		for (ISeries s : series) {
			synchronized (s) {
				int excess = s.size()-maxSampleSize;
				if( excess > 0 ) {
					Iterator<Double> it = s.getSamples().keySet().iterator();
					double last = it.next();
					while(--excess > 0) {
						last = it.next();
					}
					s.removeSamplesUpTo(last);
				}
			}
		}
	}

	@Override
	public void calculateMaxValues() {
		double highX = Double.NEGATIVE_INFINITY;
		double highY = Double.NEGATIVE_INFINITY;
		double lowX = Double.POSITIVE_INFINITY;
		double lowY = Double.POSITIVE_INFINITY;
		boolean bars = false;
		for (ISeries s : series) {
			if( s.isVisable() && s.size() > 0) {
				highX = Math.max(highX, s.getXMax());
				highY = Math.max(highY, s.getYMax());
				lowX = Math.min(lowX, s.getMinX());
				lowY = Math.min(lowY, s.getMinY());
				bars |= s instanceof BarSeries;
			}
		}

		if( highX == Double.NEGATIVE_INFINITY) {
			// nothing to show
			logScale = false;
			minX = minY = 0;
			maxX = maxY = 100;
			return;
		}

		// A log scale only works when every value is above zero
		logScale = logarithm && lowX > 0 && lowY > 0;
		if( logScale ) {
			highX = Math.log(highX);
			highY = Math.log(highY);
			lowX = Math.log(lowX);
			lowY = Math.log(lowY);
		} else if( bars ) {
			// bars are measured from zero
			lowY = Math.min(lowY, 0);
			highY = Math.max(highY, 0);
		}

		// Identical values go in the middle of the chart
		if( highX - lowX <= 100_000*Math.ulp(Math.max(Math.abs(highX), Math.abs(lowX))) ) {
			double room = logScale ? 0.5 : Math.max(Math.abs(highX)*0.1, 1);
			highX += room;
			lowX -= room;
		}
		if( highY == lowY ) {
			double room = logScale ? 0.5 : Math.max(Math.abs(highY)*0.1, 1);
			highY += room;
			lowY -= room;
		}
		if( logScale && bars ) {
			// leave the smallest bar some height
			lowY -= (highY-lowY)*0.05;
		}

		maxX = highX;
		maxY = highY;
		minX = lowX;
		minY = lowY;
	}

	/**
	 * True when the values are actually being drawn on a log scale
	 */
	@Override
	public boolean isLogScale() {
		return logScale;
	}

	public static Color[] getDefaultColors() {
		return defaultColors;
	}

	public static void setDefaultColors(Color[] defaultColors) {
		Dataset.defaultColors = defaultColors;
	}

	public static MyShape[] getIcons() {
		return icons;
	}

	public static void setIcons(MyShape[] icons) {
		Dataset.icons = icons;
	}


	@Override
	public Color[] getColors() {
		return colors;
	}


	@Override
	public void setColors(Color[] colors) {
		this.colors = colors;
	}


	@Override
	public List<ISeries> getSeries() {
		return series;
	}

	

	@Override
	/**
	 * Replace all the series. The list is copied, so change it afterwards with
	 * addSeries or getSeries. A series keeps its own color and icon, and is given
	 * them if it has none.
	 */
	public void setSeries(List<ISeries> newSeries) {
		List<ISeries> copy = new ArrayList<>(newSeries);
		for (int idx = 0; idx < copy.size(); idx++) {
			ISeries s = copy.get(idx);
			if( s.getSampleIconRendere() == null ) {
				s.setSampleIconRendere(iconFor(idx));
			}
			if( s.getColor() == null ) {
				s.setColor(colorFor(idx));
			}
			if( iconSize != null) {
				s.setIconSize(iconSize);
			}
			if( maxSampleSize > 0 ) {
				s.setMaxSampleCount(maxSampleSize);
			}
		}
		// still safe to add series while the chart is being drawn
		series = new CopyOnWriteArrayList<>(copy);
	}

	public ISeries getSeiresByName(String name) {
		for(ISeries s : series) {
			if( name.equals(s.getName())) {
				return s;
			}
		}
		return null;
	}

	@Override
	public boolean isLogarithm() {
		return logarithm;
	}


	@Override
	public void setLogarithm(boolean log) {
		this.logarithm = log;
	}


	@Override
	public double getMinX() {
		return minX;
	}


	@Override
	public double getMinY() {
		return minY;
	}


	@Override
	public double getMaxX() {
		return maxX;
	}


	@Override
	public double getMaxY() {
		return maxY;
	}


	@Override
	public void addSeries(ISeries s) {
		// a series keeps an icon and a color of its own
		if( s.getSampleIconRendere() == null ) {
			s.setSampleIconRendere(iconFor(series.size()));
		}
		series.add(s);
		if( s.getColor() == null ) {
			s.setColor(colorFor(series.size()-1));
		}
		if( iconSize != null) {
			s.setIconSize(iconSize);
		}
		if( maxSampleSize > 0 ) {
			s.setMaxSampleCount(maxSampleSize);
		}
	}


	private IconRenderer iconFor(int index) {
		return new DefaultSampleIconRenderer(icons[index % icons.length]);
	}

	private Color colorFor(int index) {
		return colors[(index+1) % colors.length];
	}


	@Override
	public void render(Graphics2D g2, int xlimit, int xpad, int ylimit, int ypad,boolean showValue ,boolean showIcon) {
		double maxX = getMaxX();
		double maxY = getMaxY();
		double minX = getMinX();
		double minY = getMinY();

		for (ISeries s : series) {
			if( s.isVisable() ) {
				s.render(this,g2,minX,maxX, minY,maxY,xlimit,xpad,ylimit,ypad,showValue,showIcon);
			}
		}
	}


	@Override
	public int getPointFromValue(double val,int limit,double minVal, double maxVal,int pad) {
		double maxx = limit - pad;
		double len = maxVal-minVal;
		double perc = maxx /len;
		if( logScale ) {
			val = Math.log(val);
		}

		double ret = (val-minVal) * perc;

		return (int) ret;
	}

	@Override
	public double getValForPoint(int point,double limit,double minVal, double maxVal,double pad) {
		double maxx = limit - pad;
		double perc = maxx / (maxVal-minVal);
		double ret = point / perc + minVal;
		if( logScale ) {
			ret = Math.exp(ret);
		}
		return ret;
	}


	@Override
	public Color getColorForSeries(String name) {
		Color ret = null;
		for(int idx=0,sz=series.size();ret == null && idx < sz; idx++ ) {
			if( series.get(idx).getName().equals(name)) {
				ret = series.get(idx).getColor();
			}
		}

		return ret;
	}


	@Override
	public int getMaxSampleSize() {
		return maxSampleSize;
	}


	@Override
	public void setMaxSampleSize(int maxSampleCount) {
		this.maxSampleSize = maxSampleCount;
		for (ISeries s : series) {
			s.setMaxSampleCount(maxSampleCount);
		}
	}


	@Override
	public void setIconSize(int sz) {
		iconSize = sz;
		for(ISeries s : getSeries()) {
			s.setIconSize(sz);
		}		
	}


	

}
