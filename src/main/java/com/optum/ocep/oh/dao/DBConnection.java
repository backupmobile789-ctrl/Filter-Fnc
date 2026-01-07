package com.optum.ocep.oh.dao;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

// Class that establishes sql connection to Databricks
public class DBConnection {
    private static final StringWriter sw = new StringWriter();
    private static final PrintWriter pw = new PrintWriter(sw);

    private static final String VAULT_TOKEN = System.getenv("DB_TOKEN");
    private static final String JDBC_URL = System.getenv("DB_URL");
    private static final String DB_URL = JDBC_URL + VAULT_TOKEN;
    private static final String DB_DRIVER = "com.databricks.client.jdbc.Driver";
    private Connection connection = null;

    /**
     * creates databricks sql connection
     *
     * @param logger to log successes and errors
     * @return sql connection
     */
    public Connection connectDataBricksSql(Logger logger) {
        try {
            if (null == connection || connection.isClosed()) {
                logger.info(">>> Creating DB Connection...");
                Class.forName(DB_DRIVER);
                connection = DriverManager.getConnection(DB_URL);

                logger.info(">>> DB Connection Created...");
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace(pw);
            logger.severe(String.format("DBConnection: Exception in Creating DB Connection %s", sw));
        }
        return connection;
    }
}
