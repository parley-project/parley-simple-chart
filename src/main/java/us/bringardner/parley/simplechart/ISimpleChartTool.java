package us.bringardner.parley.simplechart;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

/**
 * A tool that draws on a chart. The mouse events it is given, and the graphics passed
 * to draw, use the positions of the unzoomed chart.
 */
public interface ISimpleChartTool extends MouseMotionListener, MouseListener {

	Color getColor();

	void setColor(Color color);

	int getWidth();

	void setWidth(int width);

	ChartPanel getChart();

	void setChart(ChartPanel chart);

	void close();

	void draw(Graphics2D g);

	void init(ChartPanel chartPanel);

}