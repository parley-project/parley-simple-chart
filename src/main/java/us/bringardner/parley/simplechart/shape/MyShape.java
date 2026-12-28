package us.bringardner.parley.simplechart.shape;

import java.awt.Graphics2D;

public interface MyShape {
	public void draw(Graphics2D g,int x, int y, int size);
	public String getName();
	public MyShape copy();
}
