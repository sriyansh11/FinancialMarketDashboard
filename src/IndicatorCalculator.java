import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class IndicatorCalculator {

    public static String calculateMovingAverage(List<StockQuote> quotes, int windowSize) throws InterruptedException {

        if (quotes == null || quotes.isEmpty()) {
            return "No historical data available.";
        }

        Thread.sleep(3000);

        Map<String, List<Double>> pricesBySymbol = new LinkedHashMap<>();

        for (StockQuote quote : quotes) {
            pricesBySymbol.computeIfAbsent(quote.getSymbol(), key -> new ArrayList<>()).add(quote.getPrice());
        }

        StringBuilder result = new StringBuilder();
        result.append("Indicator Results\n");
        result.append("-----------------\n");

        for (Map.Entry<String, List<Double>> entry : pricesBySymbol.entrySet()) {
            List<Double> prices = entry.getValue();
            int start = Math.max(0, prices.size() - windowSize);
            double sum = 0.0;

            for (int i = start; i < prices.size(); i++) {
                sum += prices.get(i);
            }

            int count = Math.min(windowSize, prices.size());
            double average = count == 0 ? 0.0 : sum / count;

            result.append(entry.getKey())
                    .append(": ")
                    .append(String.format(Locale.US, "%.2f", average))
                    .append(" (")
                    .append(count)
                    .append(" points)\n");
        }

        return result.toString();
    }
}
