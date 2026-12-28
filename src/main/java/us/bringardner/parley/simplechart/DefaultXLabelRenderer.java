package us.bringardner.parley.simplechart;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/**
 * Render a label for the x axis
 * 
 * @author Tony B
 *
 */
public class DefaultXLabelRenderer extends LabelRenderer {

	/** Round numbers, so that the axis is easy to read */
	@Override
	public double[] getAxisValues(double min, double max, int maxSteps) {
		// x is often a count or a month number, where 1.5 means nothing
		return roundValues(min, max, maxSteps, 2);
	}

	/** Whole numbers without decimals, anything else with two */
	@Override
	public String format(double value) {
		// a value like 2.9999999999999996 counts as whole
		if( Math.abs(value - Math.rint(value)) < 1e-9 ) {
			return String.format("%.0f", value);
		}
		return super.format(value);
	}

	@Override
	public void render(Graphics2D g, int x, int y, double value) {
		String label = format(value);
		FontMetrics fm = g.getFontMetrics();
		Rectangle2D bounds = fm.getStringBounds(label, g);

		//  put the label below the y point and centered on the x line
		g.drawString(label, (int) (x-(bounds.getWidth()/2)), (int) (y+bounds.getHeight()));
	}

}
