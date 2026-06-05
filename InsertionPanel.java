package stock_portfolio;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.*;

public class InsertionPanel extends JPanel {
	private static final long serialVersionUID =1L;
	
	private JTextField txtInvestorFirstName;
	private JTextField txtInvestorLastName;
	private JTextField txtInvestorEmail;
	private JTextField txtInvestorPhone;
	private JLabel lblInvestorStatus;
	
	private JTextField txtCompanyName;
	private JTextField txtCompanyIndustry;
	private JTextField txtCompanyCountry;
	private JTextField txtCompanyFoundedYear;
	private JLabel lblCompanyStatus;
	
	private JComboBox<String> cmbStockCompany;
	private JTextField txtStockTicker;
	private JTextField txtStockExchange;
	private JTextField txtStockCurrentPrice;
	private JLabel lblStockStatus;
	
	public InsertionPanel() {
        setLayout(new BorderLayout(0, 0));

        JLabel hint = new JLabel("  Fields marked with * are required. Others may be left blank.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));
        add(hint, BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane(JTabbedPane.LEFT);
        subTabs.addTab("Investor", buildInvestorPanel());
        subTabs.addTab("Company", buildCompanyPanel());
        subTabs.addTab("Stock", buildStockPanel());
        subTabs.addChangeListener(e -> {
            if (subTabs.getSelectedIndex() == 2) {
                loadCompaniesIntoCombo(cmbStockCompany);
            }
        });

        add(subTabs, BorderLayout.CENTER);
    }

    private JPanel buildInvestorPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Insert New Investor"));
        GridBagConstraints gbc = defaultGBC();

        txtInvestorFirstName = new JTextField(24);
        txtInvestorLastName = new JTextField(24);
        txtInvestorEmail = new JTextField(24);
        txtInvestorPhone = new JTextField(18);

        addRow(p, gbc, 0, "First Name *", txtInvestorFirstName);
        addRow(p, gbc, 1, "Last Name *", txtInvestorLastName);
        addRow(p, gbc, 2, "Email *", txtInvestorEmail);
        addRow(p, gbc, 3, "Phone", txtInvestorPhone);

        JButton btnInsert = createBlueButton("Insert Investor");
        JButton btnClear = new JButton("Clear");
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.add(btnInsert);
        btnRow.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 8, 4, 8);
        p.add(btnRow, gbc);

        lblInvestorStatus = new JLabel(" ");
        lblInvestorStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));
        gbc.gridy = 5; gbc.insets = new Insets(2, 10, 8, 8);
        p.add(lblInvestorStatus, gbc);

        btnInsert.addActionListener(e -> insertInvestor());
        btnClear.addActionListener(e -> {
            clearFields(txtInvestorFirstName, txtInvestorLastName, txtInvestorEmail, txtInvestorPhone);
            lblInvestorStatus.setText(" ");
        });
        return p;
    }

    private void insertInvestor() {
        String firstName = txtInvestorFirstName.getText().trim();
        String lastName = txtInvestorLastName.getText().trim();
        String email = txtInvestorEmail.getText().trim();
        String phone = txtInvestorPhone.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            showStatus(lblInvestorStatus, "First name, last name, and email are required.", Color.RED);
            return;
        }

        String sql = "INSERT INTO INVESTOR (FirstName, LastName, Email, Phone) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, email);
            if (phone.isEmpty()) ps.setNull(4, Types.VARCHAR); else ps.setString(4, phone);
            ps.executeUpdate();
            showStatus(lblInvestorStatus, "Investor inserted successfully.", new Color(0, 140, 0));
            clearFields(txtInvestorFirstName, txtInvestorLastName, txtInvestorEmail, txtInvestorPhone);
        } catch (SQLException ex) {
            showStatus(lblInvestorStatus, "DB Error: " + ex.getMessage(), Color.RED);
        }
    }

    private JPanel buildCompanyPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Insert New Company"));
        GridBagConstraints gbc = defaultGBC();

        txtCompanyName = new JTextField(24);
        txtCompanyIndustry = new JTextField(24);
        txtCompanyCountry = new JTextField(24);
        txtCompanyFoundedYear = new JTextField(8);

        addRow(p, gbc, 0, "Company Name *", txtCompanyName);
        addRow(p, gbc, 1, "Industry *", txtCompanyIndustry);
        addRow(p, gbc, 2, "Country *", txtCompanyCountry);
        addRow(p, gbc, 3, "Founded Year", txtCompanyFoundedYear);

        JButton btnInsert = createBlueButton("Insert Company");
        JButton btnClear = new JButton("Clear");
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.add(btnInsert);
        btnRow.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 8, 4, 8);
        p.add(btnRow, gbc);

        lblCompanyStatus = new JLabel(" ");
        lblCompanyStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));
        gbc.gridy = 5; gbc.insets = new Insets(2, 10, 8, 8);
        p.add(lblCompanyStatus, gbc);

        btnInsert.addActionListener(e -> insertCompany());
        btnClear.addActionListener(e -> {
            clearFields(txtCompanyName, txtCompanyIndustry, txtCompanyCountry, txtCompanyFoundedYear);
            lblCompanyStatus.setText(" ");
        });
        return p;
    }

    private void insertCompany() {
        String name = txtCompanyName.getText().trim();
        String industry = txtCompanyIndustry.getText().trim();
        String country = txtCompanyCountry.getText().trim();
        String foundedStr = txtCompanyFoundedYear.getText().trim();

        if (name.isEmpty() || industry.isEmpty() || country.isEmpty()) {
            showStatus(lblCompanyStatus, "Company name, industry, and country are required.", Color.RED);
            return;
        }

        String sql = "INSERT INTO COMPANY (CompanyName, Industry, Country, FoundedYear) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, industry);
            ps.setString(3, country);
            if (foundedStr.isEmpty()) ps.setNull(4, Types.INTEGER); else ps.setInt(4, Integer.parseInt(foundedStr));
            ps.executeUpdate();
            showStatus(lblCompanyStatus, "Company inserted successfully.", new Color(0, 140, 0));
            clearFields(txtCompanyName, txtCompanyIndustry, txtCompanyCountry, txtCompanyFoundedYear);
            loadCompaniesIntoCombo(cmbStockCompany);
        } catch (NumberFormatException ex) {
            showStatus(lblCompanyStatus, "Founded Year must be an integer.", Color.RED);
        } catch (SQLException ex) {
            showStatus(lblCompanyStatus, "DB Error: " + ex.getMessage(), Color.RED);
        }
    }

    private JPanel buildStockPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Insert New Stock"));
        GridBagConstraints gbc = defaultGBC();

        cmbStockCompany = new JComboBox<>();
        txtStockTicker = new JTextField(16);
        txtStockExchange = new JTextField(18);
        txtStockCurrentPrice = new JTextField(10);
        loadCompaniesIntoCombo(cmbStockCompany);

        addRow(p, gbc, 0, "Company *", cmbStockCompany);
        addRow(p, gbc, 1, "Ticker Symbol *", txtStockTicker);
        addRow(p, gbc, 2, "Exchange *", txtStockExchange);
        addRow(p, gbc, 3, "Current Price *", txtStockCurrentPrice);

        JButton btnInsert = createBlueButton("Insert Stock");
        JButton btnClear = new JButton("Clear");
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.add(btnInsert);
        btnRow.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 8, 4, 8);
        p.add(btnRow, gbc);

        lblStockStatus = new JLabel(" ");
        lblStockStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));
        gbc.gridy = 5; gbc.insets = new Insets(2, 10, 8, 8);
        p.add(lblStockStatus, gbc);

        btnInsert.addActionListener(e -> insertStock());
        btnClear.addActionListener(e -> {
            clearFields(txtStockTicker, txtStockExchange, txtStockCurrentPrice);
            lblStockStatus.setText(" ");
        });
        return p;
    }

    private void insertStock() {
        String selectedCompany = (String) cmbStockCompany.getSelectedItem();
        String ticker = txtStockTicker.getText().trim();
        String exchange = txtStockExchange.getText().trim();
        String priceStr = txtStockCurrentPrice.getText().trim();

        if (selectedCompany == null || ticker.isEmpty() || exchange.isEmpty() || priceStr.isEmpty()) {
            showStatus(lblStockStatus, "Company, ticker symbol, exchange, and current price are required.", Color.RED);
            return;
        }

        try {
            int companyId = extractId(selectedCompany);
            double currentPrice = Double.parseDouble(priceStr);
            if (currentPrice < 0) {
                showStatus(lblStockStatus, "Current Price cannot be negative.", Color.RED);
                return;
            }

            String sql = "INSERT INTO STOCK (TickerSymbol, ExchangeName, CurrentPrice, CompanyID) VALUES (?,?,?,?)";
            try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
                ps.setString(1, ticker);
                ps.setString(2, exchange);
                ps.setDouble(3, currentPrice);
                ps.setInt(4, companyId);
                ps.executeUpdate();
                showStatus(lblStockStatus, "Stock inserted successfully.", new Color(0, 140, 0));
                clearFields(txtStockTicker, txtStockExchange, txtStockCurrentPrice);
            }
        } catch (NumberFormatException ex) {
            showStatus(lblStockStatus, "Current Price must be numeric.", Color.RED);
        } catch (SQLException ex) {
            showStatus(lblStockStatus, "DB Error: " + ex.getMessage(), Color.RED);
        }
    }

    private void loadCompaniesIntoCombo(JComboBox<String> cmb) {
        if (cmb == null) return;
        cmb.removeAllItems();
        String sql = "SELECT CompanyID, CompanyName FROM COMPANY ORDER BY CompanyName";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) cmb.addItem(rs.getInt("CompanyID") + " – " + rs.getString("CompanyName"));
        } catch (SQLException ex) {
            cmb.addItem("(connection error)");
        }
    }

    private int extractId(String item) {
        return Integer.parseInt(item.split(" – ")[0].trim());
    }

    private JButton createBlueButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(60, 130, 200));
        btn.setForeground(Color.black);
        btn.setFocusPainted(false);
        return btn;
    }

    private void showStatus(JLabel lbl, String msg, Color color) {
        lbl.setText(msg);
        lbl.setForeground(color);
    }

    private void clearFields(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }

    private GridBagConstraints defaultGBC() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        gbc.insets = new Insets(6, 10, 6, 4);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        p.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 4, 6, 12);
        p.add(field, gbc);
    }
}
