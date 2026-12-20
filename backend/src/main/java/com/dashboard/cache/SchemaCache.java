package com.dashboard.cache;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Component
public class SchemaCache {
    private final Map<String,Object> values=new ConcurrentHashMap<>();
    public Object get(String key){return values.get(key);}
    public void put(String key,Object value){values.put(key,value);}
    public void clear(){values.clear();}
}
