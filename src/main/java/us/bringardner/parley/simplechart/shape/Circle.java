package us.bringardner.parley.simplechart.shape;

import java.awt.Graphics2D;


public class Circle implements MyShape {

	
	@Override
	public void draw(Graphics2D g, int x, int y, int w) {
		g.fillOval(x-(w/2), y-(w/2), w, w);
	}

	@Override
	public String getName() {
		
		return "Circle";
	}

	@Override
	public MyShape copy() {
		Circle ret = new Circle();		
		return ret;
	}
		
	
}
