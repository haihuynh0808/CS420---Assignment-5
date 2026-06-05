package stock_portfolio;

public class TestConnection {
	public static void main(String[] args) {
        try {
            DatabaseConnection.getConnection();
            System.out.println("Database connection successful.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
