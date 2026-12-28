package us.bringardner.parley.simplechart;

import java.awt.Graphics2D;

/**
 * Names along the bottom of a chart: the first name belongs to x = 1, the second
 * to x = 2, and so on. Names that would run into each other are left out.
 */
public class NameXLabelRenderer extends DefaultXLabelRenderer {

	private final String[] names;
	// the label drawn last, to keep the next one clear of it
	private int lastX = Integer.MAX_VALUE;
	private int lastRight;

	public NameXLabelRenderer(String... names) {
		this.names = names.clone();
	}

	/** Every whole x that has a name, however many grid lines were asked for */
	@Override
	public double[] getAxisValues(double min, double max, int maxSteps) {
		int first = (int) Math.max(1, Math.ceil(min));
		int last = (int) Math.min(names.length, Math.floor(max));
		double[] values = new double[Math.max(0, last-first+1)];
		for (int idx = 0; idx < values.length; idx++) {
			values[idx] = first+idx;
		}
		return values;
	}

	/** The name nearest to the value, or the number where there is no name */
	@Override
	public String format(double value) {
		long position = Math.round(value);
		if( position >= 1 && position <= names.length ) {
			return names[(int)position-1];
		}
		return super.format(value);
	}

	@Override
	public void render(Graphics2D g, int x, int y, double value) {
		int width = g.getFontMetrics().stringWidth(format(value));
		int left = x-width/2;
		// x going backwards means the axis is being drawn again
		if( x > lastX && left < lastRight+6 ) {
			return;
		}
		lastX = x;
		lastRight = left+width;
		super.render(g, x, y, value);
	}
}
