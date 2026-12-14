package gold;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvParser;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvLoader {
    private CsvLoader() {
    }

    public static GoldDataset load(String path) throws IOException {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Invalid file path.");
        }

        try (BufferedReader reader = Files.newBufferedReader(Path.of(path))) {
            return parse(reader);
        }
    }

    private static GoldDataset parse(BufferedReader reader) throws IOException {
        CsvMapper mapper = new CsvMapper();

        mapper.enable(CsvParser.Feature.FAIL_ON_MISSING_COLUMNS);
        mapper.enable(CsvParser.Feature.SKIP_EMPTY_LINES);
        mapper.enable(CsvParser.Feature.TRIM_SPACES);

        CsvSchema schema = CsvSchema.builder()
                .addColumn("Date")
                .addColumn("Price")
                .build()
                .withHeader()
                .withStrictHeaders(true);

        try (MappingIterator<GoldPrice> iterator = mapper.readerFor(GoldPrice.class)
                .with(schema)
                .readValues(reader)) {

            List<GoldPrice> prices = iterator.readAll();

            return new GoldDataset(prices.toArray(new GoldPrice[0]));

        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid dataset: " + e.getMessage(), e);
        }
    }
}