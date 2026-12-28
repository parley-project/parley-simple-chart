package us.bringardner.parley.simplechart;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

public interface IDataset {

	int getMaxSampleSize();

	void setMaxSampleSize(int maxSampleSize);

	void calculateMaxValues();

	void removOverflow() ;
	
	Color[] getColors();

	void setColors(Color[] colors);

	List<ISeries> getSeries();
	
	ISeries getSeiresByName(String name) ;
	
	void setSeries(List<ISeries> series);

	boolean isLogarithm();

	/**
	 * True when the values are actually being drawn on a log scale, in which
	 * case the min and max values are natural logs
	 */
	default boolean isLogScale() {
		return isLogarithm();
	}


	void setLogarithm(boolean log);

	double getMinX();

	double getMinY();

	double getMaxX();

	double getMaxY();

	void addSeries(ISeries s);

	void render(Graphics2D g2, int xlimit, int xpad, int ylimit, int ypad, boolean showValue, boolean showIcon);

	int getPointFromValue(double val, int limit, double minVal, double maxVal, int pad);

	double getValForPoint(int point, double limit, double minVal, double maxVal, double pad);

	Color getColorForSeries(String name);
	
	void setIconSize(int sz);

}