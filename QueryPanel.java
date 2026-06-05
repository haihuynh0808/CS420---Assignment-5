package stock_portfolio;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class QueryPanel extends JPanel {
	private static final long serialVersionUID = 1L;

    private JComboBox<String> cmbP1Investor;
    private JComboBox<String> cmbP1TradeType;
    private JComboBox<String> cmbP1Sort;
    private JTable tblP1;
    private DefaultTableModel mdlP1;
    private JLabel lblP1Count;

    private JComboBox<String> cmbP2Industry;
    private JComboBox<String> cmbP2TopN;
    private JTable tblP2;
    private DefaultTableModel mdlP2;
    private JLabel lblP2Count;

    public QueryPanel() {
        setLayout(new BorderLayout(0, 0));

        JLabel hint = new JLabel("  Set filters and click Run Query to display results.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));
        add(hint, BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane(JTabbedPane.LEFT);
        subTabs.addTab("Transactions by Investor", buildPattern1());
        subTabs.addTab("Top N Stocks by Volume", buildPattern2());
        add(subTabs, BorderLayout.CENTER);
    }

    public void refreshCombos() {
        loadInvestorsIntoCombo(cmbP1Investor);
        loadIndustriesIntoCombo(cmbP2Industry);
    }

    private JPanel buildPattern1() {
        JPanel outer = new JPanel(new BorderLayout(0, 6));
        outer.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filters.setBorder(new TitledBorder("Filters"));

        cmbP1Investor = new JComboBox<>();
        loadInvestorsIntoCombo(cmbP1Investor);
        cmbP1TradeType = new JComboBox<>(new String[]{"All", "BUY", "SELL"});
        cmbP1Sort = new JComboBox<>(new String[]{"Date newest first", "Date oldest first", "Quantity high → low"});

        filters.add(new JLabel("Investor:"));
        filters.add(cmbP1Investor);
        filters.add(Box.createHorizontalStrut(16));
        filters.add(new JLabel("Trade Type:"));
        filters.add(cmbP1TradeType);
        filters.add(Box.createHorizontalStrut(16));
        filters.add(new JLabel("Sort:"));
        filters.add(cmbP1Sort);

        JButton btnRun = runButton();
        filters.add(Box.createHorizontalStrut(16));
        filters.add(btnRun);
        outer.add(filters, BorderLayout.NORTH);

        mdlP1 = new DefaultTableModel(new String[]{"Trade Date", "Trade Type", "Ticker Symbol", "Company Name", "Industry", "Quantity", "Price per Share"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblP1 = styledTable(mdlP1);
        outer.add(new JScrollPane(tblP1), BorderLayout.CENTER);

        lblP1Count = countLabel();
        outer.add(lblP1Count, BorderLayout.SOUTH);

        btnRun.addActionListener(e -> runPattern1());
        return outer;
    }

    private void runPattern1() {
        String investorItem = (String) cmbP1Investor.getSelectedItem();
        if (investorItem == null) return;

        int investorId = extractId(investorItem);
        String tradeType = (String) cmbP1TradeType.getSelectedItem();

        String orderBy;
        switch (cmbP1Sort.getSelectedIndex()) {
            case 1: orderBy = "t.TradeDate ASC"; break;
            case 2: orderBy = "t.Quantity DESC"; break;
            default: orderBy = "t.TradeDate DESC"; break;
        }

        StringBuilder sql = new StringBuilder(
            "SELECT t.TradeDate, t.TradeType, s.TickerSymbol, c.CompanyName, c.Industry, t.Quantity, t.PricePerShare " +
            "FROM INVESTOR i " +
            "JOIN BROKERAGE_ACCOUNT a ON i.InvestorID = a.InvestorID " +
            "JOIN TRADE_TRANSACTION t ON a.AccountID = t.AccountID " +
            "JOIN STOCK s ON t.StockID = s.StockID " +
            "JOIN COMPANY c ON s.CompanyID = c.CompanyID " +
            "WHERE i.InvestorID = ? "
        );

        boolean filterByType = !"All".equals(tradeType);
        if (filterByType) sql.append("AND t.TradeType = ? ");
        sql.append("ORDER BY ").append(orderBy);

        mdlP1.setRowCount(0);
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            int param = 1;
            ps.setInt(param++, investorId);
            if (filterByType) ps.setString(param, tradeType);

            ResultSet rs = ps.executeQuery();
            int count = 0;
            while (rs.next()) {
                mdlP1.addRow(new Object[]{
                    rs.getDate("TradeDate"),
                    rs.getString("TradeType"),
                    rs.getString("TickerSymbol"),
                    rs.getString("CompanyName"),
                    rs.getString("Industry"),
                    rs.getInt("Quantity"),
                    String.format("$%,.2f", rs.getDouble("PricePerShare"))
                });
                count++;
            }
            lblP1Count.setText("  " + count + " record(s) returned.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Query error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildPattern2() {
        JPanel outer = new JPanel(new BorderLayout(0, 6));
        outer.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filters.setBorder(new TitledBorder("Filters"));

        cmbP2Industry = new JComboBox<>();
        loadIndustriesIntoCombo(cmbP2Industry);
        cmbP2TopN = new JComboBox<>(new String[]{"5", "15", "25", "All"});
        cmbP2TopN.setSelectedIndex(1);

        filters.add(new JLabel("Industry:"));
        filters.add(cmbP2Industry);
        filters.add(Box.createHorizontalStrut(16));
        filters.add(new JLabel("Top N:"));
        filters.add(cmbP2TopN);

        JButton btnRun = runButton();
        filters.add(Box.createHorizontalStrut(16));
        filters.add(btnRun);
        outer.add(filters, BorderLayout.NORTH);

        mdlP2 = new DefaultTableModel(new String[]{"Rank", "Ticker Symbol", "Company Name", "Industry", "Total Shares Traded", "Number of Transactions"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblP2 = styledTable(mdlP2);
        outer.add(new JScrollPane(tblP2), BorderLayout.CENTER);

        lblP2Count = countLabel();
        outer.add(lblP2Count, BorderLayout.SOUTH);

        btnRun.addActionListener(e -> runPattern2());
        return outer;
    }

    private void runPattern2() {
        String industry = (String) cmbP2Industry.getSelectedItem();
        String topN = (String) cmbP2TopN.getSelectedItem();
        boolean allIndustries = industry == null || "All Industries".equals(industry);
        boolean limitAll = "All".equals(topN);

        StringBuilder sql = new StringBuilder(
            "SELECT s.TickerSymbol, c.CompanyName, c.Industry, " +
            "SUM(t.Quantity) AS TotalSharesTraded, COUNT(t.TransactionID) AS NumberOfTransactions " +
            "FROM STOCK s " +
            "JOIN TRADE_TRANSACTION t ON s.StockID = t.StockID " +
            "JOIN COMPANY c ON s.CompanyID = c.CompanyID "
        );
        if (!allIndustries) sql.append("WHERE c.Industry = ? ");
        sql.append("GROUP BY s.StockID, s.TickerSymbol, c.CompanyName, c.Industry ");
        sql.append("ORDER BY TotalSharesTraded DESC ");
        if (!limitAll) sql.append("LIMIT ?");

        mdlP2.setRowCount(0);
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            int param = 1;
            if (!allIndustries) ps.setString(param++, industry);
            if (!limitAll) ps.setInt(param, Integer.parseInt(topN));

            ResultSet rs = ps.executeQuery();
            int rank = 1;
            int count = 0;
            while (rs.next()) {
                mdlP2.addRow(new Object[]{
                    rank++,
                    rs.getString("TickerSymbol"),
                    rs.getString("CompanyName"),
                    rs.getString("Industry"),
                    String.format("%,d", rs.getInt("TotalSharesTraded")),
                    rs.getInt("NumberOfTransactions")
                });
                count++;
            }
            lblP2Count.setText("  " + count + " record(s) returned.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Query error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadInvestorsIntoCombo(JComboBox<String> cmb) {
        if (cmb == null) return;
        cmb.removeAllItems();
        String sql = "SELECT InvestorID, FirstName, LastName FROM INVESTOR ORDER BY LastName, FirstName";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cmb.addItem(rs.getInt("InvestorID") + " – " + rs.getString("FirstName") + " " + rs.getString("LastName"));
            }
        } catch (SQLException ex) {
            cmb.addItem("(connection error)");
        }
    }

    private void loadIndustriesIntoCombo(JComboBox<String> cmb) {
        if (cmb == null) return;
        cmb.removeAllItems();
        cmb.addItem("All Industries");
        String sql = "SELECT DISTINCT Industry FROM COMPANY ORDER BY Industry";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) cmb.addItem(rs.getString("Industry"));
        } catch (SQLException ex) {
        }
    }

    private int extractId(String item) {
        return Integer.parseInt(item.split(" – ")[0].trim());
    }

    private JButton runButton() {
        JButton btn = new JButton("Run Query");
        btn.setBackground(new Color(60, 130, 200));
        btn.setForeground(Color.blue);
        btn.setFocusPainted(false);
        return btn;
    }

    private JLabel countLabel() {
        JLabel lbl = new JLabel("Run a query to see results.");
        lbl.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lbl.setForeground(Color.GRAY);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
        return lbl;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        return table;
    }

}
