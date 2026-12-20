package com.dashboard.service;
import com.dashboard.cache.SchemaCache;
import com.dashboard.repository.clickhouse.ClickHouseRepository;
import org.springframework.stereotype.Service;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DbSchemaService {
    private final ClickHouseRepository clickHouse;private final SchemaCache cache;
    public DbSchemaService(ClickHouseRepository clickHouse,SchemaCache cache){this.clickHouse=clickHouse;this.cache=cache;}
    public List<String> tableNames(){try{return clickHouse.tableNames();}catch(SQLException e){throw new RuntimeException("Unable to retrieve database tables",e);}}
    public Map<String,Object> tableSchema(String tableName){
        if(!tableNames().contains(tableName))throw new IllegalArgumentException("Unknown analytics table");
        Object cached=cache.get(tableName); if(cached!=null)return (Map<String,Object>)cached;
        try{Map<String,Object> schema=clickHouse.tableSchema(tableName);cache.put(tableName,schema);return schema;}catch(SQLException e){throw new RuntimeException("Unable to retrieve table schema",e);}
    }
    public String relevantSchema(String prompt){
        String lower=prompt.toLowerCase(Locale.ROOT);
        Set<String> relevant=new LinkedHashSet<>();
        Map<String,List<String>> terms=Map.of("customers",List.of("customer"),"orders",List.of("order","sales","revenue"),"order_items",List.of("item","product"),"products",List.of("product"),"employees",List.of("employee","staff"),"support_tickets",List.of("ticket","support"));
        terms.forEach((table,keys)->{if(keys.stream().anyMatch(lower::contains))relevant.add(table);});
        if(relevant.isEmpty())relevant.addAll(List.of("customers","orders","order_items","products","employees","support_tickets"));
        if(relevant.size()>3){
            List<String> firstThree=new ArrayList<>(relevant).subList(0,3);
            relevant.clear();
            relevant.addAll(firstThree);
        }
        return relevant.stream().map(t->tableSchema(t).toString()).collect(Collectors.joining("\n"));
    }
    public void clear(){cache.clear();}
}
