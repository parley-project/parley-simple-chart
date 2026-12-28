package us.bringardner.parley.simplechart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

public class Series  implements ISeries {
	private String name;
	private TreeMap<Double,ISample> samples = new TreeMap<>(); 
	private LabelRenderer sampleLabelRenderer= new DefaultSampleLabelRenderer();
	private IconRenderer sampleIconRendere = null;
	private Color color;
	private Color background;
	private double maxX = Double.NEGATIVE_INFINITY;
	private double maxY = Double.NEGATIVE_INFINITY;
	private double minX = Double.MAX_VALUE;
	private double minY = Double.MAX_VALUE;
	

	private boolean visable = true;
	private boolean drawLine = true;
	private boolean showIconOverride = false;
	private boolean showValueOverride = false;
	private boolean keepDuplicateX = false;
	private double strokeWidth=1;
	private int maxSampleCount = -1;
	// a dropped sample had the highest or lowest y, so the limits need working out
	private boolean limitsStale;

	private Double slope;
	private Double yIntecept;
	private double trendSize=0;


	public static void main(String[] args) {
		//https://www.wallstreetmojo.com/regression-formula/
		Series s = new Series("Test");
		for (int idx = 0; idx < 5; idx++) {
			s.addSample(34.86+idx,new DoubleSample(43));

		}
		@SuppressWarnings("unused")
		double t = s.getSlope(3000);
		double y = s.getProjectedY(5, 6);
		System.out.println(" y="+y);
		System.exit(0);

		s = new Series("Test");
		s.addSample(34.86,43.04);
		s.addSample(42.58,51.88);
		s.addSample(71.73,88.55);
		s.addSample(110.77,130.69);
		s.addSample(259.95,314.17);

		t = s.getSlope(3000);
		y = s.getProjectedY(3, 4);
		//System.out.println("slope="+t+" y="+y);
		System.out.println();
		s = new Series("Test");
		s.addSample(6.25,4.03);
		s.addSample(6.5,4.02);
		s.addSample(6.5,4.02);
		s.addSample(6,4.04);
		s.addSample(6.25,4.03);
		s.addSample(6.25,4.03);


		t = s.getSlope(3000);
		y = s.getProjectedY(3, 4);
		//System.out.println("slope="+t+" y="+y);
		System.out.println();
	}


	public Series(String name) {
		setName(name);
	}


	public Series(String name, double[] x, ISample[] y) {
		this(name);
		for (int idx = 0; idx < x.length; idx++) {
			addSample(x[idx], y[idx]);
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
			double y = samples.pollFirstEntry().getValue().asDouble();
			// worked out when next asked for, not for every sample added
			limitsStale |= y >= maxY || y <= minY;
		}
		minX = samples.firstKey();
		slope = null;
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
		return Collections.unmodifiableSortedMap(new TreeMap<>(samples));
	}

	@Override
	public synchronized void removeSamplesUpTo(double x) {
		samples.headMap(x, true).clear();
		calculateMaxValues();
	}

	public synchronized void setSamples(Map<Double, ISample> newSamples) {
		// copied first: newSamples may be the map returned by getSamples()
		Map<Double, ISample> copy = new TreeMap<>(newSamples);
		// checked before clearing, so a bad sample leaves the old ones alone
		for (Map.Entry<Double, ISample> entry : copy.entrySet()) {
			requireFinite(entry.getKey(), entry.getValue().asDouble());
		}
		clear();

		for (Map.Entry<Double, ISample> entry : copy.entrySet()) {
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
		slope = null;
		samples.clear();
		limitsStale = false;
		maxX = Double.NEGATIVE_INFINITY; 
		maxY = Double.NEGATIVE_INFINITY; 
		minX = Double.MAX_VALUE;
		minY = Double.MAX_VALUE;
	}



	/**
	 * The key to store a new sample under when duplicates are kept: a second sample
	 * with the same x gets the next free number above x, a difference too small to see.
	 */
	static double freeKey(TreeMap<Double,?> samples, double x) {
		if( !samples.containsKey(x) ) {
			return x;
		}
		// Samples sharing an x sit next to each other, so search for the end of
		// the group in growing steps and then narrow it down
		long used = 0;
		long free = 1;
		while( samples.containsKey(stepsAbove(x, free)) ) {
			used = free;
			free *= 2;
		}
		while( free-used > 1 ) {
			long mid = (used+free)/2;
			if( samples.containsKey(stepsAbove(x, mid)) ) {
				used = mid;
			} else {
				free = mid;
			}
		}
		return stepsAbove(x, free);
	}

	/**
	 * The number that is the given count of the smallest possible steps above x
	 */
	private static double stepsAbove(double x, long steps) {
		if( x == 0 ) {
			return steps * Double.MIN_VALUE;
		}
		long bits = Double.doubleToLongBits(x);
		return Double.longBitsToDouble(x > 0 ? bits+steps : bits-steps);
	}

	/**
	 * NaN or an infinite value would spoil the limits of the whole chart
	 */
	static void requireFinite(double... values) {
		for (double value : values) {
			if( !Double.isFinite(value) ) {
				throw new IllegalArgumentException("A sample value can not be "+value);
			}
		}
	}

	public synchronized Series addSample(double x, ISample yVal) {
		double y=yVal.asDouble();
		requireFinite(x, y);

		slope = null;;
		if( keepDuplicateX ) {
			x = freeKey(samples, x);
		}
		samples.put(x,yVal);
		maxX = Math.max(maxX, x);
		maxY = Math.max(maxY, y);
		minX = Math.min(minX, x);
		minY = Math.min(minY, y);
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

	private void updateLimits() {
		if( limitsStale ) {
			calculateMaxValues();
		}
	}

	public int size() {
		return samples.size();
	}


	/**
	 * A copy of the samples, safe to loop over while another thread adds more
	 */
	protected synchronized Map<Double, ISample> snapshot() {
		return new TreeMap<>(samples);
	}

	@Override
	public void render(IDataset dataset, Graphics2D g2,double minX, double maxX,double minY, double maxY, int xlimit, int xpad, int ylimit,int ypad,boolean showValue,boolean showIcon) {
		
		
		if( color != null ) {
			g2.setColor(color);
		}
		if( background != null ) {
			g2.setBackground(background);
		}

		g2.setStroke(new BasicStroke((float) strokeWidth));

		// Many samples can share one column of pixels. The line through them covers
		// that column from the highest to the lowest, so it is drawn once per column,
		// and an icon or a label once per point.
		boolean started = false;
		boolean several = false;
		int column = 0;
		int top = 0;
		int bottom = 0;
		int lastY = 0;
		Set<Integer> marked = new HashSet<>();

		for(Map.Entry<Double, ISample> sample : snapshot().entrySet()) {
			double  xval = sample.getKey();
			double  yval = sample.getValue().asDouble();

			int x  = dataset.getPointFromValue(xval, xlimit,minX,maxX, xpad)+xpad;
			int yy = dataset.getPointFromValue(yval, ylimit,minY,maxY, ypad);
			int y  = ylimit-yy;

			if( started && x == column ) {
				several = true;
				top = Math.min(top, y);
				bottom = Math.max(bottom, y);
			} else {
				if( started && drawLine) {
					if( several ) {
						g2.drawLine(column,top,column,bottom);
					}
					g2.drawLine(column,lastY,x,y);
				}
				started = true;
				several = false;
				column = x;
				top = bottom = y;
				marked.clear();
			}
			lastY = y;

			if( marked.add(y) ) {
				if( showValue || showValueOverride) {
					sampleLabelRenderer.render(g2, x, y, yval);
				}
				if( (showIcon || showIconOverride) && sampleIconRendere != null ) {
					sampleIconRendere.render(g2, x, y);
				}
			}
			sample.getValue().render(dataset,g2,x,y,minX,maxX,minY,maxY,xlimit,xpad,ylimit,ypad, showValue,showIcon);
		}
		if( several && drawLine) {
			g2.drawLine(column,top,column,bottom);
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
		slope = null;
		limitsStale = false;

		for(Entry<Double, ISample> e : samples.entrySet() ) {
			double x = e.getKey();
			double y = e.getValue().asDouble();

			maxX = Math.max(maxX, x);
			maxY = Math.max(maxY, y);
			minX = Math.min(minX, x);
			minY = Math.min(minY, y);

		}

	}


	@Override
	public ISeries addSample(double x, double y) {		
		return this.addSample(x, new DoubleSample(y));
	}


	/**
	 * The slope of the line between the last sample and the one size samples from
	 * the end, or 0 when there are not two samples to compare or they share one x
	 */
	public synchronized double getSlope(int size) {
		if( slope==null || size != trendSize) {
			calcSlope(size);
		}
		return slope;
	}

	public synchronized double getYIntercept(int size) {
		if( slope==null || size != trendSize) {
			calcSlope(size);
		}
		return yIntecept;
	}

	public synchronized double getProjectedY(int size,double x) {
		if( slope==null || size != trendSize) {
			calcSlope(size);
		}
		//BigDecimal y11 = a.add(b.multiply((x1)));
		return (slope*x)+yIntecept;
	}

	private synchronized void calcSlope(int intn) {
		// remembered as asked for, so that a window larger than the series is not
		// worked out again on every call
		int requested = intn;
		
		if(intn > size()) {
			intn = size();
		}
		if( intn < 2 ) {
			// no trend yet
			slope = 0.0;
			yIntecept = size() == 0 ? 0.0 : samples.lastEntry().getValue().asDouble();
			trendSize = requested;
			return;
		}
		
		List<Double> samplex = new ArrayList<>();
		List<Double> sampley = new ArrayList<>();

		for(Entry<Double, ISample> sample : samples.entrySet()) {
			samplex.add(sample.getKey());
			sampley.add(sample.getValue().asDouble());
		}

			
		int idx=samplex.size()-intn; 
		double x1 = samplex.get(idx);
		double y1 = sampley.get(idx);
		idx = samplex.size()-1;
		double x2 = samplex.get(idx);
		double y2 = sampley.get(idx);
		
		if( isSharedX(samplex.subList(samplex.size()-intn, samplex.size())) ) {
			// no run to measure a rise against
			slope = 0.0;
			yIntecept = y2;
			trendSize = requested;
			return;
		}
		
		double m = (y2-y1)/(x2-x1);
		// y = mx+b
		// y - mx = b
		
		double b = (y1-(m*x1));
		double y = m*x1+b;
		double dif = Math.abs(y-y1);
		
		if( dif>=1 ) {
			System.out.println("Bad y intercept");
		}
		
		//y – a = m ( x – b )
		//m ( x – b ) = y-a
		trendSize = requested;
		slope = m;
		yIntecept = b;
		
		

	}


	/**
	 * True when these sorted keys all stand for one x: kept duplicates sit only a
	 * few of the smallest possible steps apart (see freeKey)
	 */
	private static boolean isSharedX(List<Double> keys) {
		for (int idx = 1; idx < keys.size(); idx++) {
			double x = keys.get(idx);
			if( x - keys.get(idx-1) > 16 * Math.ulp(x) ) {
				return false;
			}
		}
		return true;
	}


	@SuppressWarnings("unused")
	private synchronized void calcSlopex(int intn) {
		
		if(intn > size()) {
			if( size() == 0) {
				slope = 0.0;
				yIntecept = 0.0;
				trendSize = 0;
				return;
			}
			intn = size();
		}
		
		List<Double> samplex = new ArrayList<>();
		List<Double> sampley = new ArrayList<>();
	
		for(Entry<Double, ISample> sample : samples.entrySet()) {
			samplex.add(sample.getKey());
			sampley.add(sample.getValue().asDouble());
		}
	
		//https://www.vedantu.com/formula/linear-regression-formula
		/*
		 * y = a + bx
		 * 
		 * b= n∑xy−(∑x)(∑y)
		 * 	  ______________	
		 * 	  n∑x2−(∑x)2
		 * 
		 * a=∑y−b(∑x)
		 *   _________
		 *       n
		 */
		BigDecimal Ex = BigDecimal.ZERO;
		BigDecimal Ey=BigDecimal.ZERO;
		BigDecimal Exsq = BigDecimal.ZERO;
		BigDecimal Exy = BigDecimal.ZERO;	
	
		double mx = getMaxX();
		double my = getMaxY();
		
		for(int idx=samplex.size()-intn; idx < samplex.size(); idx++ ) {
			
			
			BigDecimal x = BigDecimal.valueOf(samplex.get(idx));			
			Ex = Ex.add(x);			
	
	
			BigDecimal y = BigDecimal.valueOf(sampley.get(idx));			
			Ey = Ey.add(y);			
	
			BigDecimal sqx= x.multiply(x);
			Exsq = Exsq.add(sqx);
	
	
			Exy = Exy.add(x.multiply(y));
		}
	
		BigDecimal n = BigDecimal.valueOf(intn);
	
	
	
		/*
		 * b = slope
		 * a = yIntercept
		 * 
		 * y = a + bx
		 * 
		 * b= n∑xy−(∑x)(∑y)
		 * 	  ______________	
		 * 	  n∑x2−(∑x)2
		 * 
		 * a=∑y−b(∑x)
		 *   _________
		 *       n
		 */
		BigDecimal div = n.multiply(Exsq).subtract(Ex.multiply(Ex));
		BigDecimal b = BigDecimal.ZERO;
		if( div != BigDecimal.ZERO) {
			b = n.multiply(Exy).setScale(4).subtract(Ex.multiply(Ey))
					.divide(div,RoundingMode.HALF_DOWN);
		}
	
		BigDecimal a = Ey.subtract(b.multiply(Ex))
				.divide(n.setScale(4),RoundingMode.HALF_DOWN);
	
		trendSize = intn;
		slope = b.doubleValue();
		yIntecept = a.doubleValue();
		
		
	
	}


	@Override
	public void setIconSize(int sz) {
		IconRenderer tmp = getSampleIconRendere();
		if( tmp !=null ) {
			tmp.setIconSize(sz);
		}
	}


	@Override
	public int getIconSize() {
		int ret = -1;
		IconRenderer tmp = getSampleIconRendere();
		if( tmp !=null ) {
			ret = tmp.getIconSize();
		}
		return ret;
	}
	




}
