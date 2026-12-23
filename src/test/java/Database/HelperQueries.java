package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class HelperQueries {

    private static Connection conn;
    private static Statement stmt;

    public static void setupConnection(String url, String user, String password) {
        try {
            conn = DriverManager.getConnection(url, user, password);
            stmt = conn.createStatement();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void teardownConnection() {
        try {
            if (stmt != null)
                stmt.close();
            if (conn != null)
                conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void resetUserSession_Postgresql(String username) {
        try {

            String query = "UPDATE public.users\n" +
                    "SET session_id = NULL\n" +
                    "WHERE display_name = '" + username + "';";
            stmt.executeUpdate(query);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteUser_Postgresql(String username) {
        try {
            String query = "DELETE FROM public.users\n" +
                    "WHERE display_name = '" + username + "';";
            stmt.executeUpdate(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
