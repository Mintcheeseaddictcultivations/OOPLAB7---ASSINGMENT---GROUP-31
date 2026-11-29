import java.io.File;
import java.util.List;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.chart.Chart;
import javafx.scene.image.WritableImage;
import javax.imageio.ImageIO;

/**
 * Small helper shared by all chart methods. It starts JavaFX, saves a chart
 * as a PNG picture in data/figure, and has two tiny list helpers.
 */
public class ChartHelper {
    private static boolean started = false;
    private static boolean finished = false;
    private static final Object LOCK = new Object();

    private ChartHelper() {
    }

    /** Starts the JavaFX system once (needed before any chart is created). */
    public static void start() {
        if (started) {
            return;
        }
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException e) {
            // JavaFX was already running, nothing to do.
        }
        Platform.setImplicitExit(false);
        started = true;
    }

    /** Stops JavaFX so the program can finish. */
    public static void shutdown() {
        if (started) {
            Platform.exit();
        }
    }

    /**
     * Saves a chart as a PNG file inside data/figure.
     * @param chart the chart to save
     * @param fileName the file name, e.g. "category_figure.png"
     */
    public static void saveChart(Chart chart, String fileName) {
        start();
        new File(DataHelper.FIGURE_FOLDER).mkdirs();
        synchronized (LOCK) {
            finished = false;
        }
        Platform.runLater(() -> {
            try {
                chart.setAnimated(false);
                Scene scene = new Scene(chart, 900, 550);
                chart.applyCss();
                chart.layout();
                WritableImage image = scene.snapshot(null);
                File out = new File(DataHelper.FIGURE_FOLDER, fileName);
                ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", out);
            } catch (Exception e) {
                // Ignore save errors so the program does not crash.
            } finally {
                synchronized (LOCK) {
                    finished = true;
                    LOCK.notifyAll();
                }
            }
        });
        synchronized (LOCK) {
            while (!finished) {
                try {
                    LOCK.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    /**
     * Adds an amount to the total of a name (adds the name if it is new).
     * @param names list of names
     * @param values list of totals, same order as names
     * @param key the name to add to
     * @param amount the amount to add
     */
    public static void addToTotal(List<String> names, List<Double> values,
                                  String key, double amount) {
        int index = names.indexOf(key);
        if (index < 0) {
            names.add(key);
            values.add(amount);
        } else {
            values.set(index, values.get(index) + amount);
        }
    }

    /**
     * Sorts two lists together by the values (simple bubble sort).
     * @param names list of names
     * @param values list of values, same order as names
     * @param descending true for biggest first, false for smallest first
     */
    public static void sortByValue(List<String> names, List<Double> values,
                                   boolean descending) {
        for (int i = 0; i < values.size() - 1; i++) {
            for (int j = 0; j < values.size() - 1 - i; j++) {
                double a = values.get(j);
                double b = values.get(j + 1);
                boolean swap = descending ? a < b : a > b;
                if (swap) {
                    values.set(j, b);
                    values.set(j + 1, a);
                    String tempName = names.get(j);
                    names.set(j, names.get(j + 1));
                    names.set(j + 1, tempName);
                }
            }
        }
    }
}
