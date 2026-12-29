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
		int decimals = decimalsFor(value);
		if( Math.abs(value) < 1 && decimals > formatter.getMaximumFractionDigits() ) {
			// a copy, so that other values keep the usual decimals of the currency
			NumberFormat precise = (NumberFormat) formatter.clone();
			precise.setMaximumFractionDigits(decimals);
			return precise.format(value);
		}
		return formatter.format(value);
	}
	
	
	
}
