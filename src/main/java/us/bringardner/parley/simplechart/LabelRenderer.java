package us.bringardner.parley.simplechart;

import java.awt.Graphics2D;

public abstract class LabelRenderer {
	
	public LabelRenderer() {
		
	}

	/** Two decimals, or as many as a value below one needs to be told apart */
	public String format(double value){
		return String.format("%."+decimalsFor(value)+"f", value);
	}

	/**
	 * How many decimals to show: two, or for a value below one as many as are
	 * needed to tell it from its neighbors
	 */
	protected static int decimalsFor(double value) {
		int decimals = 2;
		double size = Math.abs(value);
		if( size > 1e-12 && size < 1 ) {
			double scale = 100;
			while( decimals < 15 && Math.abs(Math.rint(size*scale)/scale - size) > size*0.0005 ) {
				decimals++;
				scale *= 10;
			}
		}
		return decimals;
	}
	
	/**
	 * Render a label for an item in a chart
	 * 
	 * @param g Graphics2D of the chart
	 * @param x The x coordinate of the item to be labeled 
	 * @param y The y coordinate of the item to be labeled
	 * @param value to be labeled
	 * @param showValue2 
	 */
	public abstract void render(Graphics2D g, int x, int y, double value);

	/**
	 * Where an axis from min to max gets its grid lines and labels. This divides
	 * the range into equal parts; override it to choose other values.
	 */
	public double[] getAxisValues(double min, double max, int maxSteps) {
		double[] values = new double[maxSteps+1];
		for (int idx = 0; idx <= maxSteps; idx++) {
			values[idx] = (max-min) * (idx*(1.0/maxSteps)) + min;
		}
		return values;
	}

	/**
	 * The round numbers from min to max: multiples of 1, 2 or 5 times a power of
	 * ten, no more than maxSteps steps apart. An axis that starts and ends on whole
	 * numbers, at least wholeFrom apart, only gets whole numbers.
	 */
	protected static double[] roundValues(double min, double max, int maxSteps, double wholeFrom) {
		double range = max-min;
		if( !(range > 0) || Double.isInfinite(range) ) {
			// one value, or no data at all
			return range == 0 ? new double[] {min} : new double[0];
		}
		double rough = range/maxSteps;
		double power = Math.pow(10, Math.floor(Math.log10(rough)));
		double step = power*10;
		for (int factor : new int[] {1, 2, 5}) {
			if( power*factor >= rough ) {
				step = power*factor;
				break;
			}
		}
		if( step < 1 && range >= wholeFrom && min == Math.rint(min) && max == Math.rint(max) ) {
			step = 1;
		}
		// the small allowance keeps an end value that rounding puts just outside
		double first = Math.ceil(min/step - 1e-9);
		int count = (int) (Math.floor(max/step + 1e-9) - first) + 1;
		double[] values = new double[Math.max(0, count)];
		for (int idx = 0; idx < values.length; idx++) {
			values[idx] = (first+idx)*step;
		}
		return values;
	}
	

	
}
