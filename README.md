# Parley Simple Chart

Basic charts for Java Swing, without much to learn.

There are three things to know:

1. A **series** holds the points.
2. A **dataset** holds one or more series.
3. A **chart panel** draws the dataset. It is an ordinary `JPanel`.

## Your first chart

```java
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import us.bringardner.parley.simplechart.ChartPanel;
import us.bringardner.parley.simplechart.Dataset;
import us.bringardner.parley.simplechart.Series;

public class FirstChart {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Series sales = new Series("Sales");
                sales.addSample(1, 12);   // x, y
                sales.addSample(2, 18);
                sales.addSample(3, 15);

                Dataset data = new Dataset();
                data.addSeries(sales);

                ChartPanel chart = new ChartPanel();
                chart.setDataset(data);

                JFrame frame = new JFrame("Sales");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.add(chart);
                frame.setSize(800, 450);
                frame.setVisible(true);
            }
        });
    }
}
```

The other examples replace the lines in `run()` that set up the data and the chart.

## Titles

```java
chart.setTitle("Monthly sales");
chart.setXAxisTitle("Month");
chart.setYAxisTitle("Units sold");
```

Leave any of them out and it takes no room.

## Names along the bottom

Number your points 1, 2, 3 and give the names in the same order.

```java
chart.setXAxisNames("Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec");
```

## Two lines and a legend

```java
Series north = new Series("North");
Series south = new Series("South");
for (int month = 1; month <= 12; month++) {
    north.addSample(month, 100 + month * 5);
    south.addSample(month, 160 - month * 3);
}

Dataset data = new Dataset();
data.addSeries(north);
data.addSeries(south);          // each series gets its own color

ChartPanel chart = new ChartPanel();
chart.setDataset(data);
chart.setShowLegend(true);
```

To pick a color yourself, call `north.setColor(java.awt.Color.RED)`.

## Bars

```java
BarSeries volume = new BarSeries("Volume");
volume.addSample(1, 82);
volume.addSample(2, 91);
volume.addSample(3, 200);
volume.setBarWidth(20);         // in pixels

Dataset data = new Dataset();
data.addSeries(volume);

ChartPanel chart = new ChartPanel();
chart.setDataset(data);
```

## Dates, times and money

For dates along the bottom, use the time in milliseconds as x.

```java
long day = 24 * 60 * 60 * 1000L;
long start = System.currentTimeMillis() - 30 * day;

Series price = new Series("Price");
for (int i = 0; i <= 30; i++) {
    price.addSample(start + i * day, 40 + i % 7);
}

Dataset data = new Dataset();
data.addSeries(price);

ChartPanel chart = new ChartPanel();
chart.setDataset(data);
chart.setXLabelRenderer(new DateXLabelRenderer());      // TimeXLabelRenderer shows hours and minutes
chart.setYLabelRenderer(new CurrencyYLabelRenderer());  // LargeNumberYLabelRenderer shows 1K, 2.5M
```

## Live data

```java
Series load = new Series("Load");

Dataset data = new Dataset();
data.addSeries(load);
data.setMaxSampleSize(500);     // the oldest points drop off

ChartPanel chart = new ChartPanel();
chart.setDataset(data);
chart.setXLabelRenderer(new TimeXLabelRenderer());
chart.setShowSampleValue(false);   // no number beside each point

// whenever a new value arrives
load.addSample(System.currentTimeMillis(), 0.75);
chart.repaint();
```

## Zooming

1. Drag across the chart to look at one area. Click to see the whole chart again.
2. Hold Ctrl (or Command on a Mac) and scroll to zoom. Double-click to see the whole chart again.
3. Drag or scroll to move around a zoomed chart.

## Good to know

1. Adding a second point with the same x replaces the first. Call `setKeepDuplicateX(true)` on the series to keep both.
2. NaN and infinite values are refused with an `IllegalArgumentException`.
3. Right-click the chart and choose **Save as Image** to save a PNG.

## Building

Java 11 or later and Maven:

    mvn install

Then depend on it:

```xml
<dependency>
  <groupId>us.bringardner.parley</groupId>
  <artifactId>parley-simple-chart</artifactId>
  <version>2.0.1-SNAPSHOT</version>
</dependency>
```

The checks are a program: run `us.bringardner.parley.simplechart.test.ChartTests`.
