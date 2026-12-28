package us.bringardner.parley.simplechart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.LinkedHashMap;
import java.util.Map;

public class BarSeries extends Series {
	private int barWidth = 8;
	
	
	
	public BarSeries(String name, double[] ds, ISample[] ds2) {
		super(name, ds, ds2);
		setSampleLabelRenderer(new DefaultSampleLabelRenderer());
	}

	public BarSeries(String name) {
		super(name);
		setSampleLabelRenderer(new DefaultSampleLabelRenderer());
	}

	public int getBarWidth() {
		return barWidth;
	}

	public void setBarWidth(int barWidth) {
		this.barWidth = barWidth;
	}

	@Override
	public void render(IDataset dataset, Graphics2D g2, double minX,double maxX, double minY, double maxY, int xlimit,int xpad, int ylimit, int ypad,boolean showValue ,boolean showIcon) {
		Color color = getColor();
		if( color != null ) {
			g2.setColor(color);
		}
		Color background = getBackground();
		if( background != null ) {
			g2.setBackground(background);
		}
		LabelRenderer sampleLabelRenderer = getSampleLabelRenderer();
		g2.setStroke(new BasicStroke((float) getStrokeWidth()));
		int w = barWidth / 2;
		
		// from zero, or from the bottom on a log scale
		int base = dataset.isLogScale() ? ylimit : ylimit-dataset.getPointFromValue(0, ylimit,minY,maxY, ypad);

		// Samples sharing a column of pixels make one bar from the highest to the lowest
		boolean started = false;
		int column = 0;
		int top = 0;
		int bottom = 0;
		// the labels of the column, by y, drawn on top of its bar
		Map<Integer, Double> labels = new LinkedHashMap<>();

		for(Map.Entry<Double, ISample> sample : snapshot().entrySet()) {
			double  xval = sample.getKey();
			double  yval = sample.getValue().asDouble();

			int x  = dataset.getPointFromValue(xval, xlimit,minX,maxX, xpad)+xpad;
			int yy = dataset.getPointFromValue(yval, ylimit,minY,maxY, ypad);
			int y  = ylimit-yy;

			if( started && x != column ) {
				drawColumn(g2, column-w, top, bottom, column, labels, sampleLabelRenderer);
				started = false;
			}
			if( !started ) {
				started = true;
				column = x;
				top = bottom = base;
			}
			top = Math.min(top, y);
			bottom = Math.max(bottom, y);
			if( showValue) {
				labels.putIfAbsent(y, yval);
			}
		}
		if( started ) {
			drawColumn(g2, column-w, top, bottom, column, labels, sampleLabelRenderer);
		}
	}

	private void drawColumn(Graphics2D g2, int left, int top, int bottom, int x,
			Map<Integer, Double> labels, LabelRenderer renderer) {
		g2.fillRect(left, top, barWidth, bottom-top);
		for(Map.Entry<Integer, Double> label : labels.entrySet()) {
			renderer.render(g2, x, label.getKey(), label.getValue());
		}
		labels.clear();
	}
}
