package org.green.doosla.config;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class DooslaRowMapper implements RowMapper<Map<String, String>> {

	@Override
    public Map<String, String> mapRow(ResultSet rs, int rowNum) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        
        String[] columnLabels = new String[columnCount];
        for (int i = 0; i < columnCount; i++) {
            columnLabels[i] = metaData.getColumnLabel(i + 1);
        }

        Map<String, String> rowMap = new HashMap<>();
        for (int i = 0; i < columnCount; i++) {
            Object value = rs.getObject(i + 1);
            rowMap.put(columnLabels[i], value != null ? value.toString() : null);
        }
        return rowMap;
    }
	
}