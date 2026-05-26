package com.exam.api.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class QuestionImportResultVO {
    private int successCount;
    private int failCount;
    private List<ImportErrorVO> errors = new ArrayList<>();

    public void addSuccess() {
        this.successCount++;
    }

    public void addError(int row, String message) {
        this.failCount++;
        this.errors.add(new ImportErrorVO(row, message));
    }

    @Data
    public static class ImportErrorVO {
        private final int row;
        private final String message;
    }
}
