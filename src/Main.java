public class StockQuote {

    private String time;
    private String symbol;
    private double price;

    public StockQuote(String time, String symbol, double price) {
        this.time = time;
        this.symbol = symbol;
        this.price = price;
    }

    public String getTime() {
        return time;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return time + " | " + symbol + " | " + price;
    }
}