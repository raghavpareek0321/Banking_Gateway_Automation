package com.rebellag.gateway.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Env {
    private final Map<String, String> vars = new HashMap<>();

    public static Env fromFile(String path) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode node = mapper.readTree(new File(path));
            Env e = new Env();
            Iterator<String> it = node.fieldNames();
            while (it.hasNext()) {
                String k = it.next();
                e.vars.put(k, node.get(k).asText(""));
            }
            return e;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read env file: " + path, e);
        }
    }

    public String get(String key) { return vars.get(key); }
    public void set(String key, String value) { vars.put(key, value); }
    public Map<String,String> asMap() { return vars; }
}
