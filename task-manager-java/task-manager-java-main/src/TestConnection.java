import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            System.out.println(
                    "Database Connected Successfully!"
            );

            conn.close();

        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );
        }
    }
}