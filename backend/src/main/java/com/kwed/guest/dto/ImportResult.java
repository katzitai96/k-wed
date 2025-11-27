package com.kwed.guest.dto;

import java.util.List;

public class ImportResult {
    private final int successCount;
    private final List<String> errors;

    public ImportResult(int successCount, List<String> errors) {
        this.successCount = successCount;
        this.errors = errors;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public List<String> getErrors() {
        return errors;
    }
}

