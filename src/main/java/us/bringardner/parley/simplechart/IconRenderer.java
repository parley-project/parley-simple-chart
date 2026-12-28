package us.bringardner.parley.simplechart;

import java.awt.Graphics2D;

import us.bringardner.parley.simplechart.shape.MyShape;
import us.bringardner.parley.simplechart.shape.Polygon;

public abstract class IconRenderer {
	protected MyShape icon = new Polygon();
	
	public MyShape getIcon() {
		return icon;
	}

	public void setIcon(MyShape icon) {
		this.icon = icon;
	}

	/**
	 * Render a label for an item in a chart
	 * 
	 * @param g Graphics2D of the chart
	 * @param x The x coordinate of the item to be labeled 
	 * @param y The y coordinate of the item to be labeled
	 */
	public abstract void render(Graphics2D g, int x, int y);
	
	public abstract int getIconSize();
	public abstract void setIconSize(int sz);
	
}
