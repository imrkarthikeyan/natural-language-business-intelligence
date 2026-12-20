package com.dashboard.repository.clickhouse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class ClickHouseRepository {
    private final String url,username,password;
    public ClickHouseRepository(@Value("${app.clickhouse.url}")String url,@Value("${app.clickhouse.username}")String username,@Value("${app.clickhouse.password}")String password){
        this.url=url;this.username=username;this.password=password;
    }
    public List<Map<String,Object>> findListOfDataFromSql(String sql,int timeoutSeconds)throws SQLException{
        Properties props=new Properties();props.setProperty("user",username);props.setProperty("password",password);props.setProperty("compress","0");
        try(Connection c=DriverManager.getConnection(url,props)){
            try(Statement s=c.createStatement()){
                s.setQueryTimeout(timeoutSeconds);
                try(ResultSet rs=s.executeQuery(sql)){
                    ResultSetMetaData md=rs.getMetaData();
                    int count=md.getColumnCount();
                    List<Map<String,Object>> rows=new ArrayList<>();
                    while(rs.next()){
                        Map<String,Object> row=new LinkedHashMap<>();
                        for(int i=1;i<=count;i++){
                            Object value=rs.getObject(i);
                            row.put(md.getColumnLabel(i),value instanceof Number n?n:value==null?null:String.valueOf(value));
                        }
                        rows.add(row);
                    }
                    return rows;
                }
            }
        }
    }
    public List<String> tableNames()throws SQLException{
        Properties props=new Properties();props.setProperty("user",username);props.setProperty("password",password);props.setProperty("compress","0");
        try(Connection c=DriverManager.getConnection(url,props)){
            List<String> tables=new ArrayList<>();
            try(Statement s=c.createStatement();ResultSet rs=s.executeQuery("SHOW TABLES FROM dashboard_analytics")){
                while(rs.next()) tables.add(rs.getString(1));
            }
            return tables;
        }
    }
    public Map<String,Object> tableSchema(String tableName)throws SQLException{
        Properties props=new Properties();props.setProperty("user",username);props.setProperty("password",password);props.setProperty("compress","0");
        try(Connection c=DriverManager.getConnection(url,props)){
            Map<String,Object> result=new LinkedHashMap<>();
            List<Map<String,String>> columns=new ArrayList<>();
            try(Statement s=c.createStatement();ResultSet rs=s.executeQuery("DESCRIBE TABLE dashboard_analytics."+tableName)){while(rs.next()){
                Map<String,String> column=new LinkedHashMap<>();
                column.put("name",rs.getString("name"));column.put("type",rs.getString("type"));
                column.put("comment","");columns.add(column);
            }}
            result.put("table",tableName);result.put("columns",columns);return result;
        }
    }
}
