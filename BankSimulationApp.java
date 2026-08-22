
// Main Application Class - Entry point for the bank simulation program
import javax.swing.*; // Import Swing components for GUI
import javax.swing.border.*; // Import border styles for GUI components
import javax.swing.table.*; // Import table models for data display
import java.awt.*; // Import AWT for GUI layout and graphics
import java.awt.event.*; // Import event handling for user interactions
import java.time.LocalDateTime; // Import for date/time operations
import java.time.format.DateTimeFormatter; // Import for formatting dates/times
import java.util.*; // Import utility classes (List, Map, Random, etc.)
import java.util.List; // Import List interface specifically
import java.util.concurrent.Executors; // Import for creating thread pools
import java.util.concurrent.ScheduledExecutorService; // Import for scheduled task execution
import java.util.concurrent.TimeUnit; // Import for time unit conversions
import java.util.stream.Collectors; // Import for stream operations

// Main application class that contains the program entry point
public class BankSimulationApp {
    // Main method - entry point for Java application
    public static void main(String[] args) {
        // Use SwingUtilities.invokeLater to ensure GUI creation happens on Event
        // Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel for native appearance
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Print stack trace if look and feel setting fails
                e.printStackTrace();
            }
            // Create new instance of the main frame
            new BankSimulationFrame();
        });
    }
}

// Main Frame class - Extends JFrame to create the main application window
class BankSimulationFrame extends JFrame {
    // Bank instance to manage all banking operations
    private Bank bank;
    // Table to display client information
    private JTable clientTable;
    // Table to display transaction history
    private JTable transactionTable;
    // Text area for system logs
    private JTextArea logArea;
    // Table model for client table data
    private DefaultTableModel clientTableModel;
    // Table model for transaction table data
    private DefaultTableModel transactionTableModel;
    // Label to display system status
    private JLabel statusLabel;
    // Label to display ML predictions
    private JLabel predictionLabel;
    // Scheduled executor for periodic tasks
    private ScheduledExecutorService scheduler;
    // Map to store progress bars for each client
    private Map<String, JProgressBar> clientProgressBars;
    // Panel that displays client activity progress bars
    private JPanel progressPanel;

    // Constructor - Initializes the frame and all components
    public BankSimulationFrame() {
        // Set the window title
        setTitle("🏦 Intelligent Bank Simulation System v2.0");
        // Set default close operation to exit application
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (scheduler != null) {
                    scheduler.shutdownNow();
                }
            }
        });
        // Set initial window size
        setSize(1400, 800);
        // Center the window on screen
        setLocationRelativeTo(null);

        // Initialize the bank system
        bank = new Bank();
        // Initialize the progress bars map
        clientProgressBars = new HashMap<>();

        // Call method to set up the user interface
        initializeUI();
        // Call method to create initial clients
        initializeClients();
        // Call method to start the simulation
        startSimulation();
        // Show the completed frame
        setVisible(true);
    }

    // Method to initialize all UI components
    private void initializeUI() {
        // Set BorderLayout with gaps for the main frame
        setLayout(new BorderLayout(10, 10));
        // Set background color for the content pane
        getContentPane().setBackground(new Color(240, 248, 255));

        // Create header panel and add to NORTH
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Create split pane for main content (client info and transactions)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        // Set divider position
        splitPane.setDividerLocation(700);
        // Set resize weight for the split pane
        splitPane.setResizeWeight(0.6);

        // Create left panel with client information
        JPanel leftPanel = createClientPanel();
        splitPane.setLeftComponent(leftPanel);

        // Create right panel with transactions and logs
        JPanel rightPanel = createRightPanel();
        splitPane.setRightComponent(rightPanel);

        // Add split pane to center
        add(splitPane, BorderLayout.CENTER);

        // Create bottom panel with status
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Method to create the header panel
    private JPanel createHeaderPanel() {
        // Create panel with BorderLayout
        JPanel panel = new JPanel(new BorderLayout());
        // Set background color
        panel.setBackground(new Color(0, 102, 204));
        // Set padding
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Create title label
        JLabel titleLabel = new JLabel("🏦 Intelligent Bank Simulation - Machine Learning Integration");
        // Set font for title
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        // Set text color
        titleLabel.setForeground(Color.WHITE);
        // Add title to west
        panel.add(titleLabel, BorderLayout.WEST);

        // Create control panel for buttons
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        // Make panel transparent
        controlPanel.setOpaque(false);

        // Create Add Client button
        JButton addClientBtn = new JButton("➕ Add Client");
        // Set font for button
        addClientBtn.setFont(new Font("Arial", Font.BOLD, 12));
        // Set background color
        addClientBtn.setBackground(new Color(255, 215, 0));
        // Add action listener to show dialog
        addClientBtn.addActionListener(e -> showAddClientDialog());
        // Add button to control panel
        controlPanel.add(addClientBtn);

        // Create Predict Trends button
        JButton predictBtn = new JButton("🔮 Predict Trends");
        // Set font for button
        predictBtn.setFont(new Font("Arial", Font.BOLD, 12));
        // Set background color
        predictBtn.setBackground(new Color(255, 215, 0));
        // Add action listener to perform prediction
        predictBtn.addActionListener(e -> performPrediction());
        // Add button to control panel
        controlPanel.add(predictBtn);

        // Create Reset button
        JButton resetBtn = new JButton("🔄 Reset");
        // Set font for button
        resetBtn.setFont(new Font("Arial", Font.BOLD, 12));
        // Set background color
        resetBtn.setBackground(Color.LIGHT_GRAY);
        // Add action listener to reset simulation
        resetBtn.addActionListener(e -> resetSimulation());
        // Add button to control panel
        controlPanel.add(resetBtn);

        // Add control panel to east
        panel.add(controlPanel, BorderLayout.EAST);
        // Return the created panel
        return panel;
    }

    // Method to create the client information panel
    private JPanel createClientPanel() {
        // Create panel with BorderLayout and gaps
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        // Set compound border with title
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0, 102, 204), 2),
                        "👥 Clients & Portfolio",
                        TitledBorder.CENTER,
                        TitledBorder.TOP,
                        new Font("Arial", Font.BOLD, 14)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        // Set background color
        panel.setBackground(Color.WHITE);

        // Define column headers for client table
        String[] columns = { "ID", "Name", "Type", "Balance", "Stocks", "Invested", "Status" };
        // Create table model with columns and override cell editability
        clientTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make cells non-editable
            }
        };
        // Create table with the model
        clientTable = new JTable(clientTableModel);
        // Set row height
        clientTable.setRowHeight(30);
        // Set font for table
        clientTable.setFont(new Font("Arial", Font.PLAIN, 12));
        // Set font for header
        clientTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        // Set header background color
        clientTable.getTableHeader().setBackground(new Color(0, 102, 204));
        // Set header text color
        clientTable.getTableHeader().setForeground(Color.WHITE);

        // Create scroll pane for table
        JScrollPane scrollPane = new JScrollPane(clientTable);
        // Set preferred size
        scrollPane.setPreferredSize(new Dimension(650, 350));
        // Add scroll pane to center
        panel.add(scrollPane, BorderLayout.CENTER);

        // Create progress panel for client activity status
        progressPanel = new JPanel(new GridLayout(2, 3, 10, 5));
        // Set border for progress panel
        progressPanel.setBorder(BorderFactory.createTitledBorder("📊 Activity Status"));
        // Set background color
        progressPanel.setBackground(Color.WHITE);
        // Set preferred size
        progressPanel.setPreferredSize(new Dimension(650, 80));
        // Add progress panel to south
        panel.add(progressPanel, BorderLayout.SOUTH);

        // Return the created panel
        return panel;
    }

    // Method to create the right panel (transactions and logs)
    private JPanel createRightPanel() {
        // Create panel with BorderLayout and gaps
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        // Set padding
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        // Set background color
        panel.setBackground(Color.WHITE);

        // Create transaction panel
        JPanel transactionPanel = new JPanel(new BorderLayout());
        // Set border with title
        transactionPanel.setBorder(BorderFactory.createTitledBorder(
                "📈 Transaction History"));
        // Define column headers for transaction table
        String[] transColumns = { "Time", "Client", "Type", "Amount", "Stock", "Status" };
        // Create table model
        transactionTableModel = new DefaultTableModel(transColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make cells non-editable
            }
        };
        // Create transaction table
        transactionTable = new JTable(transactionTableModel);
        // Set row height
        transactionTable.setRowHeight(25);
        // Set font
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 11));
        // Set header font
        transactionTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));

        // Create scroll pane for transaction table
        JScrollPane transScroll = new JScrollPane(transactionTable);
        // Set preferred size
        transScroll.setPreferredSize(new Dimension(600, 200));
        // Add scroll pane to center
        transactionPanel.add(transScroll, BorderLayout.CENTER);
        // Add transaction panel to center
        panel.add(transactionPanel, BorderLayout.CENTER);

        // Create log panel
        JPanel logPanel = new JPanel(new BorderLayout());
        // Set border with title
        logPanel.setBorder(BorderFactory.createTitledBorder(
                "📝 System Log"));
        // Create text area for logs
        logArea = new JTextArea(8, 40);
        // Make it non-editable
        logArea.setEditable(false);
        // Set font
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        // Set background color
        logArea.setBackground(new Color(245, 245, 245));
        // Create scroll pane for log area
        JScrollPane logScroll = new JScrollPane(logArea);
        // Add scroll pane to center
        logPanel.add(logScroll, BorderLayout.CENTER);
        // Add log panel to south
        panel.add(logPanel, BorderLayout.SOUTH);

        // Return the created panel
        return panel;
    }

    // Method to create the bottom status panel
    private JPanel createBottomPanel() {
        // Create panel with BorderLayout
        JPanel panel = new JPanel(new BorderLayout());
        // Set background color
        panel.setBackground(new Color(0, 102, 204));
        // Set padding
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Create status label
        statusLabel = new JLabel("✅ System Ready");
        // Set font
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        // Set text color
        statusLabel.setForeground(Color.WHITE);
        // Add status label to west
        panel.add(statusLabel, BorderLayout.WEST);

        // Create prediction label
        predictionLabel = new JLabel("📊 ML Predictions: Initializing...");
        // Set font
        predictionLabel.setFont(new Font("Arial", Font.BOLD, 12));
        // Set text color
        predictionLabel.setForeground(Color.WHITE);
        // Add prediction label to east
        panel.add(predictionLabel, BorderLayout.EAST);

        // Return the created panel
        return panel;
    }

    // Method to initialize clients and stocks
    private void initializeClients() {
        // Create list of 5 clients with different types and behaviors
        List<Client> clients = Arrays.asList(
                new InvestorClient("Alice", "Premium", 50000.0), // Investor client
                new InvestorClient("Bob", "Standard", 35000.0), // Another investor
                new SaverClient("Carol", "Premium", 25000.0), // Saver client
                new TraderClient("Dave", "Standard", 45000.0), // Trader client
                new InvestorClient("Eve", "Premium", 60000.0) // Third investor
        );

        // Iterate through each client
        for (Client client : clients) {
            // Add client to bank
            bank.addClient(client);
            // Add client to table
            addClientToTable(client);
            // Add progress bar for client
            addProgressBar(client.getId(), client.getName());
            // Log the client joining
            logMessage("Client " + client.getName() + " joined the bank");
        }

        // Add initial stocks to the market
        bank.addStock(new Stock("AAPL", 175.50, 1000)); // Apple stock
        bank.addStock(new Stock("GOOGL", 140.25, 800)); // Google stock
        bank.addStock(new Stock("MSFT", 380.00, 1200)); // Microsoft stock
        bank.addStock(new Stock("TSLA", 245.30, 500)); // Tesla stock
        bank.addStock(new Stock("AMZN", 185.75, 600)); // Amazon stock

        // Make initial investments for investor clients
        for (Client client : clients) {
            // Check if client is an investor
            if (client instanceof InvestorClient) {
                // Cast to InvestorClient
                InvestorClient investor = (InvestorClient) client;
                // Get available stocks
                List<Stock> stocks = bank.getAvailableStocks();
                // Loop twice to make two investments
                for (int i = 0; i < 2; i++) {
                    // Pick random stock
                    Stock stock = stocks.get(new Random().nextInt(stocks.size()));
                    // Generate random investment amount between 1000 and 5000
                    double amount = 1000 + new Random().nextDouble() * 4000;
                    // Make the investment
                    investor.invest(stock, amount);
                    // Log the investment
                    logMessage(investor.getName() + " invested $" + String.format("%.2f", amount) + " in "
                            + stock.getSymbol());
                }
                // Update the table with investor data
                updateClientTable(investor);
            }
        }

        // Update all tables with current data
        updateAllTables();
    }

    // Method to add a client to the table
    private void addClientToTable(Client client) {
        // Create row data array
        Object[] row = {
                client.getId(), // Client ID
                client.getName(), // Client name
                client.getType(), // Client type
                String.format("$%.2f", client.getBalance()), // Formatted balance
                client.getStockCount(), // Number of stocks held
                String.format("$%.2f", client.getTotalInvested()), // Total invested
                "🟢 Active" // Status indicator
        };
        // Add row to table model
        clientTableModel.addRow(row);
    }

    // Method to add a progress bar for a client
    private void addProgressBar(String clientId, String name) {
        // Create new progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        // Show progress text
        progressBar.setStringPainted(true);
        // Set client name as text
        progressBar.setString(name);
        // Set default color
        progressBar.setForeground(new Color(0, 150, 0));
        // Store in map with client ID
        clientProgressBars.put(clientId, progressBar);

        // Add progress bar to panel
        progressPanel.add(progressBar);
        // Revalidate the panel
        progressPanel.revalidate();
        // Repaint the panel
        progressPanel.repaint();
    }

    // Method to update client data in the table
    private void updateClientTable(Client client) {
        // Iterate through all rows
        for (int i = 0; i < clientTableModel.getRowCount(); i++) {
            // Check if row matches client ID
            if (clientTableModel.getValueAt(i, 0).equals(client.getId())) {
                // Update each column with current data
                clientTableModel.setValueAt(client.getName(), i, 1);
                clientTableModel.setValueAt(client.getType(), i, 2);
                clientTableModel.setValueAt(String.format("$%.2f", client.getBalance()), i, 3);
                clientTableModel.setValueAt(client.getStockCount(), i, 4);
                clientTableModel.setValueAt(String.format("$%.2f", client.getTotalInvested()), i, 5);
                clientTableModel.setValueAt("🟢 Active", i, 6);
                break; // Exit loop after finding and updating
            }
        }
        // Update progress bar
        updateProgressBar(client);
    }

    // Method to update client's progress bar
    private void updateProgressBar(Client client) {
        // Get progress bar for client
        JProgressBar bar = clientProgressBars.get(client.getId());
        // Check if progress bar exists
        if (bar != null) {
            // Calculate activity percentage against total available funds
            double totalFunds = client.getBalance() + client.getTotalInvested();
            double activity = totalFunds > 0 ? (client.getTotalInvested() / totalFunds) * 100 : 0;
            // Set progress bar value
            bar.setValue((int) Math.min(activity, 100));
            // Change color based on activity level
            if (activity > 70) {
                bar.setForeground(new Color(0, 150, 0)); // Green for high activity
            } else if (activity > 30) {
                bar.setForeground(new Color(255, 200, 0)); // Yellow for medium activity
            } else {
                bar.setForeground(Color.RED); // Red for low activity
            }
        }
    }

    // Method to update all tables
    private void updateAllTables() {
        // Iterate through all clients
        for (Client client : bank.getClients()) {
            // Update each client in table
            updateClientTable(client);
        }
    }

    // Method to add a transaction to the transaction table
    private void addTransaction(String clientName, String type, double amount, String stock, String status) {
        // Get current timestamp formatted as HH:mm:ss
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        // Create row data
        Object[] row = { timestamp, clientName, type, String.format("$%.2f", amount), stock, status };
        // Insert row at the top
        transactionTableModel.insertRow(0, row);

        // Keep only last 100 transactions to prevent memory issues
        while (transactionTableModel.getRowCount() > 100) {
            // Remove the last row
            transactionTableModel.removeRow(transactionTableModel.getRowCount() - 1);
        }
    }

    // Method to add a message to the log
    private void logMessage(String message) {
        // Get current timestamp formatted as HH:mm:ss
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        // Append timestamp and message to log area
        logArea.append("[" + timestamp + "] " + message + "\n");
        // Auto-scroll to bottom
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // Method to start the simulation with scheduled tasks
    private void startSimulation() {
        // Create scheduled executor with single thread
        scheduler = Executors.newScheduledThreadPool(1);

        // Schedule client activities every 5 seconds
        scheduler.scheduleAtFixedRate(() -> {
            // Ensure UI updates happen on Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                // Simulate client activities
                simulateClientActivities();
                // Update all tables
                updateAllTables();
                // Update market prices
                performMarketUpdate();
                // Update status label with current time
                statusLabel.setText("🔄 Simulation Running - " +
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            });
        }, 2, 5, TimeUnit.SECONDS); // Initial delay 2s, period 5s

        // Schedule prediction updates every 10 seconds
        scheduler.scheduleAtFixedRate(() -> {
            // Ensure UI updates happen on Event Dispatch Thread
            SwingUtilities.invokeLater(this::performPrediction);
        }, 5, 10, TimeUnit.SECONDS); // Initial delay 5s, period 10s
    }

    // Method to simulate client activities
    private void simulateClientActivities() {
        // Create random number generator
        Random rand = new Random();
        // Get list of all clients
        List<Client> clients = bank.getClients();

        // Iterate through each client
        for (Client client : clients) {
            // Check if client is an InvestorClient
            if (client instanceof InvestorClient) {
                // Cast to InvestorClient
                InvestorClient investor = (InvestorClient) client;

                // 60% chance of performing an activity
                if (rand.nextDouble() < 0.6) {
                    // Get available stocks
                    List<Stock> stocks = bank.getAvailableStocks();
                    // Check if stocks are available
                    if (!stocks.isEmpty()) {
                        // Pick random stock
                        Stock stock = stocks.get(rand.nextInt(stocks.size()));
                        // Generate random action
                        double action = rand.nextDouble();

                        if (action < 0.4) { // 40% chance to buy
                            // Generate random amount between 500 and 2500
                            double amount = 500 + rand.nextDouble() * 2000;
                            // Check if client has sufficient balance
                            if (investor.getBalance() >= amount) {
                                // Make investment
                                if (investor.invest(stock, amount)) {
                                // Add transaction record
                                addTransaction(investor.getName(), "BUY", amount, stock.getSymbol(), "✅ Success");
                                // Log the action
                                logMessage(investor.getName() + " bought $" + String.format("%.2f", amount) +
                                        " of " + stock.getSymbol());
                                }
                            }
                        } else if (action < 0.7) { // 30% chance to sell
                            // Check if client has stocks
                            if (investor.getStockCount() > 0) {
                                // Generate random amount between 500 and 2000
                                double amount = 500 + rand.nextDouble() * 1500;
                                // Sell stocks
                                if (investor.sell(stock, amount)) {
                                // Add transaction record
                                addTransaction(investor.getName(), "SELL", amount, stock.getSymbol(), "✅ Success");
                                // Log the action
                                logMessage(investor.getName() + " sold $" + String.format("%.2f", amount) +
                                        " of " + stock.getSymbol());
                                }
                            }
                        }
                        // Update the table with investor data
                        updateClientTable(investor);
                    }
                }
            } else if (client instanceof SaverClient) {
                // Handle SaverClient
                SaverClient saver = (SaverClient) client;
                // 30% chance to deposit
                if (rand.nextDouble() < 0.3) {
                    // Generate random deposit amount between 100 and 400
                    double deposit = 100 + rand.nextDouble() * 300;
                    // Make deposit
                    if (saver.deposit(deposit)) {
                    // Add transaction record
                    addTransaction(saver.getName(), "DEPOSIT", deposit, "N/A", "✅ Success");
                    // Log the action
                    logMessage(saver.getName() + " deposited $" + String.format("%.2f", deposit));
                    }
                    // Update table
                    updateClientTable(saver);
                }
            } else if (client instanceof TraderClient) {
                // Handle TraderClient
                TraderClient trader = (TraderClient) client;
                // 70% chance to trade
                if (rand.nextDouble() < 0.7) {
                    // Get available stocks
                    List<Stock> stocks = bank.getAvailableStocks();
                    // Check if stocks are available
                    if (!stocks.isEmpty()) {
                        // Pick random stock
                        Stock stock = stocks.get(rand.nextInt(stocks.size()));
                        // Generate random amount between 200 and 1200
                        double amount = 200 + rand.nextDouble() * 1000;
                        // 50% chance to buy or sell
                        if (rand.nextDouble() < 0.5) {
                            // Buy trade
                            if (trader.trade(stock, amount, "BUY")) {
                            // Add transaction record
                            addTransaction(trader.getName(), "TRADE-BUY", amount, stock.getSymbol(), "✅ Success");
                            }
                        } else {
                            // Sell trade
                            if (trader.trade(stock, amount, "SELL")) {
                            // Add transaction record
                            addTransaction(trader.getName(), "TRADE-SELL", amount, stock.getSymbol(), "✅ Success");
                            }
                        }
                        // Update table
                        updateClientTable(trader);
                    }
                }
            }
        }
    }

    // Method to simulate market price fluctuations
    private void performMarketUpdate() {
        // Create random number generator
        Random rand = new Random();
        // Iterate through all available stocks
        for (Stock stock : bank.getAvailableStocks()) {
            // Generate random price change between -5 and +5
            double change = (rand.nextDouble() - 0.5) * 10;
            // Update stock price (minimum price 20)
            stock.setPrice(Math.max(20, stock.getPrice() + change));
        }
    }

    // Method to perform ML-based prediction
    private void performPrediction() {
        // Calculate average balance using stream operations
        double avgBalance = bank.getClients().stream()
                .mapToDouble(Client::getBalance) // Map to balance values
                .average() // Calculate average
                .orElse(0); // Default to 0 if no clients

        // Calculate average investment
        double avgInvestment = bank.getClients().stream()
                .mapToDouble(Client::getTotalInvested) // Map to invested values
                .average() // Calculate average
                .orElse(0); // Default to 0 if no clients

        // Calculate investment ratio
        double investmentRatio = avgBalance > 0 ? avgInvestment / avgBalance : 0;

        // Generate prediction based on investment ratio
        String prediction;
        if (investmentRatio > 0.6) {
            // Bullish market prediction
            prediction = "📈 BULLISH - High investment activity detected. Market confidence strong.";
        } else if (investmentRatio > 0.3) {
            // Neutral market prediction
            prediction = "📊 NEUTRAL - Moderate investment activity. Market in consolidation.";
        } else {
            // Bearish market prediction
            prediction = "📉 BEARISH - Low investment activity. Consider defensive positions.";
        }

        // Add ML confidence score (60-90%)
        double confidence = 0.6 + (Math.random() * 0.3);
        // Append confidence percentage to prediction
        prediction += String.format(" (Confidence: %.1f%%)", confidence * 100);

        // Find best performing stock
        Optional<Stock> bestStock = bank.getAvailableStocks().stream()
                .max(Comparator.comparing(Stock::getPrice)); // Compare by price

        // If best stock exists, add to prediction
        if (bestStock.isPresent()) {
            // Append top performer information
            prediction += " | Top performer: " + bestStock.get().getSymbol() +
                    " ($" + String.format("%.2f", bestStock.get().getPrice()) + ")";
        }

        // Update prediction label
        predictionLabel.setText(prediction);
    }

    // Method to show dialog for adding new client
    private void showAddClientDialog() {
        // Create modal dialog
        JDialog dialog = new JDialog(this, "Add New Client", true);
        // Use GridBagLayout for flexible positioning
        dialog.setLayout(new GridBagLayout());
        // Set dialog size
        dialog.setSize(400, 300);
        // Center dialog relative to parent
        dialog.setLocationRelativeTo(this);

        // Create GridBagConstraints for layout
        GridBagConstraints gbc = new GridBagConstraints();
        // Set padding
        gbc.insets = new Insets(10, 10, 10, 10);
        // Set fill behavior
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name field - row 0
        gbc.gridx = 0; // Column 0
        gbc.gridy = 0; // Row 0
        dialog.add(new JLabel("Name:"), gbc); // Add label
        JTextField nameField = new JTextField(15); // Create text field
        gbc.gridx = 1; // Column 1
        dialog.add(nameField, gbc); // Add text field

        // Type dropdown - row 1
        gbc.gridx = 0; // Column 0
        gbc.gridy = 1; // Row 1
        dialog.add(new JLabel("Client Type:"), gbc); // Add label
        // Create array of client types
        String[] types = { "Investor", "Saver", "Trader" };
        // Create combo box
        JComboBox<String> typeCombo = new JComboBox<>(types);
        gbc.gridx = 1; // Column 1
        dialog.add(typeCombo, gbc); // Add combo box

        // Balance field - row 2
        gbc.gridx = 0; // Column 0
        gbc.gridy = 2; // Row 2
        dialog.add(new JLabel("Initial Balance:"), gbc); // Add label
        JTextField balanceField = new JTextField("10000", 15); // Create text field with default
        gbc.gridx = 1; // Column 1
        dialog.add(balanceField, gbc); // Add text field

        // Button panel - row 3
        JPanel buttonPanel = new JPanel(new FlowLayout()); // Create button panel
        // Create Add button
        JButton addBtn = new JButton("Add Client");
        // Set button color
        addBtn.setBackground(new Color(0, 150, 0));
        // Set button text color
        addBtn.setForeground(Color.WHITE);
        // Add action listener
        addBtn.addActionListener(e -> {
            try {
                // Get name and trim whitespace
                String name = nameField.getText().trim();
                // Validate name is not empty
                if (name.isEmpty()) {
                    // Show error message
                    JOptionPane.showMessageDialog(dialog, "Please enter a name");
                    return; // Exit listener
                }

                // Get selected type
                String type = (String) typeCombo.getSelectedItem();
                // Parse balance
                double balance = Double.parseDouble(balanceField.getText().trim());
                if (balance < 0) {
                    JOptionPane.showMessageDialog(dialog, "Balance cannot be negative");
                    return;
                }

                // Create appropriate client based on type
                Client client;
                switch (type) {
                    case "Investor":
                        client = new InvestorClient(name, "Premium", balance);
                        break;
                    case "Saver":
                        client = new SaverClient(name, "Standard", balance);
                        break;
                    case "Trader":
                        client = new TraderClient(name, "Premium", balance);
                        break;
                    default:
                        client = new InvestorClient(name, "Standard", balance);
                }

                // Add client to bank
                bank.addClient(client);
                // Add client to table
                addClientToTable(client);
                // Add progress bar
                addProgressBar(client.getId(), client.getName());
                // Log the addition
                logMessage("New client added: " + client.getName() + " (" + type + ")");
                // Close dialog
                dialog.dispose();

            } catch (NumberFormatException ex) {
                // Show error for invalid number
                JOptionPane.showMessageDialog(dialog, "Please enter a valid number for balance");
            }
        });
        // Add Add button to panel
        buttonPanel.add(addBtn);

        // Create Cancel button
        JButton cancelBtn = new JButton("Cancel");
        // Add action listener to close dialog
        cancelBtn.addActionListener(e -> dialog.dispose());
        // Add Cancel button to panel
        buttonPanel.add(cancelBtn);

        // Add button panel to dialog
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2; // Span 2 columns
        dialog.add(buttonPanel, gbc);

        // Make dialog visible (blocking)
        dialog.setVisible(true);
    }

    // Method to reset the simulation
    private void resetSimulation() {
        // Show confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(this,
                "Reset all simulation data?", "Confirm Reset",
                JOptionPane.YES_NO_OPTION);

        // Check if user confirmed
        if (confirm == JOptionPane.YES_OPTION) {
            // Clear all bank data
            bank.clearAll();
            // Clear client table
            clientTableModel.setRowCount(0);
            // Clear transaction table
            transactionTableModel.setRowCount(0);
            // Clear progress bars
            clientProgressBars.clear();
            progressPanel.removeAll();
            progressPanel.revalidate();
            progressPanel.repaint();
            // Clear log area
            logArea.setText("");
            // Reset prediction label
            predictionLabel.setText("📊 ML Predictions: Reset");
            // Update status
            statusLabel.setText("🔄 Simulation Reset");

            // Reinitialize clients
            initializeClients();
            // Log reset completion
            logMessage("🔄 Simulation reset completed");
        }
    }
}

// Bank Class - Core Banking System
class Bank {
    // List to store all clients
    private List<Client> clients;
    // List to store all available stocks
    private List<Stock> stocks;
    // Map to store market indices
    private Map<String, Double> marketIndices;

    // Constructor - Initializes bank with empty collections
    public Bank() {
        // Initialize clients list
        clients = new ArrayList<>();
        // Initialize stocks list
        stocks = new ArrayList<>();
        // Initialize market indices map
        marketIndices = new HashMap<>();
        // Initialize market indices with default values
        initializeMarketIndices();
    }

    // Method to initialize market indices
    private void initializeMarketIndices() {
        // Add S&P 500 index
        marketIndices.put("S&P500", 4500.0);
        // Add NASDAQ index
        marketIndices.put("NASDAQ", 16000.0);
        // Add DOW index
        marketIndices.put("DOW", 38000.0);
    }

    // Method to add a client
    public void addClient(Client client) {
        clients.add(client);
    }

    // Method to add a stock
    public void addStock(Stock stock) {
        stocks.add(stock);
    }

    // Method to get all clients
    public List<Client> getClients() {
        return new ArrayList<>(clients);
    }

    // Method to get all available stocks
    public List<Stock> getAvailableStocks() {
        return new ArrayList<>(stocks);
    }

    // Method to clear all data
    public void clearAll() {
        clients.clear();
        stocks.clear();
    }

    // Method to update market index
    public void updateMarketIndex(String index, double value) {
        marketIndices.put(index, value);
    }
}

// Abstract Client Base Class
abstract class Client {
    // Client unique identifier
    private String id;
    // Client name
    private String name;
    // Client type (Premium, Standard)
    private String type;
    // Client account balance
    protected double balance;
    // Portfolio map: stock symbol -> amount invested
    protected Map<String, Double> portfolio;
    // List of transactions
    protected List<Transaction> transactions;

    // Constructor
    public Client(String name, String type, double initialBalance) {
        // Generate unique ID (first 8 characters of UUID)
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.name = name;
        this.type = type;
        this.balance = initialBalance;
        this.portfolio = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    // Getter methods
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public double getBalance() {
        return balance;
    }

    public int getStockCount() {
        return portfolio.size();
    }

    public double getTotalInvested() {
        return portfolio.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    // Method to invest in a stock
    public boolean invest(Stock stock, double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            portfolio.merge(stock.getSymbol(), amount, Double::sum);
            transactions.add(new Transaction(stock.getSymbol(), amount, "BUY"));
            return true;
        }
        return false;
    }

    // Method to sell stocks
    public boolean sell(Stock stock, double amount) {
        String symbol = stock.getSymbol();
        if (amount > 0 && portfolio.containsKey(symbol) && portfolio.get(symbol) >= amount) {
            double remaining = portfolio.get(symbol) - amount;
            if (remaining <= 0) {
                portfolio.remove(symbol);
            } else {
                portfolio.put(symbol, remaining);
            }
            balance += amount;
            transactions.add(new Transaction(symbol, amount, "SELL"));
            return true;
        }
        return false;
    }

    // Abstract method for client-specific activities
    public abstract void performActivity(List<Stock> stocks);
}

// Investor Client - Focuses on long-term investments
class InvestorClient extends Client {
    // Risk tolerance level (0.5 to 0.9)
    private double riskTolerance;
    // Random number generator
    private Random rand;

    // Constructor
    public InvestorClient(String name, String type, double initialBalance) {
        super(name, type, initialBalance);
        this.riskTolerance = 0.5 + Math.random() * 0.4;
        this.rand = new Random();
    }

    // Implementation of activity for investor
    @Override
    public void performActivity(List<Stock> stocks) {
        if (stocks.isEmpty() || rand.nextDouble() > 0.4)
            return;

        Stock stock = stocks.get(rand.nextInt(stocks.size()));
        double amount = 100 + rand.nextDouble() * 1000;

        if (rand.nextDouble() < 0.6 && balance >= amount) {
            invest(stock, amount);
        } else if (getStockCount() > 0) {
            String symbol = stock.getSymbol();
            if (portfolio.containsKey(symbol)) {
                double sellAmount = Math.min(portfolio.get(symbol), amount);
                sell(stock, sellAmount);
            }
        }
    }
}

// Saver Client - Focuses on saving and deposits
class SaverClient extends Client {
    // Savings rate (0.05 to 0.15)
    private double savingsRate;

    // Constructor
    public SaverClient(String name, String type, double initialBalance) {
        super(name, type, initialBalance);
        this.savingsRate = 0.05 + Math.random() * 0.1;
    }

    // Method to deposit money
    public boolean deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            transactions.add(new Transaction("SAVINGS", amount, "DEPOSIT"));
            return true;
        }
        return false;
    }

    // Implementation of activity for saver
    @Override
    public void performActivity(List<Stock> stocks) {
        // Savers rarely invest (10% chance)
        if (Math.random() < 0.1 && !stocks.isEmpty()) {
            Stock stock = stocks.get(new Random().nextInt(stocks.size()));
            double amount = 100 + Math.random() * 300;
            if (balance >= amount) {
                invest(stock, amount);
            }
        }
    }
}

// Trader Client - Focuses on active trading
class TraderClient extends Client {
    // Number of trades made
    private int tradeCount;
    // Random number generator
    private Random rand;

    // Constructor
    public TraderClient(String name, String type, double initialBalance) {
        super(name, type, initialBalance);
        this.tradeCount = 0;
        this.rand = new Random();
    }

    // Method to execute a trade
    public boolean trade(Stock stock, double amount, String action) {
        if (action.equals("BUY") && balance >= amount) {
            if (invest(stock, amount)) {
                tradeCount++;
                return true;
            }
        } else if (action.equals("SELL") && portfolio.containsKey(stock.getSymbol())) {
            if (sell(stock, Math.min(amount, portfolio.get(stock.getSymbol())))) {
                tradeCount++;
                return true;
            }
        }
        return false;
    }

    // Implementation of activity for trader
    @Override
    public void performActivity(List<Stock> stocks) {
        if (stocks.isEmpty())
            return;

        Stock stock = stocks.get(rand.nextInt(stocks.size()));
        double amount = 200 + rand.nextDouble() * 800;

        if (rand.nextDouble() < 0.5) {
            trade(stock, amount, "BUY");
        } else if (getStockCount() > 0) {
            trade(stock, amount, "SELL");
        }
    }
}

// Stock Class - Represents a stock in the market
class Stock {
    // Stock symbol (e.g., AAPL)
    private String symbol;
    // Current price
    private double price;
    // Trading volume
    private int volume;
    // Percentage change
    private double changePercent;

    // Constructor
    public Stock(String symbol, double price, int volume) {
        this.symbol = symbol;
        this.price = price;
        this.volume = volume;
        this.changePercent = 0;
    }

    // Getter methods
    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    public int getVolume() {
        return volume;
    }

    // Method to update price and calculate change percentage
    public void setPrice(double price) {
        this.changePercent = ((price - this.price) / this.price) * 100;
        this.price = price;
    }

    // Get change percentage
    public double getChangePercent() {
        return changePercent;
    }
}

// Transaction Class - Represents a financial transaction
class Transaction {
    // Stock symbol involved
    private String stockSymbol;
    // Transaction amount
    private double amount;
    // Transaction type (BUY, SELL, DEPOSIT)
    private String type;
    // Timestamp of transaction
    private LocalDateTime timestamp;

    // Constructor
    public Transaction(String stockSymbol, double amount, String type) {
        this.stockSymbol = stockSymbol;
        this.amount = amount;
        this.type = type;
        this.timestamp = LocalDateTime.now();
    }
}
