import java.sql.*;
import java.util.Scanner;

public class sample {
    //SQL Server connection information
    final static String HOSTNAME = "genc0000-sql-server.database.windows.net";
    final static String DBNAME = "cs-dsa-4513-sql-db";
    final static String USERNAME = "genc0000";
    final static String PASSWORD = "Maxence01!";

    //connection string
    final static String URL =
        String.format("jdbc:sqlserver://%s:1433;database=%s;user=%s;password=%s;"
        + "encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;"
        + "loginTimeout=30;", HOSTNAME, DBNAME, USERNAME, PASSWORD);

    //query to display all pilots
    final static String QUERY_TEMPLATE = "SELECT plid, plname, hours FROM Pilot ORDER BY plid;";

    //menu prompt
    final static String PROMPT =
        "\nPlease select one of the options below:\n" +
        "1) Insert Pilot (Hours based on average flight time of ALL flights);\n" +
        "2) Insert Pilot (Hours based on passenger TIER);\n" +
        "3) Display all Pilots;\n" +
        "4) Quit";

    public static void main(String[] args) throws SQLException {
        System.out.println("Welcome to the Pilot Management Application!");
        final Scanner sc = new Scanner(System.in);
        String option = "";

        while (!option.equals("4")) { //looping until exit 
            System.out.println(PROMPT);
            option = sc.next().trim();
            sc.nextLine(); //waits until input

            if (option.equals("1")) {
                System.out.println("Enter pilot ID:");
                int plid = sc.nextInt();
                sc.nextLine();
                System.out.println("Enter pilot name:");
                String plname = sc.nextLine();

                Connection connection = DriverManager.getConnection(URL);
                Statement statement = connection.createStatement();

                //formatting query string InsertPilotAvgTime procedure
                String sql = String.format("EXEC InsertPilotAvgTime %d, '%s';", plid, plname);
                statement.executeUpdate(sql);

                System.out.println("Pilot inserted using average flight time of all flights.");

                statement.close();
                connection.close();
            }

            else if (option.equals("2")) {
                System.out.println("Enter pilot ID (integer):");
                int plid = sc.nextInt();
                sc.nextLine();
                System.out.println("Enter pilot name:");
                String plname = sc.nextLine();
                System.out.println("Enter passenger tier (Gold, Silver, Bronze):");
                String tier = sc.nextLine();

                Connection connection = DriverManager.getConnection(URL);
                Statement statement = connection.createStatement();

                //formatting query string to work with InsertPilotTierBased procedure
                String sql = String.format("EXEC InsertPilotTierBased %d, '%s', '%s';", plid, plname, tier);
                statement.executeUpdate(sql);

                System.out.println("Pilot inserted using tier-based average flight time.");

                statement.close();
                connection.close();
            }

            else if (option.equals("3")) {
                Connection connection = DriverManager.getConnection(URL);
                Statement statement = connection.createStatement();
                ResultSet results = statement.executeQuery(QUERY_TEMPLATE);

                System.out.println("plid | plname | hours");
                while (results.next()) { //gets each value from each column in each row
                    System.out.println(results.getInt(1) + " | " + results.getString(2) + " | " + results.getDouble(3));
                }

                results.close();
                statement.close();
                connection.close();
            }

            else if (option.equals("4")) {
                System.out.println("Exiting! Goodbye!");
            }

            else {
                System.out.println("Unrecognized option. Please try again!");
            }
        }

        sc.close();
    }
}

