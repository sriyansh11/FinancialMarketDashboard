import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class StockProducer extends Thread {

    private final DashboardGUI gui;
    private final DataManager dataManager;
    private volatile boolean running = true;
    private final Random random = new Random();
    private final String[] symbols = {"AAPL", "GOOG", "MSFT", "AMZN", "TSLA"};

    public StockProducer(DashboardGUI gui, DataManager dataManager) {
        this.gui = gui;
        this.dataManager = dataManager;
    }

    @Override
    public void run() {
        while (running && !isInterrupted()) {
            String symbol = symbols[random.nextInt(symbols.length)];
            double price = 100 + random.nextDouble() * 900;
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            StockQuote quote = new StockQuote(time, symbol, price);

            try {
                dataManager.enqueueQuote(quote);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }

            try {
                Thread.sleep(Math.max(100, gui.getSpeed()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    public void stopProducer() {
        running = false;
        interrupt();
    }
}
