package us.bringardner.parley.simplechart;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Map;

public interface ISeries {


	boolean isShowIconOverride();

	void setShowIconOverride(boolean showIconOverride);

	boolean isShowValueOverride();

	void setShowValueOverride(boolean showValueOverride);

	boolean isDrawLine();

	void setDrawLine(boolean drawLine);

	boolean isVisable();

	void setVisable(boolean visable);

	void setIconSize(int sz);
	
	int getIconSize();
	
	String getName();

	void setStrokeWidth(double w);
	double getStrokeWidth();

	void setName(String name);

	/**
	 * A read-only copy of the samples, safe to loop over while more are added.
	 * Change the series with addSample, clear, setSamples or removeSamplesUpTo.
	 */
	Map<Double, ISample> getSamples();

	void setSamples(Map<Double, ISample> newSamples);

	IconRenderer getSampleIconRendere();

	void setSampleIconRendere(IconRenderer sampleIconRendere);

	LabelRenderer getSampleLabelRenderer();

	void setSampleLabelRenderer(LabelRenderer sampleLabelRenderer);

	Color getColor();

	void setColor(Color color);

	Color getBackground();

	void setBackground(Color background);

	void clear();

	ISeries addSample(double x, ISample y);
	ISeries addSample(double x, double y);

	void calculateMaxValues();

	/**
	 * Keep no more than this many samples, dropping those with the lowest x as more
	 * are added. Zero or less is no limit. A series that does not do this itself is
	 * still trimmed when the chart is painted.
	 */
	default void setMaxSampleCount(int maxSampleCount) {
	}

	/**
	 * Remove the samples whose x is at or below the given one
	 */
	default void removeSamplesUpTo(double x) {
		Map<Double, ISample> keep = new java.util.TreeMap<>(getSamples());
		java.util.Iterator<Double> it = keep.keySet().iterator();
		while( it.hasNext() ) {
			if( it.next() <= x ) {
				it.remove();
			}
		}
		setSamples(keep);
	}

	double getMaxX();

	double getMaxY();

	double getMinX();

	double getMinY();

	double getXMax();

	double getYMax();

	int size();

	double getSlope(int size);

	double getYIntercept(int size) ;

	double getProjectedY(int size,double x);
 
	void render(IDataset dataset, Graphics2D g2, double minX, double maxX, double minY, double maxY, int xlimit,
			int xpad, int ylimit, int ypad, boolean showValue, boolean showIcon);


	// Clearer names for methods above, which keep working

	/** The same as {@link #isVisable()} */
	default boolean isVisible() {
		return isVisable();
	}

	/** The same as {@link #setVisable(boolean)} */
	default void setVisible(boolean visible) {
		setVisable(visible);
	}

	/** The same as {@link #getSampleIconRendere()} */
	default IconRenderer getSampleIconRenderer() {
		return getSampleIconRendere();
	}

	/** The same as {@link #setSampleIconRendere(IconRenderer)} */
	default void setSampleIconRenderer(IconRenderer renderer) {
		setSampleIconRendere(renderer);
	}

}
