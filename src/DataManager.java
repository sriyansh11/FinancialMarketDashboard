import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class DataManager {

    private final BlockingQueue<StockQuote> quoteQueue = new ArrayBlockingQueue<>(100);
    private final List<StockQuote> historicalQuotes = Collections.synchronizedList(new ArrayList<>());

    public void enqueueQuote(StockQuote quote) throws InterruptedException {
        quoteQueue.put(quote);
    }

    public StockQuote dequeueQuote() throws InterruptedException {
        return quoteQueue.take();
    }

    public void addHistoricalQuote(StockQuote quote) {
        synchronized (historicalQuotes) {
            historicalQuotes.add(quote);
        }
    }

    public List<StockQuote> getHistoricalSnapshot() {
        synchronized (historicalQuotes) {
            return new ArrayList<>(historicalQuotes);
        }
    }

    public int getQueueSize() {
        return quoteQueue.size();
    }
}
