package com.flashsale.system.common.helper;

import com.opencsv.CSVWriter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.function.Function;

public final class CsvHelper {
    private CsvHelper() {}

    public static <T> ByteArrayInputStream toCsv(List<T> data, String[] headers,
                                                 Function<T, String[]> rowMapper) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(out)) {

            CSVWriter csvWriter = new CSVWriter(writer);
            csvWriter.writeNext(headers);
            data.forEach(item -> csvWriter.writeNext(rowMapper.apply(item)));
            csvWriter.flush();

            return new ByteArrayInputStream(out.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("Failed to export CSV", e);
        }
    }
}
