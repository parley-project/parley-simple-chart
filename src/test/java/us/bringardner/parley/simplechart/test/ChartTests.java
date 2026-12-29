package us.bringardner.parley.simplechart.test;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.imageio.ImageIO;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;

import us.bringardner.parley.simplechart.DefaultSampleIconRenderer;
import us.bringardner.parley.simplechart.IconRenderer;
import us.bringardner.parley.simplechart.NameXLabelRenderer;
import us.bringardner.parley.simplechart.TimeXLabelRenderer;
import us.bringardner.parley.simplechart.DefaultYLabelRenderer;
import us.bringardner.parley.simplechart.DefaultXLabelRenderer;
import us.bringardner.parley.simplechart.LabelRenderer;
import us.bringardner.parley.simplechart.BarSeries;
import us.bringardner.parley.simplechart.CandelstickSample;
import us.bringardner.parley.simplechart.ChartComboPanel;
import us.bringardner.parley.simplechart.ChartControlPanel;
import us.bringardner.parley.simplechart.ChartPanel;
import us.bringardner.parley.simplechart.Dataset;
import us.bringardner.parley.simplechart.IDataset;
import us.bringardner.parley.simplechart.ISample;
import us.bringardner.parley.simplechart.ISeries;
import us.bringardner.parley.simplechart.LineTool;
import us.bringardner.parley.simplechart.HiLoSeries;
import us.bringardner.parley.simplechart.DoubleSample;
import us.bringardner.parley.simplechart.CurrencyYLabelRenderer;
import us.bringardner.parley.simplechart.LargeNumberYLabelRenderer;
import us.bringardner.parley.simplechart.Series;

/**
 * Checks for the chart library. Run As &gt; Java Application; nothing is shown on screen.
 */
public class ChartTests {

	private static int failures;

	/** A series that counts how often it is drawn */
	private static class CountingSeries extends Series {
		int draws;

		CountingSeries() {
			super("counting");
		}

		@Override
		public void render(IDataset dataset, Graphics2D g2, double minX, double maxX, double minY, double maxY,
				int xlimit, int xpad, int ylimit, int ypad, boolean showValue, boolean showIcon) {
			draws++;
			super.render(dataset, g2, minX, maxX, minY, maxY, xlimit, xpad, ylimit, ypad, showValue, showIcon);
		}
	}

	public static void main(String[] args) throws Exception {
		System.setProperty("java.awt.headless", "true");
		setSamplesKeepsItsOwnSamples();
		trendCalculations();
		roundAxisNumbers();
		clearerNamesMatchTheOldOnes();
		namesAlongTheBottom();
		titlesGetRoomOfTheirOwn();
		legendAndBarsLeaveTheAxisNumbersClear();
		slopeOfSharedX();
		slopeOfLargeWindow();
		slopeWhileAdding();
		addingWhileDrawing();
		mouseMovementDoesNotDrawTheData();
		changesDrawTheDataAgain();
		crosshairLeavesNoTrail();
		rejectsValuesThatAreNotNumbers();
		hiLoKeepsSingleValues();
		sampleLimitTrimsHiLo();
		sampleLimitIsPerSeries();
		zoomingOutLeavesNothingBehind();
		tooltipSettingsAreRestored();
		thinnedDrawingLooksTheSame();
		positionsFollowTheZoom();
		seriesSetAsAListCanBeDrawn();
		legendBoxesAreCheckedWhenVisible();
		closingATwiceChosenToolRestoresTheCursor();
		everyHiLoSampleHasItsBar();
		savedImageHoldsOnlyTheChart();
		imageIsWrittenInTheBackground();
		sampleLimitAppliesWithoutPainting();
		samplesCanBeReadWhileAdding();
		copyPutsThePictureOnTheClipboard();
		selectedAreaMovesSmoothly();
		resetScaleShowsTheWholeChart();
		scrollWithCtrlOrCommandZooms();
		dragSelectsAnArea();
		topMarginCanBeSet();
		hiddenLegendTakesNoClicks();
		draggingMovesASelectedArea();
		selectionBoxShowsInEveryDirection();
		oneMenuPerClick();
		smallMoneyAndNumbersKeepTheirDigits();
		zoomedChartsAreDrawnNotEnlarged();
		highResolutionScreensGetEveryPixel();
		smallValuesKeepTheirDigits();
		selectedAreaTooltipShowsLargeValues();
		addSeriesKeepsAChosenColor();
		System.out.println(failures == 0 ? "All tests passed" : failures + " check(s) failed");
		if (failures > 0) {
			System.exit(1);
		}
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			failures++;
			System.out.println("FAILED: " + what);
		}
	}

	private static void setSamplesKeepsItsOwnSamples() {
		Series s = new Series("s");
		s.addSample(1, 10);
		s.addSample(2, 20);
		s.setSamples(s.getSamples());
		check(s.size() == 2, "setSamples(getSamples()) keeps the samples");
		check(s.getMinX() == 1 && s.getMaxX() == 2 && s.getMaxY() == 20, "limits after setSamples");
	}

	private static void trendCalculations() {
		Series s = new Series("s");
		check(s.getSlope(5) == 0 && s.getProjectedY(5, 3) == 0, "no samples: no trend");
		s.addSample(1, 3);
		check(s.getSlope(5) == 0, "one sample: slope 0");
		check(s.getProjectedY(5, 10) == 3, "one sample: projects the same value");
		s.addSample(2, 5);
		s.addSample(3, 7);
		check(s.getSlope(3) == 2, "slope of y = 2x+1");
		check(s.getYIntercept(3) == 1, "intercept of y = 2x+1");
		check(s.getProjectedY(3, 10) == 21, "projected value of y = 2x+1");
		check(s.getSlope(1) == 0, "a trend over one sample: slope 0");
	}

	private static void slopeOfSharedX() {
		for (double x : new double[] { 2, 0, -2, 1.7e12 }) {
			Series s = new Series("s");
			s.setKeepDuplicateX(true);
			s.addSample(x, 5);
			s.addSample(x, 9);
			check(s.getSlope(2) == 0, "shared x " + x + ": slope 0");
			check(s.getYIntercept(2) == 9 && s.getProjectedY(2, x + 10) == 9, "shared x " + x + ": projects the last value");
			for (int i = 0; i < 100; i++) {
				s.addSample(x, i);
			}
			check(s.getSlope(50) == 0, "many samples at x " + x + ": slope 0");
			s.addSample(x + 1, 109);
			check(Math.abs(s.getSlope(2) - 10) < 0.5, "next x after a shared " + x + ": normal slope");
		}
	}

	private static void slopeOfLargeWindow() {
		Series s = new Series("s");
		s.addSample(1, 1);
		check(s.getSlope(10) == 0, "large window, one sample: slope 0");
		s.addSample(2, 3);
		check(s.getSlope(10) == 2 && s.getYIntercept(10) == -1, "large window: follows an added sample");
		s.addSample(3, 9);
		check(s.getSlope(10) == 4, "large window: follows another added sample");
		s.removeSamplesUpTo(1);
		check(s.getSlope(10) == 6, "large window: follows a removal");
		s.setMaxSampleCount(1);
		check(s.getSlope(10) == 0 && s.getProjectedY(10, 50) == 9, "large window: follows the sample limit");
		s.clear();
		check(s.getSlope(10) == 0 && s.getProjectedY(10, 50) == 0, "large window: follows clear");
	}

	private static void roundAxisNumbers() {
		LabelRenderer y = new DefaultYLabelRenderer();
		checkAxis(y, 12, 30, "12 14 16 18 20 22 24 26 28 30");
		checkAxis(y, 1, 6, "1 2 3 4 5 6");
		checkAxis(y, 0, 1, "0 0.10 0.20 0.30 0.40 0.50 0.60 0.70 0.80 0.90 1");
		checkAxis(y, -7, 93, "0 10 20 30 40 50 60 70 80 90");
		checkAxis(y, 3.3, 47.9, "5 10 15 20 25 30 35 40 45");
		checkAxis(y, 5, 5, "5");
		checkAxis(new DefaultXLabelRenderer(), 1, 3, "1 2 3");
		checkAxis(y, 0, 2, "0 0.20 0.40 0.60 0.80 1 1.20 1.40 1.60 1.80 2");
		checkAxis(y, Double.MAX_VALUE, Double.NEGATIVE_INFINITY, "");
		check(new DefaultXLabelRenderer().format(2.5).equals("2.50"), "a fraction keeps its decimals");
		check(new TimeXLabelRenderer().getAxisValues(3, 13, 10).length == 11
				&& new TimeXLabelRenderer().getAxisValues(3, 13, 10)[1] == 4, "other renderers keep equal parts");
	}

	private static void checkAxis(LabelRenderer renderer, double min, double max, String expected) {
		StringBuilder actual = new StringBuilder();
		for (double value : renderer.getAxisValues(min, max, 10)) {
			actual.append(actual.length() == 0 ? "" : " ").append(renderer.format(value));
		}
		check(actual.toString().equals(expected), "axis " + min + " to " + max + ": " + actual);
	}

	private static void legendAndBarsLeaveTheAxisNumbersClear() {
		BarSeries bars = new BarSeries("bars");
		bars.addSample(1, 82);
		bars.addSample(2, 91);
		bars.addSample(3, 200);
		bars.setBarWidth(30);
		Dataset data = new Dataset();
		data.addSeries(bars);
		// after adding: the dataset gives each new series a color
		bars.setColor(Color.red);
		ChartPanel chart = new ChartPanel();
		chart.setDataset(data);
		chart.setShowSampleValue(false);
		chart.setShowLedger(true);
		final int[] yLabelRight = { Integer.MAX_VALUE };
		final int[] xLabelBottom = { 0 };
		chart.setYLabelRenderer(new DefaultYLabelRenderer() {
			@Override
			public void render(Graphics2D g, int x, int y, double value) {
				yLabelRight[0] = x;
			}
		});
		chart.setXLabelRenderer(new DefaultXLabelRenderer() {
			@Override
			public void render(Graphics2D g, int x, int y, double value) {
				xLabelBottom[0] = y + g.getFontMetrics().getHeight();
			}
		});
		chart.setSize(800, 450);
		BufferedImage image = paint(chart);
		int redInLabels = 0;
		int legendTop = image.getHeight();
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int rgb = image.getRGB(x, y);
				if (x < yLabelRight[0] && rgb == Color.red.getRGB() && y < xLabelBottom[0]) {
					redInLabels++;
				}
				if (rgb == Color.orange.getRGB()) {
					legendTop = Math.min(legendTop, y);
				}
			}
		}
		check(redInLabels == 0, "the first bar leaves the numbers up the side clear");
		check(legendTop < image.getHeight() && legendTop >= xLabelBottom[0],
				"the legend is below the numbers along the bottom: " + legendTop + " " + xLabelBottom[0]);
	}

	private static void titlesGetRoomOfTheirOwn() {
		Series s = new Series("s");
		s.addSample(1, 10);
		s.addSample(2, 20);
		Dataset data = new Dataset();
		data.addSeries(s);
		ChartPanel chart = new ChartPanel();
		chart.setDataset(data);
		chart.setShowLedger(true);
		chart.setSize(800, 450);
		BufferedImage plain = paint(chart);

		chart.setTitle("");
		chart.setXAxisTitle(null);
		check(differences(plain, paint(chart)) == 0, "no titles: the layout does not change");

		final int[] top = { Integer.MAX_VALUE };
		final int[] bottom = { 0 };
		chart.setYLabelRenderer(new DefaultYLabelRenderer() {
			@Override
			public void render(Graphics2D g, int x, int y, double value) {
				top[0] = Math.min(top[0], y);
				bottom[0] = Math.max(bottom[0], y);
			}
		});
		paint(chart);
		int plainTop = top[0];
		int plainBottom = bottom[0];
		top[0] = Integer.MAX_VALUE;
		bottom[0] = 0;
		chart.setTitle("Sales");
		chart.setXAxisTitle("Month");
		chart.setYAxisTitle("Units");
		BufferedImage titled = paint(chart);
		check(top[0] > plainTop && bottom[0] < plainBottom, "titles take room from the data");
		check(dark(titled, 200, 0, 700, top[0] - 15) > 0, "the title is drawn above the data");
		check(dark(titled, 0, 0, 30, 450) > 0, "the y axis name is drawn at the left");
		check(dark(titled, 200, bottom[0] + 20, 700, bottom[0] + 40) > 0, "the x axis name is drawn under the numbers");
		check("Sales".equals(chart.getTitle()) && "Month".equals(chart.getXAxisTitle())
				&& "Units".equals(chart.getYAxisTitle()), "the titles can be read back");
	}

	private static int dark(BufferedImage image, int left, int top, int right, int bottom) {
		int count = 0;
		for (int y = top; y < bottom; y++) {
			for (int x = left; x < right; x++) {
				if (image.getRGB(x, y) == Color.black.getRGB()) {
					count++;
				}
			}
		}
		return count;
	}

	private static void namesAlongTheBottom() {
		LabelRenderer names = new NameXLabelRenderer("Jan", "Feb", "Mar");
		checkAxis(names, 1, 3, "Jan Feb Mar");
		checkAxis(names, 0, 12, "Jan Feb Mar");
		checkAxis(names, 1.5, 2.5, "Feb");
		checkAxis(names, 5, 9, "");
		check(names.format(2.2).equals("Feb") && names.format(7).equals("7"), "nearest name, else the number");

		BufferedImage image = new BufferedImage(300, 50, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		names.render(g, 100, 10, 1);
		BufferedImage one = new BufferedImage(300, 50, BufferedImage.TYPE_INT_RGB);
		one.setData(image.getData());
		names.render(g, 105, 10, 2);
		check(differences(one, image) == 0, "a name that would overlap is left out");
		names.render(g, 200, 10, 3);
		check(differences(one, image) > 0, "a name with room is drawn");
		g.clearRect(0, 0, 300, 50);
		names.render(g, 100, 10, 1);
		check(differences(one, image) == 0, "the next drawing starts again");
		g.dispose();

		ChartPanel chart = new ChartPanel();
		chart.setXAxisNames("a", "b");
		check(chart.getXLabelRenderer().format(2).equals("b"), "the panel takes the names");
		chart.setXAxisNames();
		check(chart.getXLabelRenderer().format(2).equals("2"), "no names: numbers again");
	}

	private static void clearerNamesMatchTheOldOnes() {
		for (ISeries s : new ISeries[] { new Series("s"), new HiLoSeries("h") }) {
			s.setVisible(false);
			check(!s.isVisable() && !s.isVisible(), "setVisible hides the series");
			s.setVisable(true);
			check(s.isVisible(), "isVisible follows setVisable");
			IconRenderer icon = new DefaultSampleIconRenderer(null);
			s.setSampleIconRenderer(icon);
			check(s.getSampleIconRendere() == icon && s.getSampleIconRenderer() == icon, "icon renderer, both names");
		}
		ChartPanel chart = new ChartPanel();
		chart.setShowLegend(true);
		check(chart.isShowLedger() && chart.isShowLegend(), "setShowLegend shows the legend");
		chart.setShowLedger(false);
		check(!chart.isShowLegend(), "isShowLegend follows setShowLedger");
	}

	private static void slopeWhileAdding() throws InterruptedException {
		final Series s = new Series("s");
		s.addSample(0, 0);
		s.addSample(1, 1);
		final AtomicBoolean done = new AtomicBoolean();
		Thread writer = new Thread(() -> {
			for (int i = 2; !done.get(); i++) {
				s.addSample(i % 1000, i % 1000);
			}
		});
		writer.start();
		try {
			for (int i = 0; i < 20_000; i++) {
				s.getSlope(4);
				s.getYIntercept(4);
				s.getProjectedY(4, i);
			}
		} catch (Exception e) {
			check(false, "slope while adding samples: " + e);
		} finally {
			done.set(true);
			writer.join();
		}
	}

	private static void addingWhileDrawing() throws InterruptedException {
		final Series s = new Series("s");
		for (int i = 0; i < 2000; i++) {
			s.addSample(i, i % 100);
		}
		final Dataset data = new Dataset();
		data.addSeries(s);
		ChartPanel chart = new ChartPanel();
		chart.setDataset(data);
		chart.setSize(800, 500);

		final Throwable[] error = new Throwable[1];
		final AtomicBoolean done = new AtomicBoolean();
		Thread writer = new Thread(() -> {
			try {
				// keep changing the series for as long as the chart is being drawn
				for (int i = 2000; !done.get(); i++) {
					s.addSample(i, i % 100);
					if (s.size() > 4000) {
						s.clear();
					}
					if (i % 100_000 == 0 && data.getSeries().size() < 20) {
						data.addSeries(new Series("extra" + i).addSample(1, 1));
					}
				}
			} catch (Throwable e) {
				error[0] = e;
			}
		});
		writer.start();
		try {
			for (int i = 0; i < 300; i++) {
				chart.repaint();
				paint(chart);
			}
		} catch (Exception e) {
			check(false, "drawing while adding samples: " + e);
		} finally {
			done.set(true);
			writer.join();
		}
		check(error[0] == null, "adding samples while drawing: " + error[0]);
	}

	private static void mouseMovementDoesNotDrawTheData() {
		CountingSeries s = new CountingSeries();
		ChartPanel chart = chartOf(s);
		paint(chart);
		for (int x = 100; x < 400; x += 10) {
			move(chart, x, 200);
			paint(chart);
		}
		check(s.draws == 1, "moving the mouse drew the data " + s.draws + " times, expected 1");
	}

	private static void changesDrawTheDataAgain() {
		CountingSeries s = new CountingSeries();
		ChartPanel chart = chartOf(s);
		paint(chart);

		s.addSample(3, 30);
		chart.repaint();
		paint(chart);
		check(s.draws == 2, "repaint() draws new data");

		chart.updateUI();
		paint(chart);
		check(s.draws == 3, "updateUI() draws the data again");

		chart.setSize(900, 500);
		paint(chart);
		check(s.draws == 4, "a new size draws the data again");

		chart.setShowIcon(false);
		paint(chart);
		check(s.draws == 5, "changing a setting draws the data again");
	}

	private static void crosshairLeavesNoTrail() {
		ChartPanel chart = chartOf(new CountingSeries());
		BufferedImage before = paint(chart);
		move(chart, 300, 200);
		BufferedImage withCrosshair = paint(chart);
		check(differences(before, withCrosshair) > 0, "the crosshair is drawn");
		move(chart, 5, 5);
		check(differences(before, paint(chart)) == 0, "the crosshair is gone after the mouse leaves the data");
	}

	private static void rejectsValuesThatAreNotNumbers() {
		Series s = new Series("s");
		s.addSample(1, 10);
		check(rejected(() -> s.addSample(2, Double.NaN)), "NaN y is rejected");
		check(rejected(() -> s.addSample(Double.POSITIVE_INFINITY, 1)), "infinite x is rejected");
		check(rejected(() -> new HiLoSeries("h").addSample(1, 1, 2, Double.NaN)), "NaN high is rejected");
		java.util.Map<Double, ISample> bad = new java.util.TreeMap<>();
		bad.put(5.0, new DoubleSample(Double.NaN));
		check(rejected(() -> s.setSamples(bad)), "setSamples rejects NaN");
		check(s.size() == 1 && s.getMaxY() == 10, "rejected samples change nothing");
	}

	private static boolean rejected(Runnable action) {
		try {
			action.run();
			return false;
		} catch (IllegalArgumentException e) {
			return true;
		}
	}

	private static void hiLoKeepsSingleValues() {
		HiLoSeries h = new HiLoSeries("h", new double[] { 1, 2 }, new double[] { 3, 4 });
		check(h.size() == 2 && h.getMinY() == 3 && h.getMaxY() == 4, "the array constructor keeps its samples");
		check(h.addSample(3, 5.0) == h && h.size() == 3, "addSample(x, y) adds and returns the series");
		check(rejected(() -> h.addSample(4, new CandelstickSample(1))), "an unsupported sample is not dropped silently");
	}

	private static void sampleLimitTrimsHiLo() {
		HiLoSeries h = new HiLoSeries("h");
		for (int i = 0; i < 100; i++) {
			h.addSample(i, i, i + 1, i + 2);
		}
		Dataset data = new Dataset();
		data.addSeries(h);
		data.setMaxSampleSize(10);
		data.removOverflow();
		check(h.size() == 10, "the sample limit trims a HiLo series, size " + h.size());
		check(h.getMinX() == 90 && h.getMinY() == 90 && h.getMaxY() == 101, "HiLo limits after trimming");
		h.setMaxSampleCount(5);
		check(h.size() == 5 && h.getMinX() == 95, "limits after setMaxSampleCount");
	}

	private static void sampleLimitIsPerSeries() {
		Series dense = new Series("dense");
		Series sparse = new Series("sparse");
		for (int i = 0; i < 100; i++) {
			dense.addSample(i, 1);
		}
		sparse.addSample(1, 1);
		sparse.addSample(2, 2);
		Dataset data = new Dataset();
		data.addSeries(dense);
		data.addSeries(sparse);
		data.setMaxSampleSize(10);
		data.removOverflow();
		check(dense.size() == 10 && dense.getMinX() == 90, "a long series is trimmed to the limit");
		check(sparse.size() == 2, "a short series keeps its samples, size " + sparse.size());
	}

	private static void zoomingOutLeavesNothingBehind() {
		ChartPanel chart = chartOf(new CountingSeries());
		chart.setScale(0.5);
		BufferedImage image = new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		try {
			g.setColor(Color.magenta);
			g.fillRect(0, 0, image.getWidth(), image.getHeight());
			chart.paint(g);
		} finally {
			g.dispose();
		}
		check(image.getRGB(700, 400) == Color.white.getRGB(), "zoomed out, the rest of the panel is cleared");
	}

	private static void tooltipSettingsAreRestored() {
		ToolTipManager manager = ToolTipManager.sharedInstance();
		int initial = manager.getInitialDelay();
		int dismiss = manager.getDismissDelay();
		ChartPanel chart = chartOf(new CountingSeries());
		paint(chart);

		mouse(chart, MouseEvent.MOUSE_ENTERED, 300, 200);
		move(chart, 300, 200);
		check(manager.getInitialDelay() == 0, "over the chart the tooltip shows at once");
		move(chart, 5, 5);
		MouseEvent margin = new MouseEvent(chart, MouseEvent.MOUSE_MOVED, 0, 0, 5, 5, 0, false);
		check(chart.getToolTipText(margin) == null, "no tooltip outside the data");
		mouse(chart, MouseEvent.MOUSE_EXITED, -1, -1);
		check(manager.getInitialDelay() == initial && manager.getDismissDelay() == dismiss,
				"the application's tooltip delays are put back");
	}

	private static void mouse(ChartPanel chart, int id, int x, int y) {
		chart.dispatchEvent(new MouseEvent(chart, id, System.currentTimeMillis(), 0, x, y, 0, false));
	}

	private static void thinnedDrawingLooksTheSame() {
		// far more samples than columns, then far fewer
		for (int count : new int[] { 20_000, 30 }) {
			java.util.Random random = new java.util.Random(1);
			Series line = new Series("line");
			BarSeries bars = new BarSeries("bars");
			for (int i = 0; i < count; i++) {
				double value = random.nextInt(1000) - 300;
				line.addSample(i, value);
				bars.addSample(i, value);
			}
			for (Series s : new Series[] { line, bars }) {
				s.setStrokeWidth(count > 100 ? 1 : 3);
				s.setColor(Color.black);
				Dataset data = new Dataset();
				BufferedImage drawn = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
				BufferedImage expected = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
				Graphics2D g = drawn.createGraphics();
				Graphics2D all = expected.createGraphics();
				try {
					// the drawing is black, so it needs something else to show on
					for (Graphics2D each : new Graphics2D[] { g, all }) {
						each.setColor(Color.white);
						each.fillRect(0, 0, 600, 400);
						each.setColor(Color.black);
					}
					s.render(data, g, 0, count, -300, 700, 580, 20, 380, 20, false, false);
					drawEverySample(data, all, s, count);
				} finally {
					g.dispose();
					all.dispose();
				}
				check(drawn.getRGB(0, 0) == Color.white.getRGB() && hasBlack(drawn), s.getName() + " was drawn");
				check(differences(drawn, expected) == 0, s.getName() + " with " + count + " samples looks as before, "
						+ differences(drawn, expected) + " pixels differ");
			}
		}
	}

	private static boolean hasBlack(BufferedImage image) {
		for (int x = 0; x < image.getWidth(); x++) {
			for (int y = 0; y < image.getHeight(); y++) {
				if (image.getRGB(x, y) == Color.black.getRGB()) {
					return true;
				}
			}
		}
		return false;
	}

	/** The straightforward drawing: one line or bar for every sample */
	private static void drawEverySample(IDataset data, Graphics2D g, Series s, int count) {
		g.setColor(Color.black);
		g.setStroke(new BasicStroke((float) s.getStrokeWidth()));
		int lastX = 0;
		int lastY = 0;
		boolean first = true;
		for (java.util.Map.Entry<Double, ISample> sample : s.getSamples().entrySet()) {
			int x = data.getPointFromValue(sample.getKey(), 580, 0, count, 20) + 20;
			int y = 380 - data.getPointFromValue(sample.getValue().asDouble(), 380, -300, 700, 20);
			if (s instanceof BarSeries) {
				int base = 380 - data.getPointFromValue(0, 380, -300, 700, 20);
				g.fillRect(x - 4, Math.min(y, base), 8, Math.abs(base - y));
			} else if (!first) {
				g.drawLine(lastX, lastY, x, y);
			}
			first = false;
			lastX = x;
			lastY = y;
		}
	}

	private static void positionsFollowTheZoom() {
		// the line tool on a zoomed and panned chart
		ChartPanel chart = chartOf(new CountingSeries());
		chart.setScale(2);
		chart.setOrigin(new java.awt.Point(-200, -100));
		chart.addTool(new LineTool());
		BufferedImage before = paint(chart);
		drag(chart, 0, 300, 200, 500, 300);
		mouse(chart, MouseEvent.MOUSE_RELEASED, 500, 300);
		check(changedNear(before, paint(chart), 400, 250), "the tool's line is under the mouse when zoomed");

		// the box drawn while selecting an area
		chart = chartOf(new CountingSeries());
		chart.setScale(2);
		before = paint(chart);
		drag(chart, InputEvent.CTRL_DOWN_MASK, 300, 200, 500, 300);
		check(changedNear(before, paint(chart), 400, 200), "the selection box is under the mouse when zoomed");

		// the crosshair inside the selected area
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_RELEASED, 0, InputEvent.CTRL_DOWN_MASK, 500,
				300, 1, false, MouseEvent.BUTTON1));
		chart.setScale(1);
		BufferedImage selected = paint(chart);
		BufferedImage whole = paint(chartOf(new CountingSeries()));
		check(differences(whole, selected) > 0, "an area is selected");
		before = selected;
		move(chart, 600, 250);
		BufferedImage after = paint(chart);
		check(changedNear(before, after, 600, 100), "in a selected area the crosshair is at the mouse, across");
		check(changedNear(before, after, 100, 250), "in a selected area the crosshair is at the mouse, down");
	}

	/** Press at the first point and drag to the second with the left button */
	private static void drag(ChartPanel chart, int keys, int x1, int y1, int x2, int y2) {
		int held = InputEvent.BUTTON1_DOWN_MASK | keys;
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_PRESSED, 0, held, x1, y1, 1, false,
				MouseEvent.BUTTON1));
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_DRAGGED, 0, held, x2, y2, 0, false,
				MouseEvent.BUTTON1));
	}

	/** A drag with the button let go at the end, as is needed to select an area */
	private static void dragAndRelease(ChartPanel chart, int keys, int x1, int y1, int x2, int y2) {
		drag(chart, keys, x1, y1, x2, y2);
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_RELEASED, 0, keys, x2, y2, 1, false,
				MouseEvent.BUTTON1));
	}

	/** True if any pixel within a few of the point differs, allowing for the width of a zoomed line */
	private static boolean changedNear(BufferedImage a, BufferedImage b, int x, int y) {
		for (int i = x - 6; i <= x + 6; i++) {
			for (int j = y - 6; j <= y + 6; j++) {
				if (a.getRGB(i, j) != b.getRGB(i, j)) {
					return true;
				}
			}
		}
		return false;
	}

	private static void seriesSetAsAListCanBeDrawn() {
		Series plain = new Series("plain");
		plain.addSample(1, 1);
		plain.addSample(2, 2);
		Series colored = new Series("colored");
		colored.addSample(1, 2);
		colored.setColor(Color.red);
		java.util.List<ISeries> list = new java.util.ArrayList<>();
		list.add(plain);
		list.add(colored);
		Dataset data = new Dataset();
		data.setSeries(list);
		check(plain.getSampleIconRendere() != null && plain.getColor() != null, "setSeries gives an icon and a color");
		check(colored.getColor() == Color.red, "setSeries keeps a series' own color");
		for (ISeries s : data.getSeries()) {
			data.getSeries().add(new Series("added " + s.getName()).addSample(1, 1));
		}
		check(data.getSeries().size() == 4, "series can be added while looping over them");

		ChartPanel chart = new ChartPanel();
		chart.setDataset(data);
		chart.setShowLedger(true);
		chart.setSize(800, 500);
		try {
			paint(chart);
		} catch (RuntimeException e) {
			check(false, "drawing series that were set as a list: " + e);
		}
	}

	private static void legendBoxesAreCheckedWhenVisible() throws Exception {
		Series shown = new Series("shown");
		shown.addSample(1, 1);
		Series hidden = new Series("hidden");
		hidden.addSample(1, 2);
		hidden.setVisable(false);
		Dataset data = new Dataset();
		data.addSeries(shown);
		data.addSeries(hidden);

		ChartControlPanel control = new ChartControlPanel(new ChartPanel());
		control.setDetaSet(data);
		ChartComboPanel combo = new ChartComboPanel();
		combo.setMainDetaSet(data);
		// the legends are built later, on the event thread
		SwingUtilities.invokeAndWait(() -> { });

		for (java.awt.Container panel : new java.awt.Container[] { control, combo }) {
			String name = panel.getClass().getSimpleName();
			check(box(panel, "shown").isSelected(), name + ": a visible series is checked");
			check(!box(panel, "hidden").isSelected(), name + ": a hidden series is not checked");
		}
	}

	/** The check box with the given text, however deep in the panel, or null */
	private static JCheckBox box(java.awt.Container parent, String text) {
		for (java.awt.Component child : parent.getComponents()) {
			if (child instanceof JCheckBox && text.equals(((JCheckBox) child).getText())) {
				return (JCheckBox) child;
			}
			if (child instanceof java.awt.Container) {
				JCheckBox found = box((java.awt.Container) child, text);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	private static void closingATwiceChosenToolRestoresTheCursor() {
		ChartPanel chart = chartOf(new CountingSeries());
		chart.addTool(new LineTool());
		chart.addTool(new LineTool());
		check(chart.getCursor().getType() == Cursor.CROSSHAIR_CURSOR, "a tool shows the crosshair");
		chart.closeTool();
		check(chart.getCursor().getType() == Cursor.DEFAULT_CURSOR, "closing it puts the usual cursor back");
	}

	private static void everyHiLoSampleHasItsBar() {
		for (boolean line : new boolean[] { true, false }) {
			HiLoSeries h = new HiLoSeries("h");
			h.addSample(10, 20, 50, 80);
			h.addSample(90, 20, 50, 80);
			h.setDrawLine(line);
			h.setColor(Color.black);
			BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = image.createGraphics();
			try {
				g.setColor(Color.white);
				g.fillRect(0, 0, 100, 100);
				// one pixel for each unit of x and y, with y measured up from 100
				h.render(new Dataset(), g, 0, 100, 0, 100, 100, 0, 100, 0, false, false);
			} finally {
				g.dispose();
			}
			for (int x : new int[] { 10, 90 }) {
				check(image.getRGB(x, 25) == Color.black.getRGB() && image.getRGB(x, 75) == Color.black.getRGB(),
						"bar at " + x + ", line " + (line ? "on" : "off"));
				check(image.getRGB(x + 3, 20) == Color.black.getRGB(), "cap at " + x + ", line " + line);
			}
		}
	}

	private static void savedImageHoldsOnlyTheChart() throws Exception {
		class Saving extends ChartPanel {
			private static final long serialVersionUID = 1L;

			void save(File file) throws IOException {
				writeImage(file);
			}
		}
		Series s = new Series("s");
		s.addSample(1, 10);
		s.addSample(2, 20);
		Dataset data = new Dataset();
		data.addSeries(s);
		Saving chart = new Saving();
		chart.setDataset(data);
		chart.setSize(800, 500);

		File file = File.createTempFile("chart", ".png");
		try {
			chart.save(file);
			BufferedImage without = ImageIO.read(file);
			move(chart, 300, 200);
			chart.save(file);
			check(differences(without, ImageIO.read(file)) == 0, "the crosshair is not saved");
			check(differences(without, paint(chart)) > 0, "the crosshair is still on the screen");
		} finally {
			file.delete();
		}
		try {
			chart.save(new File(file, "no such folder"));
			check(false, "a failed save is reported");
		} catch (IOException expected) {
			// what should happen
		}
	}

	private static void imageIsWrittenInTheBackground() throws Exception {
		final CountDownLatch release = new CountDownLatch(1);
		final AtomicBoolean reported = new AtomicBoolean();
		class Saving extends ChartPanel {
			private static final long serialVersionUID = 1L;

			@Override
			protected void writePng(BufferedImage image, File file) throws IOException {
				try {
					release.await(10, TimeUnit.SECONDS);
				} catch (InterruptedException e) {
					throw new IOException(e);
				}
				super.writePng(image, file);
			}

			@Override
			protected void showSaveFailure(File file, Exception exc) {
				reported.set(SwingUtilities.isEventDispatchThread());
			}

			Thread save(File file) {
				return saveImageInBackground(file);
			}
		}
		Series s = new Series("s");
		s.addSample(1, 10);
		s.addSample(2, 20);
		Dataset data = new Dataset();
		data.addSeries(s);
		Saving chart = new Saving();
		chart.setDataset(data);
		chart.setSize(800, 500);

		File file = File.createTempFile("chart", ".png");
		try {
			Thread writer = chart.save(file);
			check(writer.isAlive() && file.length() == 0, "save returns before the file is written");
			release.countDown();
			writer.join(10_000);
			BufferedImage saved = ImageIO.read(file);
			check(saved != null && saved.getWidth() == 800 && saved.getHeight() == 500, "the image is written");

			chart.save(new File(file, "no such folder")).join(10_000);
			SwingUtilities.invokeAndWait(new Runnable() {
				@Override
				public void run() {
				}
			});
			check(reported.get(), "a failed background save is reported on the UI thread");
		} finally {
			release.countDown();
			file.delete();
		}
	}

	private static void sampleLimitAppliesWithoutPainting() {
		Dataset data = new Dataset();
		Series up = new Series("up");
		data.addSeries(up);
		data.setMaxSampleSize(10);
		Series down = new Series("down");
		HiLoSeries hiLo = new HiLoSeries("hilo");
		data.addSeries(down);
		data.addSeries(hiLo);
		for (int i = 0; i < 1000; i++) {
			up.addSample(i, i);
			down.addSample(i, -i);
			hiLo.addSample(i, i - 1, i, i + 1);
		}
		check(up.size() == 10 && down.size() == 10 && hiLo.size() == 10, "the limit applies as samples are added");
		check(up.getMinX() == 990 && up.getMaxX() == 999 && up.getMinY() == 990 && up.getMaxY() == 999,
				"limits of a rising series");
		check(down.getMinY() == -999 && down.getMaxY() == -990, "limits of a falling series");
		check(hiLo.getMinY() == 989 && hiLo.getMaxY() == 1000, "limits of a HiLo series");
		up.addSample(5, 5000);
		check(up.size() == 10 && up.getMaxY() == 999 && up.getMinX() == 990, "a sample older than all is not kept");

		data.setMaxSampleSize(-1);
		up.addSample(2000, 1);
		check(up.size() == 11, "the limit can be taken off");
	}

	private static void samplesCanBeReadWhileAdding() throws InterruptedException {
		final Series s = new Series("s");
		for (int i = 0; i < 1000; i++) {
			s.addSample(i, i);
		}
		final AtomicBoolean done = new AtomicBoolean();
		Thread writer = new Thread(() -> {
			for (int i = 1000; !done.get(); i++) {
				s.addSample(i, i);
				if (s.size() > 2000) {
					s.clear();
				}
			}
		});
		writer.start();
		try {
			for (int i = 0; i < 2000; i++) {
				for (ISample sample : s.getSamples().values()) {
					sample.asDouble();
				}
			}
		} catch (Exception e) {
			check(false, "looping over the samples while adding: " + e);
		} finally {
			done.set(true);
			writer.join();
		}

		for (ISeries series : new ISeries[] { s, new HiLoSeries("h").addSample(1, 1, 2, 3) }) {
			series.addSample(5000, 1);
			try {
				series.getSamples().clear();
				check(false, "the returned samples are read-only");
			} catch (UnsupportedOperationException expected) {
				check(series.size() > 0, "the series keeps its samples");
			}
		}
	}

	private static void addSeriesKeepsAChosenColor() {
		Series chosen = new Series("chosen");
		chosen.setColor(Color.red);
		IconRenderer icon = new DefaultSampleIconRenderer(Dataset.getIcons()[1]);
		chosen.setSampleIconRendere(icon);
		Series plain = new Series("plain");
		Dataset data = new Dataset();
		data.addSeries(chosen);
		data.addSeries(plain);
		check(chosen.getColor() == Color.red && chosen.getSampleIconRendere() == icon,
				"addSeries keeps a series' own color and icon");
		check(plain.getColor() != null && plain.getSampleIconRendere() != null, "addSeries gives an icon and a color");
	}

	private static void selectedAreaTooltipShowsLargeValues() {
		Series s = new Series("large");
		s.addSample(1, 30_000_000);
		s.addSample(2, 90_000_000);
		Dataset data = new Dataset();
		data.addSeries(s);
		ChartPanel chart = new ChartPanel();
		chart.setDataset(data);
		chart.setSize(800, 500);
		chart.setScale(1.5);
		paint(chart);
		// select the upper part of the chart, then point at it
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK | InputEvent.CTRL_DOWN_MASK, 150, 60, 900, 300);
		move(chart, 400, 100);
		String tip = chart.getToolTipText();
		double value = tip == null ? 0 : Double.parseDouble(tip.substring(tip.lastIndexOf(',') + 1));
		check(value > 30_000_000 && value < 90_000_000, "tooltip of a selected area: " + tip);
	}

	private static void smallValuesKeepTheirDigits() {
		checkAxis(new DefaultYLabelRenderer(), 0.001, 0.004,
				"0.001 0.0015 0.002 0.0025 0.003 0.0035 0.004");
		LabelRenderer y = new DefaultYLabelRenderer();
		check(y.format(0.5).equals("0.50") && y.format(-0.0015).equals("-0.0015") && y.format(12.345678).equals("12.35"),
				"other values keep two decimals");
	}

	private static void highResolutionScreensGetEveryPixel() {
		ChartPanel chart = chartOf(new Series("s"));
		BufferedImage sharp = paintAt(chart, 2);
		int fine = 0;
		for (int x = 0; x + 1 < sharp.getWidth(); x += 2) {
			for (int y = 0; y + 1 < sharp.getHeight(); y += 2) {
				int rgb = sharp.getRGB(x, y);
				if (sharp.getRGB(x + 1, y) != rgb || sharp.getRGB(x, y + 1) != rgb) {
					fine++;
				}
			}
		}
		check(fine > 100, "at twice the resolution the chart has detail smaller than a unit: " + fine);
		check(differences(paint(chart), paint(chart)) == 0, "back at normal resolution the chart is stable");
	}

	private static BufferedImage paintAt(ChartPanel chart, double scale) {
		BufferedImage image = new BufferedImage((int) (chart.getWidth() * scale), (int) (chart.getHeight() * scale),
				BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		try {
			g.scale(scale, scale);
			chart.paint(g);
		} finally {
			g.dispose();
		}
		return image;
	}

	private static void zoomedChartsAreDrawnNotEnlarged() {
		ChartPanel chart = chartOf(new Series("s"));
		chart.setScale(3);
		BufferedImage zoomed = paint(chart);
		// an enlarged picture would be made of 3 x 3 blocks of one color
		int fine = 0;
		for (int x = 0; x + 2 < zoomed.getWidth(); x += 3) {
			for (int y = 0; y + 2 < zoomed.getHeight(); y += 3) {
				int rgb = zoomed.getRGB(x, y);
				if (zoomed.getRGB(x + 2, y) != rgb || zoomed.getRGB(x, y + 2) != rgb) {
					fine++;
				}
			}
		}
		check(fine > 100, "a zoomed chart has detail smaller than the zoom: " + fine);
		chart.setScale(1);
		BufferedImage normal = paint(chart);
		chart.setScale(3);
		check(differences(paint(chart), zoomed) == 0 && differences(normal, zoomed) > 0,
				"changing the zoom draws the chart again");
	}

	private static void smallMoneyAndNumbersKeepTheirDigits() {
		Locale before = Locale.getDefault();
		try {
			Locale.setDefault(Locale.US);
			LabelRenderer money = new CurrencyYLabelRenderer();
			check(money.format(0.0015).equals("$0.0015") && money.format(0.5).equals("$0.50")
					&& money.format(0).equals("$0.00") && money.format(1234.5).equals("$1,234.50"),
					"money: " + money.format(0.0015) + " " + money.format(0.5));
			LabelRenderer large = new LargeNumberYLabelRenderer();
			check(large.format(0.0015).equals("0.0015") && large.format(0.5).equals("0.5")
					&& large.format(2500).equals("2.5K "), "large numbers: " + large.format(0.0015));
		} finally {
			Locale.setDefault(before);
		}
	}

	/** A panel that notes the menus it would show, as none can be shown here */
	private static class MenuPanel extends ChartPanel {
		private static final long serialVersionUID = 1L;
		String menus = "";

		@Override
		protected void showMenu(JPopupMenu menu, Point at) {
			menus += menu.getLabel() + " " + at.x + "," + at.y + ";";
		}
	}

	private static MenuPanel menuPanel() {
		MenuPanel chart = new MenuPanel();
		Series s = new Series("s");
		s.addSample(1, 10);
		s.addSample(2, 20);
		Dataset data = new Dataset();
		data.addSeries(s);
		chart.setDataset(data);
		chart.setSize(800, 500);
		chart.setShowLegend(true);
		paint(chart);
		return chart;
	}

	private static void click(ChartPanel chart, int button, int keys, boolean trigger, int x, int y) {
		for (int id : new int[] { MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED }) {
			chart.dispatchEvent(new MouseEvent(chart, id, System.currentTimeMillis(), keys, x, y, 1,
					trigger && id == MouseEvent.MOUSE_PRESSED, button));
		}
	}

	private static void oneMenuPerClick() {
		MenuPanel chart = menuPanel();
		ISeries s = chart.getDataset().getSeries().get(0);
		// the legend is one entry, centered under the chart
		int x = 400;
		int y = 500 - 12;
		click(chart, 3, 0, true, x, y);
		check(chart.menus.equals("Actions 400,488;"), "right-click on the legend: " + chart.menus);
		chart.menus = "";
		click(chart, 3, 0, true, 300, 200);
		check(chart.menus.equals("Edit 300,200;"), "right-click on the chart: " + chart.menus);
		chart.menus = "";
		click(chart, 1, InputEvent.CTRL_DOWN_MASK, true, x, y);
		check(chart.menus.equals("Actions 400,488;") && s.isVisable(), "Ctrl-click on the legend: " + chart.menus);
		chart.menus = "";
		click(chart, 1, 0, false, x, y);
		check(chart.menus.isEmpty() && !s.isVisable(), "a plain click still hides the series");
		chart.setScale(2);
		paint(chart);
		chart.menus = "";
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK | InputEvent.CTRL_DOWN_MASK, 150, 60, 500, 300);
		check(chart.menus.isEmpty(), "a Ctrl-drag selects and opens no menu: " + chart.menus);
	}

	private static void draggingMovesASelectedArea() {
		ChartPanel chart = chartOf(new Series("s"));
		chart.setScale(2);
		paint(chart);
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK | InputEvent.CTRL_DOWN_MASK, 150, 60, 500, 300);
		BufferedImage selected = paint(chart);
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK, 300, 200, 200, 150);
		check(differences(selected, paint(chart)) > 0, "a drag moves the selected area");
		check(chart.getOrigin().x == 0 && chart.getOrigin().y == 0, "and nothing else: " + chart.getOrigin());
	}

	private static void selectionBoxShowsInEveryDirection() {
		ChartPanel chart = chartOf(new Series("s"));
		chart.setScale(2);
		BufferedImage before = paint(chart);
		int keys = InputEvent.BUTTON1_DOWN_MASK | InputEvent.CTRL_DOWN_MASK;
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), keys, 500,
				300, 1, false, 1));
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_DRAGGED, System.currentTimeMillis(), keys, 150,
				60, 1, false, 1));
		check(differences(before, paint(chart)) > 0, "the box shows when dragging up and to the left");
	}

	private static void hiddenLegendTakesNoClicks() {
		MenuPanel chart = menuPanel();
		chart.setShowLegend(false);
		paint(chart);
		click(chart, 1, 0, false, 400, 488);
		check(chart.getDataset().getSeries().get(0).isVisable(), "a click where the legend was hides nothing");
	}

	private static void topMarginCanBeSet() {
		ChartPanel chart = chartOf(new Series("s"));
		BufferedImage before = paint(chart);
		chart.setYpad(100);
		BufferedImage after = paint(chart);
		check(chart.getYpad() == 100 && differences(before, after) > 0, "setYpad moves the data down: " + chart.getYpad());
		chart.setTitle("Title");
		paint(chart);
		check(chart.getYpad() > 100, "the title takes room above that");
	}

	private static void dragSelectsAnArea() {
		ChartPanel chart = chartOf(new Series("s"));
		BufferedImage whole = paint(chart);
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK, 300, 200, 304, 203);
		check(differences(whole, paint(chart)) == 0, "a shaky click selects nothing");
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK, 150, 60, 500, 300);
		check(differences(whole, paint(chart)) > 0, "a drag at normal size selects an area");
		click(chart, 1, 0, false, 400, 250);
		check(differences(whole, paint(chart)) == 0, "a click shows the whole chart again");
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK | InputEvent.CTRL_DOWN_MASK, 150, 60, 500, 300);
		check(differences(whole, paint(chart)) > 0, "so does a Ctrl-drag");
		ChartPanel noAxes = chartOf(new Series("s"));
		noAxes.setShowAxis(false);
		BufferedImage before = paint(noAxes);
		dragAndRelease(noAxes, InputEvent.BUTTON1_DOWN_MASK, 150, 60, 500, 300);
		check(differences(before, paint(noAxes)) == 0, "without axes, as on a pie, a plain drag selects nothing");
	}

	private static void scroll(ChartPanel chart, int keys, double rotation) {
		chart.dispatchEvent(new MouseWheelEvent(chart, MouseEvent.MOUSE_WHEEL, System.currentTimeMillis(), keys, 400,
				250, 400, 250, 0, false, MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, (int) rotation, rotation));
	}

	private static void scrollWithCtrlOrCommandZooms() {
		ChartPanel chart = chartOf(new Series("s"));
		paint(chart);
		scroll(chart, InputEvent.META_DOWN_MASK, -2);
		double zoomed = chart.getScale();
		check(zoomed > 1, "Command-scroll zooms in: " + zoomed);
		Point origin = new Point(chart.getOrigin());
		check(Math.abs((400 - origin.x) / zoomed - 400) < 2, "around the mouse: " + origin);
		scroll(chart, 0, 0.4);
		check(chart.getOrigin().y < origin.y, "a small trackpad step still moves a zoomed chart");
		scroll(chart, InputEvent.CTRL_DOWN_MASK, 10);
		check(chart.getScale() == 1 && chart.getOrigin().equals(new Point(0, 0)), "Ctrl-scroll zooms back out");
		scroll(chart, InputEvent.CTRL_DOWN_MASK, -3);
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 400, 250,
				2, false, 1));
		check(chart.getScale() == 1, "a double-click shows the whole chart");
		JScrollPane pane = new JScrollPane(chart);
		pane.setSize(600, 300);
		pane.doLayout();
		pane.getViewport().doLayout();
		pane.validate();
		scroll(chart, 0, 3);
		check(pane.getViewport().getViewPosition().y > 0, "a plain scroll at normal size scrolls a pane around the chart");
	}

	private static JButton button(java.awt.Container parent, String text) {
		for (java.awt.Component child : parent.getComponents()) {
			if (child instanceof JButton && text.equals(((JButton) child).getText())) {
				return (JButton) child;
			}
			if (child instanceof java.awt.Container) {
				JButton found = button((java.awt.Container) child, text);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	private static void resetScaleShowsTheWholeChart() {
		ChartPanel controlled = chartOf(new Series("s"));
		ChartControlPanel control = new ChartControlPanel(controlled);
		ChartComboPanel combo = new ChartComboPanel();
		ChartPanel line = combo.getLineChartPanel();
		line.setDataset(controlled.getDataset());
		line.setSize(800, 500);
		for (Object[] pair : new Object[][] { { control, controlled }, { combo, line } }) {
			ChartPanel chart = (ChartPanel) pair[1];
			BufferedImage whole = paint(chart);
			dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK, 150, 60, 500, 300);
			check(differences(whole, paint(chart)) > 0, "an area is selected");
			button((java.awt.Container) pair[0], "Reset Scale").doClick();
			check(differences(whole, paint(chart)) == 0, "Reset Scale shows the whole chart: " + pair[0].getClass().getSimpleName());
		}
	}

	private static void selectedAreaMovesSmoothly() {
		ChartPanel chart = chartOf(new Series("s"));
		paint(chart);
		// a small area, so that one chart unit is many pixels
		dragAndRelease(chart, InputEvent.BUTTON1_DOWN_MASK, 300, 200, 380, 250);
		BufferedImage start = paint(chart);
		drag(chart, InputEvent.BUTTON1_DOWN_MASK, 400, 250, 399, 249);
		check(differences(start, paint(chart)) > 0, "a drag of one pixel moves a selected area");
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_RELEASED, 0, 0, 399, 249, 1, false,
				MouseEvent.BUTTON1));
		BufferedImage moved = paint(chart);
		scroll(chart, 0, 2);
		check(differences(moved, paint(chart)) > 0, "a scroll moves a selected area");
	}

	private static void copyPutsThePictureOnTheClipboard() {
		// a clipboard of our own, so that the real one is left alone
		final Clipboard board = new Clipboard("test");
		final JPopupMenu[] menu = new JPopupMenu[1];
		ChartPanel chart = new ChartPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			protected Clipboard clipboard() {
				return board;
			}

			@Override
			protected void showMenu(JPopupMenu shown, Point at) {
				menu[0] = shown;
			}
		};
		chart.setDataset(chartOf(new Series("s")).getDataset());
		chart.setSize(800, 500);
		click(chart, 3, 0, true, 300, 200);
		for (java.awt.Component item : menu[0].getComponents()) {
			if (item instanceof JMenuItem && "Copy".equals(((JMenuItem) item).getText())) {
				((JMenuItem) item).doClick(0);
			}
		}
		try {
			BufferedImage copied = (BufferedImage) board.getData(DataFlavor.imageFlavor);
			check(copied.getWidth() == 800 && copied.getHeight() == 500, "Copy puts the chart on the clipboard");
		} catch (Exception e) {
			check(false, "Copy puts the chart on the clipboard: " + e);
		}
	}

	private static ChartPanel chartOf(Series s) {
		s.addSample(1, 10);
		s.addSample(2, 20);
		Dataset data = new Dataset();
		data.addSeries(s);
		ChartPanel chart = new ChartPanel();
		chart.setDataset(data);
		chart.setSize(800, 500);
		return chart;
	}

	private static BufferedImage paint(ChartPanel chart) {
		BufferedImage image = new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		try {
			chart.paint(g);
		} finally {
			g.dispose();
		}
		return image;
	}

	private static void move(ChartPanel chart, int x, int y) {
		chart.dispatchEvent(new MouseEvent(chart, MouseEvent.MOUSE_MOVED, System.currentTimeMillis(), 0, x, y, 0, false));
	}

	private static int differences(BufferedImage a, BufferedImage b) {
		int count = 0;
		for (int x = 0; x < a.getWidth(); x++) {
			for (int y = 0; y < a.getHeight(); y++) {
				if (a.getRGB(x, y) != b.getRGB(x, y)) {
					count++;
				}
			}
		}
		return count;
	}
}
