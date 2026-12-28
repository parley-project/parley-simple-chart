package us.bringardner.parley.simplechart.shape;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;


public class Polygon implements MyShape {

	
	protected int sides=5;
	protected double startAngleRad=Math.toRadians(-18);
	
	public Polygon() {
		super();
	}
	public Polygon(int sides) {
		this();
		this.sides = sides;
	}
	
	public Polygon(int sides, int startAngle) {
		this(sides);
		this.startAngleRad =Math.toRadians(startAngle);
	}
	
	@Override
	public String getName() {
		
		return "Polygon";
	}
	
	
	@Override
	public void draw(Graphics2D g, int x, int y, int w) {
		int cx = x;
		int cy = y;
		double outerRadius = w/2;
		Path2D path = new Path2D.Double();
		
        double deltaAngleRad = 2*Math.PI / sides;
        for (int i = 0; i < sides ; i++)
        {
            double angleRad = startAngleRad + i * deltaAngleRad;
            double ca = Math.cos(angleRad);
            double sa = Math.sin(angleRad);
            double relX = ca;
            double relY = sa;
            relX *= outerRadius;
            relY *= outerRadius;
            double x1 = cx + relX;
            double y1 = cy + relY;
            
            if (i == 0) {
                path.moveTo(x1,y1);
            }  else {
             //           path.moveTo(x,y);
            path.lineTo(x1,y1);
            }
        }
        path.closePath();
        g.fill(path);

        
	}
	@Override
	public MyShape copy() {
		Polygon ret = new Polygon();
		ret.sides = sides;
		ret.startAngleRad = startAngleRad;
		return ret;
	}
}
