package us.bringardner.parley.simplechart;

import java.awt.Graphics2D;

import us.bringardner.parley.simplechart.shape.MyShape;

/**
 * Render a icon for a sample on the x axis
 * 
 * @author Tony B
 *
 */
public class DefaultSampleIconRenderer extends IconRenderer {
	
	private int size=8;

	public DefaultSampleIconRenderer(MyShape icon) {
		super();
		setIcon(icon);
	}
	
	
	@Override
	public void render(Graphics2D g, int x, int y) {
		icon.draw(g, x, y, size);
	}


	@Override
	public int getIconSize() {
		return size;
	}


	@Override
	public void setIconSize(int sz) {
		size = sz;
		
	}

}
