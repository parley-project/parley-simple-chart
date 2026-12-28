package us.bringardner.parley.simplechart.shape;

public class StarBurst extends Star {

	public StarBurst() {
		super();
		numRays = 10;
	}

	@Override
	public String getName() {
		return "StarBurst";
	}
	
	@Override
	public MyShape copy() {
		StarBurst ret = new StarBurst();
		ret.numRays = numRays;
		ret.startAngleRad = startAngleRad;
		return ret;
	}
	
}
