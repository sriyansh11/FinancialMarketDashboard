public class QuoteConsumer extends Thread {

    private final DashboardGUI gui;
    private final DataManager dataManager;
    private volatile boolean running = true;

    public QuoteConsumer(DashboardGUI gui, DataManager dataManager) {
        this.gui = gui;
        this.dataManager = dataManager;
    }

    @Override
    public void run() {
        while (running && !isInterrupted()) {
            try {
                StockQuote quote = dataManager.dequeueQuote();
                dataManager.addHistoricalQuote(quote);
                gui.addQuote(quote);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    public void stopConsumer() {
        running = false;
        interrupt();
    }
}
