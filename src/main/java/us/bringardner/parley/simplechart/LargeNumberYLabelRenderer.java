package us.bringardner.parley.simplechart;

import java.text.DecimalFormat;

/**
 * Render a label for the y axis
 * 
 * @author tonyB
 *
 */
public class LargeNumberYLabelRenderer extends DefaultYLabelRenderer {
	
	static final double K = 1000;
	static final double M = K*K;
	static final double G = M*K;

	@Override
	public String format(double value) {
		double size = Math.abs(value);
		double unit = 1;
		String suffix = "";
		// the limits are a little low so that 999,999 shows as 1M, not 1000K
		if( size >= G*0.999995 ) {
			unit = G;
			suffix = "G ";
		} else if( size >= M*0.999995 ) {
			unit = M;
			suffix = "M ";
		} else if( size >= K*0.999995 ) {
			unit = K;
			suffix = "K ";
		}

		DecimalFormat format = new DecimalFormat("0.##");
		if( Math.abs(value) < 1 ) {
			format.setMaximumFractionDigits(decimalsFor(value));
		}
		return format.format(value/unit)+suffix;
	}
}
