package com.dashboard;

import com.dashboard.validation.SqlValidationService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SqlValidationServiceTest {
    private final SqlValidationService service=new SqlValidationService(new String[]{"customers","products","orders","order_items","employees","support_tickets"},5000);

    @Test void allowsSelectAndScopesCompany(){
        String sql=service.validateAndScope("SELECT order_status, count(*) AS value FROM orders GROUP BY order_status",42);
        assertTrue(sql.toLowerCase().contains("company_id"));
        assertTrue(sql.toLowerCase().contains("limit"));
    }
    @Test void rejectsWriteQueries(){
        assertThrows(IllegalArgumentException.class,()->service.validateAndScope("DROP TABLE orders",1));
    }
    @Test void rejectsUnknownTables(){
        assertThrows(IllegalArgumentException.class,()->service.validateAndScope("SELECT * FROM system.tables",1));
    }
    @Test void rejectsMultipleStatements(){
        assertThrows(IllegalArgumentException.class,()->service.validateAndScope("SELECT * FROM orders;; SELECT * FROM customers",1));
    }
}
