package stock_portfolio;

import java.sql.*;

public class DatabaseConnection {
	private static final String URL = "jdbc:mysql://localhost:3306/stock_portfolio_db";
	private static final String USER = "root";
	private static final String PASSWORD = "cs380";
	
	private static Connection connection = null;
	
	public static Connection getConnection() throws SQLException {
		if (connection == null || connection.isClosed()) {
			try { 
				Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j to your build path.", e);
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                connection = null;
            }
        }
    }

    private DatabaseConnection() {}
}
