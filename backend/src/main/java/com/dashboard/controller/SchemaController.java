package com.dashboard.controller;
import com.dashboard.service.DbSchemaService;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/schema")
public class SchemaController {
    private final DbSchemaService schemas;public SchemaController(DbSchemaService schemas){this.schemas=schemas;}
    @GetMapping("/tables") public List<String> tables(){return schemas.tableNames();}
    @GetMapping("/tables/{tableName}") public Map<String,Object> table(@PathVariable String tableName){return schemas.tableSchema(tableName);}
}
