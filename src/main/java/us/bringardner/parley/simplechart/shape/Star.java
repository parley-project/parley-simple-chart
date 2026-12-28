package us.bringardner.parley.simplechart.shape;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;


public class Star implements MyShape {

	
	protected double numRays=5;
	protected double startAngleRad=Math.toRadians(-18);

	@Override
	public void draw(Graphics2D g, int x, int y, int w) {
		int cx = x;
		int cy = y;
		// w id /2 because we are centering
		double outerRadius = w/2;
		double innerRadius = w/5;
		
		Path2D path = new Path2D.Double();
        double deltaAngleRad = Math.PI / numRays;
        for (int i = 0; i < numRays * 2; i++)
        {
            double angleRad = startAngleRad + i * deltaAngleRad;
            double ca = Math.cos(angleRad);
            double sa = Math.sin(angleRad);
            double relX = ca;
            double relY = sa;
            if ((i & 1) == 0)
            {
                relX *= outerRadius;
                relY *= outerRadius;
            }
            else
            {
                relX *= innerRadius;
                relY *= innerRadius;
            }
            if (i == 0)
            {
                path.moveTo(cx + relX, cy + relY);
            }
            else
            {
                path.lineTo(cx + relX, cy + relY);
            }
        }
        path.closePath();
        g.fill(path);
        
	}

	@Override
	public String getName() {
		return "Star";
	}

	@Override
	public MyShape copy() {
		Star ret = new Star();
		ret.numRays = numRays;
		ret.startAngleRad = startAngleRad;
		return ret;
	}
		
	
}
