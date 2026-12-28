package us.bringardner.parley.simplechart.shape;

import java.awt.Graphics2D;


public class Rectangle implements MyShape {

	
	@Override
	public void draw(Graphics2D g, int x, int y, int w) {
		g.fillRect(x-(w/2), y-(w/2), w, w);
	}

	@Override
	public String getName() {
		return "Rectangle";
	}

	@Override
	public MyShape copy() {		
		return new Rectangle();
	}
		
	
}
