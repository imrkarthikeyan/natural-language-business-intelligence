package com.dashboard.validation;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.*;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class SqlValidationService {
    private final Set<String> allowed;private final int maxRows;
    public SqlValidationService(@Value("${app.analytics.allowed-tables}") String[] allowed,@Value("${app.analytics.max-rows}") int maxRows){this.allowed=new HashSet<>(Arrays.stream(allowed).map(String::trim).map(String::toLowerCase).toList());this.maxRows=maxRows;}
    public String validateAndScope(String sql,long companyId){
        if(sql==null||sql.isBlank())throw new IllegalArgumentException("AI generated an empty SQL query");
        if(Pattern.compile("[;][\\s]*[;]|(^|;)\\s*(INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|TRUNCATE|GRANT|REVOKE|SYSTEM)",Pattern.CASE_INSENSITIVE).matcher(sql).find())throw new IllegalArgumentException("Only a single read-only SELECT query is allowed");
        if(sql.contains("--")||sql.contains("/*")||sql.contains("*/"))throw new IllegalArgumentException("SQL comments are not allowed");
        String clean=sql.trim().replaceAll(";+$","");
        try{
            Statement statement=CCJSqlParserUtil.parse(clean);
            if(!(statement instanceof Select))throw new IllegalArgumentException("Only SELECT queries are allowed");
            TablesNamesFinder finder=new TablesNamesFinder();
            List<String> tables=finder.getTableList(statement);
            if(tables==null||tables.isEmpty())throw new IllegalArgumentException("The query must reference an analytics table");
            for(String table:tables)if(!allowed.contains(table.toLowerCase()))throw new IllegalArgumentException("Table is not allowed: "+table);
            Select select=(Select)statement;
            PlainSelect plain=(PlainSelect)select.getPlainSelect();
            EqualsTo companyPredicate=new EqualsTo();
            companyPredicate.setLeftExpression(new net.sf.jsqlparser.schema.Column("company_id"));
            companyPredicate.setRightExpression(new LongValue(companyId));
            Expression where=plain.getWhere();
            plain.setWhere(where==null?companyPredicate:new net.sf.jsqlparser.expression.operators.conditional.AndExpression(where,companyPredicate));
            Limit limit=new Limit();limit.setRowCount(new LongValue(maxRows));plain.setLimit(limit);
            return plain.toString();
        }catch(JSQLParserException e){throw new IllegalArgumentException("Invalid SQL generated: "+e.getMessage());}
    }
}
