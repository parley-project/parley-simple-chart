package us.bringardner.parley.simplechart;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Render a label for the x axis
 * 
 * @author Tony B
 *
 */
public class DateXLabelRenderer extends LabelRenderer {
	SimpleDateFormat fmt = new SimpleDateFormat("MM-dd-yy");

	@Override
	public String format(double value) {
		Date d = new Date((long)value);
		return fmt.format(d);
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
