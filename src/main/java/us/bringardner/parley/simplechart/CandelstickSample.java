package us.bringardner.parley.simplechart;

import java.awt.Graphics2D;

public class CandelstickSample implements ISample {
	double price;
	double high;
	double low;

	public CandelstickSample() {

	}

	public CandelstickSample(double price) {
		this.price = price; 
	}

	public CandelstickSample(double price, double high, double low) {
		this.price = price;
		this.high = high;
		this.low = low;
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
		// The price has already been draw so all we need to do is draw the candles
		
		// the x value is the same for all three points //int x  = dataset.getPointFromValue(xval, xlimit,minX,maxX, xpad)+xpad;
		int yy = dataset.getPointFromValue(high, ylimit,minY,maxY, ypad);
		int y1 = ylimit-yy;
		yy = dataset.getPointFromValue(low, ylimit,minY,maxY, ypad);
		int y2 = ylimit-yy;
		g2.drawLine((int)x, y1, (int)x, y2);
	}

}
