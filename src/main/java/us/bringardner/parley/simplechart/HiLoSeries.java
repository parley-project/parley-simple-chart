package us.bringardner.parley.simplechart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public class HiLoSeries implements ISeries {
	
	public static class HiLoSample implements ISample {
		double low;
		double high;
		double price;
		
		public HiLoSample(double low, double price, double high) {
			this.low = low;
			this.price = price;
			this.high = high;
		}

		@Override
		public double asDouble() {
			return price;
		}

		@Override
		public Object asObject() {
			return this;
		}

		@Override
		public void render(IDataset dataset, Graphics2D g2, double x, double y, double minX, double maxX, double minY,
				double maxY, int xlimit, int xpad, int ylimit, int ypad, boolean showValue, boolean showIcon) {
			// TODO Auto-generated method stub
			
		}

	
		
		
	}
	
	private String name;
	private TreeMap<Double,HiLoSample> samples = new TreeMap<>(); 
	private LabelRenderer sampleLabelRenderer= new DefaultSampleLabelRenderer();
	private IconRenderer sampleIconRendere = null;
	private Color color;
	private Color background;
	private double maxX = Double.NEGATIVE_INFINITY;
	private double maxY = Double.NEGATIVE_INFINITY;
	private double minX = Double.MAX_VALUE;
	private double minY = Double.MAX_VALUE;
	private int maxSampleCount = -1;
	// a dropped sample had the highest or lowest value, so the limits need working out
	private boolean limitsStale;
	
	
	private boolean visable = true;
	private boolean drawLine = true;
	private boolean showIconOverride = false;
	private boolean showValueOverride = false;
	private boolean keepDuplicateX = false;
	private double strokeWidth=1;
	
	
	public HiLoSeries(String name) {
		setName(name);
	}

	
	public HiLoSeries(String name, double[] ds, double[] ds2) {
		this(name);
		for (int idx = 0; idx < ds.length; idx++) {
			addSample(ds[idx], ds2[idx]);
		}
	}

	
	
	public int getMaxSampleCount() {
		return maxSampleCount;
	}


	@Override
	public synchronized void setMaxSampleCount(int maxSampleCount) {
		this.maxSampleCount = maxSampleCount;
		dropExcess();
	}

	private void dropExcess() {
		if( maxSampleCount <= 0 || samples.size() <= maxSampleCount ) {
			return;
		}
		while( samples.size() > maxSampleCount ) {
			HiLoSample s = samples.pollFirstEntry().getValue();
			// worked out when next asked for, not for every sample added
			limitsStale |= s.high >= maxY || s.low <= minY;
		}
		minX = samples.firstKey();
	}

	private void updateLimits() {
		if( limitsStale ) {
			calculateMaxValues();
		}
	}


	public boolean isShowIconOverride() {
		return showIconOverride;
	}


	public void setShowIconOverride(boolean showIconOverride) {
		this.showIconOverride = showIconOverride;
	}


	public boolean isShowValueOverride() {
		return showValueOverride;
	}


	public void setShowValueOverride(boolean showValueOverride) {
		this.showValueOverride = showValueOverride;
	}


	public boolean isKeepDuplicateX() {
		return keepDuplicateX;
	}

	/**
	 * By default a new sample replaces one with the same x. Set this to keep them all.
	 */
	public void setKeepDuplicateX(boolean keepDuplicateX) {
		this.keepDuplicateX = keepDuplicateX;
	}

	public boolean isDrawLine() {
		return drawLine;
	}


	public void setDrawLine(boolean drawLine) {
		this.drawLine = drawLine;
	}


	public boolean isVisable() {
		return visable;
	}


	public void setVisable(boolean visable) {
		this.visable = visable;
	}


	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public synchronized Map<Double, ISample> getSamples() {
		return Collections.unmodifiableSortedMap(new TreeMap<Double, ISample>(samples));
	}
	
	public synchronized void setSamples(Map<Double, ISample> newSamples) {
		// checked before clearing, so a bad sample leaves the old ones alone
		for (Map.Entry<Double, ISample> entry : newSamples.entrySet()) {
			HiLoSample s = toHiLo(entry.getValue());
			Series.requireFinite(entry.getKey(), s.low, s.price, s.high);
		}
		clear();
		
		for (Map.Entry<Double, ISample> entry : newSamples.entrySet()) {
			addSample(entry.getKey(),entry.getValue());
		}
	}
	
	
	
	
	public IconRenderer getSampleIconRendere() {
		return sampleIconRendere;
	}


	public void setSampleIconRendere(IconRenderer sampleIconRendere) {
		this.sampleIconRendere = sampleIconRendere;
	}


	public LabelRenderer getSampleLabelRenderer() {
		return sampleLabelRenderer;
	}
	
	public void setSampleLabelRenderer(LabelRenderer sampleLabelRenderer) {
		this.sampleLabelRenderer = sampleLabelRenderer;
	}
	
	public Color getColor() {
		return color;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public Color getBackground() {
		return background;
	}

	public void setBackground(Color background) {
		this.background = background;
	}

	public synchronized void clear() {
		samples.clear();
		limitsStale = false;
		maxX = Double.NEGATIVE_INFINITY; 
		maxY = Double.NEGATIVE_INFINITY; 
		minX = Double.MAX_VALUE;
		minY = Double.MAX_VALUE;
	}
	
	public HiLoSeries addSample(double x,double lo, double price, double hi) {
		return addSample(x, new HiLoSample(lo,price,hi));
	}
	/**
	 * A single value is a sample whose low, price and high are the same
	 */
	private static HiLoSample toHiLo(ISample sample) {
		if (sample instanceof HiLoSample) {
			return (HiLoSample) sample;
		}
		if (sample instanceof DoubleSample) {
			double value = sample.asDouble();
			return new HiLoSample(value, value, value);
		}
		throw new IllegalArgumentException("A HiLoSeries can not hold "+sample);
	}

	public synchronized HiLoSeries addSample(double x, ISample y) {
		HiLoSample s = toHiLo(y);
		Series.requireFinite(x, s.low, s.price, s.high);
		if( keepDuplicateX ) {
			x = Series.freeKey(samples, x);
		}
		samples.put(x,s);
		maxX = Math.max(maxX, x);
		maxY = Math.max(maxY, s.high);
		minX = Math.min(minX, x);
		minY = Math.min(minY, s.low);
		dropExcess();

		return this;
	}

	
	public double getMaxX() {
		return size() == 0 ? 0 : maxX;
	}


	public synchronized double getMaxY() {
		updateLimits();
		return size() == 0 ? 0 : maxY;
	}


	public double getMinX() {
		return minX;
	}


	public synchronized double getMinY() {
		updateLimits();
		return minY;
	}


	public double getXMax() {
		return size() == 0 ? 0 : maxX;
	}
	public synchronized double getYMax() {
		updateLimits();
		return size() == 0 ? 0 : maxY;
	}

	public int size() {
		return samples.size();
	}
	

	private synchronized Map<Double, HiLoSample> snapshot() {
		return new TreeMap<>(samples);
	}

	public void render(IDataset dataset, Graphics2D g2, 
			double minX, double maxX,double minY, double maxY, int xlimit, int xpad, int ylimit,int ypad,
			boolean showValue,boolean showIcon) {
		
		if( color != null ) {
			g2.setColor(color);
		}
		if( background != null ) {
			g2.setBackground(background);
		}
		
		g2.setStroke(new BasicStroke((float) strokeWidth));
		Point last = null;
		
		
		for(Map.Entry<Double, HiLoSample> sample : snapshot().entrySet()) {
			double  xval = sample.getKey();
			HiLoSample s = sample.getValue();
			double  yval = s.price;

			int x  = dataset.getPointFromValue(xval, xlimit,minX,maxX, xpad)+xpad;
			int yy = dataset.getPointFromValue(yval, ylimit,minY,maxY, ypad);
			int y  = ylimit-yy;

			Point p = new Point(x,y);
			if( last != null && drawLine) {
				g2.drawLine(last.x,last.y,p.x,p.y);
			}
			// every sample has its high and low, with or without the line
			int hiy = ylimit-dataset.getPointFromValue(s.high, ylimit,minY,maxY, ypad);
			int loy = ylimit-dataset.getPointFromValue(s.low, ylimit,minY,maxY, ypad);
			g2.drawLine(p.x, hiy, p.x, loy);
			g2.drawLine(p.x-4, hiy, p.x+4, hiy);
			g2.drawLine(p.x-4, loy, p.x+4, loy);
			
			if( showValue || showValueOverride) {
				//sampleLabelRenderer.render(g2, x, y, yval);
			}
			if( showIcon || showIconOverride) {
				//sampleIconRendere.render(g2, x, y);
			}
			
			last = p;
		}
	}


	@Override
	public void setStrokeWidth(double w) {
		strokeWidth = w;
		
	}


	@Override
	public double getStrokeWidth() {
		return strokeWidth;
	}


	@Override
	public synchronized void calculateMaxValues() {
		maxX = Double.NEGATIVE_INFINITY;
		maxY = Double.NEGATIVE_INFINITY;
		minX = Double.MAX_VALUE;
		minY = Double.MAX_VALUE;
		limitsStale = false;
		for (Map.Entry<Double, HiLoSample> entry : samples.entrySet()) {
			maxX = Math.max(maxX, entry.getKey());
			maxY = Math.max(maxY, entry.getValue().high);
			minX = Math.min(minX, entry.getKey());
			minY = Math.min(minY, entry.getValue().low);
		}
	}

	@Override
	public synchronized void removeSamplesUpTo(double x) {
		// getSamples() is a copy, so remove from the samples themselves
		samples.headMap(x, true).clear();
		calculateMaxValues();
	}
	

	@Override
	public ISeries addSample(double x, double y) {
		return addSample(x, new DoubleSample(y));
	}


	@Override
	public double getSlope(int size) {
		// TODO Auto-generated method stub
		return 0;
	}


	@Override
	public double getYIntercept(int size) {
		// TODO Auto-generated method stub
		return 0;
	}


	@Override
	public double getProjectedY(int size, double x) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void setIconSize(int sz) {
		getSampleIconRendere().setIconSize(sz);
		
	}


	@Override
	public int getIconSize() {
		return getSampleIconRendere().getIconSize();
	}


	

}
