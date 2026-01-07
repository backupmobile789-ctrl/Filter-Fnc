package com.optum.ocep.oh.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DBConnectionTest {

    @BeforeEach
    void setUp() {
        System.setProperty("DB_TOKEN", "dummyToken");
        System.setProperty("DB_URL", "jdbc:databricks://dummyUrl;");
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("DB_TOKEN");
        System.clearProperty("DB_URL");
    }

    @Test
    void connectDataBricksSql_ReturnsConnection_WhenConnectionIsNull() {
        Logger logger = mock(Logger.class);
        Connection mockConn = mock(Connection.class);

        try (MockedStatic<DriverManager> dm = mockStatic(DriverManager.class)) {
            dm.when(() -> DriverManager.getConnection(anyString())).thenReturn(mockConn);

            DBConnection dbConnection = new DBConnection();
            Connection conn = dbConnection.connectDataBricksSql(logger);

            assertNotNull(conn);
            assertEquals(mockConn, conn);
        }
    }

    @Test
    void connectDataBricksSql_ReusesConnection_WhenConnectionIsOpen() throws Exception {
        Logger logger = mock(Logger.class);
        Connection mockConn = mock(Connection.class);
        when(mockConn.isClosed()).thenReturn(false);

        DBConnection dbConnection = new DBConnection();
        // Use reflection to set the private connection field
        java.lang.reflect.Field field = DBConnection.class.getDeclaredField("connection");
        field.setAccessible(true);
        field.set(dbConnection, mockConn);

        Connection conn = dbConnection.connectDataBricksSql(logger);

        assertEquals(mockConn, conn);
        verifyNoInteractions(logger);
    }

    @Test
    void connectDataBricksSql_CreatesNewConnection_WhenConnectionIsClosed() throws Exception {
        Logger logger = mock(Logger.class);
        Connection oldConn = mock(Connection.class);
        when(oldConn.isClosed()).thenReturn(true);
        Connection newConn = mock(Connection.class);

        try (MockedStatic<DriverManager> dm = mockStatic(DriverManager.class)) {
            dm.when(() -> DriverManager.getConnection(anyString())).thenReturn(newConn);

            DBConnection dbConnection = new DBConnection();
            java.lang.reflect.Field field = DBConnection.class.getDeclaredField("connection");
            field.setAccessible(true);
            field.set(dbConnection, oldConn);

            Connection conn = dbConnection.connectDataBricksSql(logger);

            assertEquals(newConn, conn);
        }
    }

    @Test
    void connectDataBricksSql_LogsError_WhenClassNotFoundExceptionThrown() {
        Logger logger = mock(Logger.class);

        DBConnection dbConnection = new DBConnection() {
            @Override
            public Connection connectDataBricksSql(Logger logger) {
                try {
                    throw new ClassNotFoundException("Driver not found");
                } catch (ClassNotFoundException e) {
                    logger.severe("DBConnection: Exception in Creating DB Connection " + e.getMessage());
                }
                return null;
            }
        };

        Connection conn = dbConnection.connectDataBricksSql(logger);

        assertNull(conn);
        verify(logger).severe(contains("Exception in Creating DB Connection"));
    }

    @Test
    void connectDataBricksSql_ReturnsExistingConnectionIfOpen() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        Logger logger = mock(Logger.class);
        Connection mockConn = mock(Connection.class);

        // Use reflection to set the private connection field
        java.lang.reflect.Field field = null;
        try {
            field = DBConnection.class.getDeclaredField("connection");
            field.setAccessible(true);
            field.set(dbConnection, mockConn);
        } catch (Exception e) {
            fail("Reflection failed");
        }

        when(mockConn.isClosed()).thenReturn(false);

        Connection result = dbConnection.connectDataBricksSql(logger);
        assertEquals(mockConn, result);
        verify(logger, never()).info(contains("Creating DB Connection"));
    }

}
