package stock_portfolio;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class StockPortfolioGUI extends JFrame {
	
	private static final long serialVersionUID = 1L;

    private JTabbedPane tabbedPane;
    private InsertionPanel insertionPanel;
    private ModificationPanel modificationPanel;
    private QueryPanel queryPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                StockPortfolioGUI frame = new StockPortfolioGUI();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public StockPortfolioGUI() {
        setTitle("Stock Portfolio Management System  –  CS420");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setBounds(120, 80, 1100, 760);
        setMinimumSize(new Dimension(900, 620));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        StockPortfolioGUI.this,
                        "Exit the application?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    DatabaseConnection.closeConnection();
                    dispose();
                    System.exit(0);
                }
            }
        });

        JLabel statusBar = new JLabel("  Ready");
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
        statusBar.setPreferredSize(new Dimension(getWidth(), 22));
        getContentPane().add(statusBar, BorderLayout.SOUTH);

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        headerPanel.setBackground(new Color(45, 45, 60));
        JLabel headerLabel = new JLabel("Stock Portfolio Management");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerPanel.add(headerLabel);
        getContentPane().add(headerPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 13));
        getContentPane().add(tabbedPane, BorderLayout.CENTER);

        insertionPanel = new InsertionPanel();
        modificationPanel = new ModificationPanel();
        queryPanel = new QueryPanel();

        tabbedPane.addTab("Data Insertion  ", null, insertionPanel, "Insert new investors, companies, and stocks");
        tabbedPane.addTab("Data Modification  ", null, modificationPanel, "Modify investor, company, and stock records");
        tabbedPane.addTab("Data Query  ", null, queryPanel, "Run stock queries");

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 1) modificationPanel.refreshCombos();
            if (idx == 2) queryPanel.refreshCombos();
        });
    }

}
