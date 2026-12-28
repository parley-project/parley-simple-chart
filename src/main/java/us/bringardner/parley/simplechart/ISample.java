package us.bringardner.parley.simplechart;

import java.awt.Graphics2D;

public interface ISample {
	double asDouble();
	Object asObject();
	void render(IDataset dataset, Graphics2D g2,double x, double y,double minX, double maxX,double minY, double maxY, int xlimit, int xpad, int ylimit,int ypad,boolean showValue,boolean showIcon);
		
}
