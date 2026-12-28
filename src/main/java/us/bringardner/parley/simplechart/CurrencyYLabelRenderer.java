package us.bringardner.parley.simplechart;

import java.text.NumberFormat;

/**
 * Render a label for the y axis as currency 
 * 
 * @author tonyB
 *
 */
public class CurrencyYLabelRenderer extends DefaultYLabelRenderer {
	NumberFormat formatter = NumberFormat.getCurrencyInstance();
	
	@Override
	public String format(double value) {
		return formatter.format(value);
	}
	
	
	
}
