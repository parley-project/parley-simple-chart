package us.bringardner.parley.simplechart;

import java.awt.Graphics2D;

public class DoubleSample implements ISample {

	double value;
	
	public DoubleSample(double val) {
		value = val;
	}

	@Override
	public double asDouble() {
		return value;
	}

	@Override
	public Object asObject() {
		return this;
	}

	@Override
	public void render(IDataset dataset, Graphics2D g2, double x, double y, double minX, double maxX, double minY,
			double maxY, int xlimit, int xpad, int ylimit, int ypad, boolean showValue, boolean showIcon) {
		// Nothing required here
		
	}

	

}
