package us.bringardner.parley.simplechart;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class LineTool implements ISimpleChartTool {
 
	enum State {MovingEnd,MovingStart,Idel};
	private  Point start ;
	private  Point end;
	private  Color color = Color.blue;
	private  int width = 2;
	private  State state = State.Idel;
	
	private  Ellipse2D startAncher;
	private  Ellipse2D endAncher;
	private Cursor cursor;
	private ChartPanel chart;
	

	
	@Override
	public Color getColor() {
		return color;
	}


	@Override
	public void setColor(Color color) {
		this.color = color;
	}


	@Override
	public int getWidth() {
		return width;
	}


	@Override
	public void setWidth(int width) {
		this.width = width;
	}


	@Override
	public ChartPanel getChart() {
		return chart;
	}


	@Override
	public void setChart(ChartPanel chart) {
		this.chart = chart;
	}
	
	@Override
	public void close() {
		if( cursor != null && chart != null) {
			chart.setCursor(cursor);
			cursor = null;
		}		
	}


	@Override
	public void draw(Graphics2D g) {
		if( start != null && end!=null) {
			g.setColor(color);
			g.setStroke(new BasicStroke(width));
			g.drawLine(start.x, start.y, end.x, end.y);
			
			if( startAncher != null ) {
				
				g.fill(startAncher);
				g.fill(endAncher);
				
				g.setColor(Color.white);
				java.awt.geom.Ellipse2D.Double tmp = new Ellipse2D.Double(startAncher.getX()+2,startAncher.getY()+2,startAncher.getWidth()-4,startAncher.getHeight()-4);
				g.fill(tmp);
				tmp = new Ellipse2D.Double(endAncher.getX()+2,endAncher.getY()+2,endAncher.getWidth()-4,endAncher.getHeight()-4);
				g.fill(tmp);
			}
			drawSlope(g);
		}
	}

	
	@Override
	public void mouseDragged(MouseEvent e) {
		mouseMoved(e);			
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		int sz = 14;
		if( state == State.MovingEnd ) {
			end = e.getPoint();
			endAncher = new Ellipse2D.Double(end.x-(sz/2), end.y-(sz/2), sz, sz);
		} else if( state == State.MovingStart ) {
			start = e.getPoint();
			startAncher = new Ellipse2D.Double(start.x-(sz/2), start.y-(sz/2), sz, sz);
		}
		e.consume();
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		// NMothing
		e.consume();
	}

	@Override
	public void mousePressed(MouseEvent e) {
		if( cursor != null && chart != null) {
			chart.setCursor(cursor);
			cursor = null;
		}
		
		int sz = 14;
		
		if(endAncher != null && endAncher.contains(e.getX(), e.getY())) {
			state = State.MovingEnd;
		} else if(startAncher != null && startAncher.contains(e.getX(), e.getY())) {
			state = State.MovingStart;
		} else {
			state = State.MovingEnd;
			start = e.getPoint();				
			startAncher = new Ellipse2D.Double(start.x-(sz/2), start.y-(sz/2), sz, sz);										
			end = start;
			endAncher = new Ellipse2D.Double(end.x-(sz/2), end.y-(sz/2), sz, sz);
		}
		//System.out.println("state="+state);
		e.consume();
		
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if( state == State.MovingEnd) {
			end = e.getPoint();
		} else {
			start = e.getPoint();
		}
		state = State.Idel;
		e.consume();
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		// do Nothing

	}

	@Override
	public void mouseExited(MouseEvent e) {
		//  do nothing

	}


	@Override
	public void init(ChartPanel chartPanel) {
		chart = chartPanel;
		cursor = chartPanel.getCursor();
		chart.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
		
	}

	

	private synchronized void drawSlope(Graphics2D g) {
		//https://www.vedantu.com/formula/linear-regression-formula
		/*
		 * y = a + bx
		 * 
		 * b= n∑xy−(∑x)(∑y)
		 * 	  ______________	
		 * 	  n∑x2−(∑x)2
		 * 
		 * a=∑y−b(∑x)
		 *   _________
		 *       n
		 */
		BigDecimal Ex = BigDecimal.ZERO;
		BigDecimal Ey=BigDecimal.ZERO;
		BigDecimal Exsq = BigDecimal.ZERO;
		BigDecimal Exy = BigDecimal.ZERO;	
		List<Point> samples = new ArrayList<Point>();
		samples.add(start);
		samples.add(end);
		/*
		samples.add(new Point(2,3));
		samples.add(new Point(3,6));
		samples.add(new Point(5,5));
		samples.add(new Point(8,12));
		*/
		int intn = samples.size();
		
		for(int idx=0; idx < intn; idx++ ) {
			Point p = samples.get(idx);
			
			BigDecimal x = BigDecimal.valueOf(p.x);			
			Ex = Ex.add(x);			
			
			
			BigDecimal y = BigDecimal.valueOf(p.y);			
			Ey = Ey.add(y);			
			
			BigDecimal sqx= x.multiply(x);
			Exsq = Exsq.add(sqx);
			 
			
			Exy = Exy.add(x.multiply(y));
		}
	
		BigDecimal n = BigDecimal.valueOf(intn);
	
		
		
		/*
		 * b = slope
		 * a = yIntercept
		 * 
		 * y = a + bx
		 * 
		 * b= n∑xy−(∑x)(∑y)
		 * 	  ______________	
		 * 	  n∑x2−(∑x)2
		 * 
		 * a=∑y−b(∑x)
		 *   _________
		 *       n
		 */
		BigDecimal div = n.multiply(Exsq).subtract(Ex.multiply(Ex));
		BigDecimal b = BigDecimal.ZERO;
		if( div != BigDecimal.ZERO)
		b = n.multiply(Exy).setScale(4).subtract(Ex.multiply(Ey))
				.divide(div,RoundingMode.HALF_DOWN);
		
		BigDecimal a = Ey.subtract(b.multiply(Ex))
				.divide(n);
		
		
		
		BigDecimal x1 = BigDecimal.ZERO;
		BigDecimal y11 = a.add(b.multiply((x1)));
		
		BigDecimal x2 = BigDecimal.valueOf(end.x);
		BigDecimal y21 = a.add(b.multiply((x2)));
		g.setColor(Color.RED);
		g.drawLine(x1.intValue(),y11.intValue(), x2.intValue(), y21.intValue());
	}


	@SuppressWarnings("unused")
	private synchronized void drawSlope1(Graphics2D g) {
		//https://www.vedantu.com/formula/linear-regression-formula
		/*
		 * y = a + bx
		 * 
		 * b= n∑xy−(∑x)(∑y)
		 * 	  ______________	
		 * 	  n∑x2−(∑x)2
		 * 
		 * a=∑y−b(∑x)
		 *   _________
		 *       n
		 */
		BigDecimal Ex = BigDecimal.ZERO;
		BigDecimal Ey=BigDecimal.ZERO;
		BigDecimal Exsq = BigDecimal.ZERO;
		BigDecimal Exy = BigDecimal.ZERO;	
		List<Point> samples = new ArrayList<Point>();
		samples.add(start);
		samples.add(end);
		/*
		samples.add(new Point(2,3));
		samples.add(new Point(3,6));
		samples.add(new Point(5,5));
		samples.add(new Point(8,12));
		*/
		int intn = samples.size();
		
		for(int idx=0; idx < intn; idx++ ) {
			Point p = samples.get(idx);
			
			BigDecimal x = BigDecimal.valueOf(p.x);			
			Ex = Ex.add(x);			
			
			
			BigDecimal y = BigDecimal.valueOf(p.y);			
			Ey = Ey.add(y);			
			
			BigDecimal sqx= x.multiply(x);
			Exsq = Exsq.add(sqx);
			 
			
			Exy = Exy.add(x.multiply(y));
		}
	
		BigDecimal n = BigDecimal.valueOf(intn);
	
		
		BigDecimal tb1 = n.multiply(Exy);
		BigDecimal tb2 = Ex.multiply(Ey);
		BigDecimal tb = tb1.subtract(tb2);
		
		BigDecimal bb1 = n.multiply(Exsq);
		BigDecimal bb2 = Ex.multiply(Ex);
		BigDecimal bb = bb1.subtract(bb2);
		
		
		
		BigDecimal bB= tb.setScale(4).divide(bb.setScale(4),RoundingMode.HALF_UP);
		double slope = bB.doubleValue();
		
		BigDecimal yi1 = (bB.multiply(Ex));
		BigDecimal yi2 = Ey.subtract(yi1);
		BigDecimal yInt1 = yi2.setScale(4).divide(n,RoundingMode.HALF_DOWN);
		
		
		
		
		double yInt = yInt1.doubleValue();
		
		/*
		 * y = a + bx
		 * 
		 * b= n∑xy−(∑x)(∑y)
		 * 	  ______________	
		 * 	  n∑x2−(∑x)2
		 * 
		 * a=∑y−b(∑x)
		 *   _________
		 *       n
		 */
		BigDecimal div = n.multiply(Exsq).subtract(Ex.multiply(Ex));
		BigDecimal b  = BigDecimal.ZERO;
		if( div != BigDecimal.ZERO)
		b = n.multiply(Exy).setScale(4).subtract(Ex.multiply(Ey))
				.divide(div,RoundingMode.HALF_DOWN);
		
		
		System.out.println("b="+b+" bB="+bB);
		
		BigDecimal a = Ey.subtract(b.multiply(Ex))
				.divide(n);
		System.out.println("yInt="+yInt+" a="+a);
		
		
		double x1 = 0;//start.x+4;
		double y1 = (slope*x1)+yInt;
		BigDecimal y11 = a.add(b.multiply(BigDecimal.valueOf(x1)));
		System.out.println("y1="+y1+" y11="+y11);
		double x2 = end.x;
		double y2 = (slope*x2)+yInt;
		BigDecimal y21 = a.add(b.multiply(BigDecimal.valueOf(x2)));
		System.out.println("y2="+y2+" y21="+y21);
		System.out.println(""+start+"  "+end+" "+x1+","+y1+" "+x2+","+y2);
		g.setColor(Color.PINK);
		g.drawLine((int)x1, (int)y1, (int)x2, (int)y2);
		g.setColor(Color.RED);
		g.drawLine((int)x1, (int)y11.doubleValue(), (int)x2, (int)y21.doubleValue());
	}



}
