package com.kwed.schema;

public class SchemaContextHolder {
    private static final ThreadLocal<String> schemaContext = new ThreadLocal<>();

    public static void setSchema(String schemaName) {
        schemaContext.set(schemaName);
    }

    public static String getSchema() {
        return schemaContext.get();
    }

    public static void clear() {
        schemaContext.remove();
    }
}

