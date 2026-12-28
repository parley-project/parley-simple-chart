package us.bringardner.parley.simplechart.shape;

import java.awt.Graphics2D;
import java.awt.geom.GeneralPath;


public class Triangle implements MyShape {

	GeneralPath path = new GeneralPath();
	
	@Override
	public void draw(Graphics2D g, int x, int y, int w) {
		
		int cx= (w/2);
		int cy = (w/2);
		
		path.reset();
		int x1 = x;
		int y1 = y-cy;
		path.moveTo(x1,y1); 
		
		x1 = x+cx;
		y1 = y+cy;
		path.lineTo(x1,y1);

		x1 = x-cx;
		path.lineTo(x1,y1);
		
		path.closePath();
		g.fill(path);
		
	}

	@Override
	public String getName() {
		return "Triangle";
	}

	@Override
	public MyShape copy() {
		return new Triangle();
	}
		
	
}
