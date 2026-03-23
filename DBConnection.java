import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() throws Exception {
        String url = "jdbc:mysql://localhost:3306/parknova";
        String user = "root";
        String password = "Harshitha@2006"; // put your mysql password

        return DriverManager.getConnection(url, user, password);
    }
}