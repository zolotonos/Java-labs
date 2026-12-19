import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final String PROPERTIES_PATH = "resources/db.properties";
    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection() throws IOException {
        Properties props = new Properties();
        try (FileInputStream input = new FileInputStream(PROPERTIES_PATH)) {
            props.load(input);
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
        if (url == null || user == null || password == null) {
            throw new IllegalStateException("Файл властивостей не містить усіх параметрів підключення.");
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}