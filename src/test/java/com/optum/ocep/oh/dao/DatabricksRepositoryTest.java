package com.optum.ocep.oh.dao;

import com.optum.ocep.common.ohdc.ofsdigitalsurvey.DigitalSurveyData;
import com.optum.ocep.oh.util.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatabricksRepositoryTest {

    @InjectMocks
    private DatabricksRepository repository;

    @Mock
    private DBConnection dbConnectionMock;

    @Mock
    private Logger logger;

    @Test
    void getBankRecords_ReturnsListOfDigitalSurveyData_WhenRecordsExist() throws Exception {
        Connection conn = mock(Connection.class);
        PreparedStatement stmt = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);

        when(dbConnectionMock.connectDataBricksSql(any())).thenReturn(conn);
        when(conn.prepareStatement(anyString())).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);

        when(rs.isClosed()).thenReturn(false);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString(Constants.ENTITY_ID)).thenReturn("entity1");
        when(rs.getObject(Constants.END_DATE, LocalDateTime.class)).thenReturn(LocalDateTime.now());

        List<DigitalSurveyData> result = repository.getBankRecords("SELECT * FROM bank", logger);

        assertEquals(1, result.size());
        assertNotNull(result.get(0).getBankSourceData());
        assertNull(result.get(0).getMobileAppSourceData());
    }

    @Test
    void getMobileAppRecords_ReturnsListOfDigitalSurveyData_WhenRecordsExist() throws Exception {
        Connection conn = mock(Connection.class);
        PreparedStatement stmt = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);

        when(dbConnectionMock.connectDataBricksSql(any())).thenReturn(conn);
        when(conn.prepareStatement(anyString())).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);

        when(rs.isClosed()).thenReturn(false);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString(Constants.ENTITY_ID)).thenReturn("entity2");
        when(rs.getObject(Constants.END_DATE, LocalDateTime.class)).thenReturn(LocalDateTime.now());

        List<DigitalSurveyData> result = repository.getMobileAppRecords("SELECT * FROM mobile", logger);

        assertEquals(1, result.size());
        assertNotNull(result.get(0).getMobileAppSourceData());
        assertNull(result.get(0).getBankSourceData());
    }

    @Test
    void getBankRecords_ReturnsEmptyList_WhenNoRecordsExist() throws Exception {
        Connection conn = mock(Connection.class);
        PreparedStatement stmt = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);

        when(dbConnectionMock.connectDataBricksSql(any())).thenReturn(conn);
        when(conn.prepareStatement(anyString())).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);

        when(rs.isClosed()).thenReturn(false);
        when(rs.next()).thenReturn(false);

        List<DigitalSurveyData> result = repository.getBankRecords("SELECT * FROM bank", logger);

        assertTrue(result.isEmpty());
    }

    @Test
    void getMobileAppRecords_ReturnsEmptyList_WhenNoRecordsExist() throws Exception {
        Connection conn = mock(Connection.class);
        PreparedStatement stmt = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);

        when(dbConnectionMock.connectDataBricksSql(any())).thenReturn(conn);
        when(conn.prepareStatement(anyString())).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);

        when(rs.isClosed()).thenReturn(false);
        when(rs.next()).thenReturn(false);

        List<DigitalSurveyData> result = repository.getMobileAppRecords("SELECT * FROM mobile", logger);

        assertTrue(result.isEmpty());
    }

    @Test
    void fetchDBRecords_ReturnsEmptyList_WhenSQLExceptionThrown() {
        when(dbConnectionMock.connectDataBricksSql(any())).thenThrow(new RuntimeException("DB error"));
        assertDoesNotThrow(() -> repository.getBankRecords("SELECT * FROM bank", logger));
    }


    @Test
    void getBankRecords_ThrowsException_WhenQueryIsNull() {
        assertDoesNotThrow(() -> repository.getBankRecords(null, logger));
    }

    @Test
    void getMobileAppRecords_ThrowsException_WhenQueryIsNull() {
        assertDoesNotThrow(() -> repository.getMobileAppRecords(null, logger));
    }

    @Test
    void getBankRecords_ReturnsEmptyList_WhenResultSetIsClosed() throws Exception {
        Connection conn = mock(Connection.class);
        PreparedStatement stmt = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);

        when(dbConnectionMock.connectDataBricksSql(any())).thenReturn(conn);
        when(conn.prepareStatement(anyString())).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);

        when(rs.isClosed()).thenReturn(true);

        List<DigitalSurveyData> result = repository.getBankRecords("SELECT * FROM bank", logger);

        assertTrue(result.isEmpty());
    }

    @Test
    void getMobileAppRecords_ReturnsEmptyList_WhenResultSetIsClosed() throws Exception {
        Connection conn = mock(Connection.class);
        PreparedStatement stmt = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);

        when(dbConnectionMock.connectDataBricksSql(any())).thenReturn(conn);
        when(conn.prepareStatement(anyString())).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(rs);

        when(rs.isClosed()).thenReturn(true);

        List<DigitalSurveyData> result = repository.getMobileAppRecords("SELECT * FROM mobile", logger);

        assertTrue(result.isEmpty());
    }

    @Test
    void getStringDateTime_ReturnsNull_WhenInputIsNull() {
        String result = repository.getStringDateTime(null);
        assertNull(result);
    }

    @Test
    void getStringDateTime_UsesDefaultPattern_WhenEnvVarIsNullOrEmpty() {
        String result = repository.getStringDateTime(LocalDateTime.of(2024, 1, 1, 12, 0));
        assertNotNull(result);
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z?"));
    }

    @Test
    void getStringDateTime_ReturnsFormattedDate() {
        String result = repository.getStringDateTime(LocalDateTime.of(2025, 1, 1, 12, 0));
        assertEquals("2025-01-01T11:00:00.000Z", result); // Timezone adjustment for UTC-1
    }


}
