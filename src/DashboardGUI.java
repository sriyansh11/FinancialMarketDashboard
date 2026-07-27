import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class DashboardGUI extends JFrame {

    private final JButton startButton;
    private final JButton stopButton;
    private final JButton calculateButton;
    private final JSlider speedSlider;
    private final JProgressBar progressBar;
    private final JTable quoteTable;
    private final DefaultTableModel tableModel;
    private final JTextArea indicatorArea;
    private final JLabel statusBar;
    private final DataManager dataManager;
    private final ExecutorService indicatorExecutor;
    private final AtomicBoolean calculationInProgress;
    private StockProducer producer;
    private QuoteConsumer consumer;

    public DashboardGUI() {

        dataManager = new DataManager();
        indicatorExecutor = Executors.newSingleThreadExecutor();
        calculationInProgress = new AtomicBoolean(false);

        setTitle("Real-Time Financial Market Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        startButton = new JButton("Start Data Feed");
        stopButton = new JButton("Stop Data Feed");
        calculateButton = new JButton("Calculate Indicators");

        speedSlider = new JSlider(100, 1000, 500);
        speedSlider.setMajorTickSpacing(300);
        speedSlider.setMinorTickSpacing(100);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);

        topPanel.add(startButton);
        topPanel.add(stopButton);
        topPanel.add(calculateButton);
        topPanel.add(new JLabel("Speed"));
        topPanel.add(speedSlider);
        topPanel.add(progressBar);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Time", "Stock", "Price"};
        tableModel = new DefaultTableModel(columns, 0);
        quoteTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(quoteTable);

        indicatorArea = new JTextArea();
        indicatorArea.setEditable(false);
        JScrollPane indicatorScroll = new JScrollPane(indicatorArea);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, indicatorScroll);
        splitPane.setDividerLocation(350);
        add(splitPane, BorderLayout.CENTER);

        statusBar = new JLabel("Status : Idle");
        add(statusBar, BorderLayout.SOUTH);

        startButton.addActionListener(e -> {
            if (producer == null || !producer.isAlive()) {
                producer = new StockProducer(this, dataManager);
                consumer = new QuoteConsumer(this, dataManager);
                producer.start();
                consumer.start();
                updateStatus("Status : Data Feed Running");
            }
        });

        stopButton.addActionListener(e -> {
            if (producer != null) {
                producer.stopProducer();
            }
            if (consumer != null) {
                consumer.stopConsumer();
            }
            updateStatus("Status : Data Feed Stopped");
        });

        calculateButton.addActionListener(e -> {
            if (!calculationInProgress.compareAndSet(false, true)) {
                updateStatus("Status : Calculation in progress");
                return;
            }

            progressBar.setVisible(true);
            progressBar.setValue(0);
            updateStatus("Status : Calculating Indicators");
            indicatorArea.setText("Computing moving averages...");

            indicatorExecutor.submit(() -> {
                try {
                    List<StockQuote> snapshot = dataManager.getHistoricalSnapshot();
                    String result = IndicatorCalculator.calculateMovingAverage(snapshot, 5);

                    SwingUtilities.invokeLater(() -> {
                        indicatorArea.setText(result);
                        progressBar.setValue(100);
                        progressBar.setVisible(false);
                        updateStatus("Status : Indicators Ready");
                        calculationInProgress.set(false);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        indicatorArea.setText("Error computing indicators:\n" + ex.getMessage());
                        progressBar.setVisible(false);
                        updateStatus("Status : Error");
                        calculationInProgress.set(false);
                    });
                }
            });
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
            }
        });

        setVisible(true);
    }

    public void addQuote(StockQuote quote) {
        SwingUtilities.invokeLater(() -> {
            tableModel.addRow(new Object[]{
                    quote.getTime(),
                    quote.getSymbol(),
                    String.format("%.2f", quote.getPrice())
            });

            if (tableModel.getRowCount() > 250) {
                tableModel.removeRow(0);
            }

            int lastRow = tableModel.getRowCount() - 1;
            if (lastRow >= 0) {
                quoteTable.scrollRectToVisible(quoteTable.getCellRect(lastRow, 0, true));
            }
        });
    }

    public void addQuote(String time, String symbol, double price) {
        addQuote(new StockQuote(time, symbol, price));
    }

    public void updateStatus(String text) {
        if (SwingUtilities.isEventDispatchThread()) {
            statusBar.setText(text);
        } else {
            SwingUtilities.invokeLater(() -> statusBar.setText(text));
        }
    }

    public int getSpeed() {
        return speedSlider.getValue();
    }

    public void shutdown() {
        if (producer != null) {
            producer.stopProducer();
        }
        if (consumer != null) {
            consumer.stopConsumer();
        }
        indicatorExecutor.shutdownNow();
    }
}
