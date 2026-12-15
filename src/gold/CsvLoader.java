package gold;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvParser;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.logging.Logger;

public final class CsvLoader {
    private static final String DATASET_URL =
            "https://raw.githubusercontent.com/datasets/gold-prices/main/data/monthly.csv";

    private static final String LOCAL_PATH = "data/monthly.csv";
    private static final String CACHE_PATH = "data/monthly-cache.csv";
    private static final int TIMEOUT = 5000;
    private static final int MAX_DOWNLOAD_SIZE = 2_000_000;

    private static final Logger LOGGER =
            Logger.getLogger(CsvLoader.class.getName());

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

    private static byte[] download() throws IOException {
        HttpURLConnection connection = (HttpURLConnection)
                URI.create(DATASET_URL).toURL().openConnection();

        try {
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setRequestMethod("GET");

            int status = connection.getResponseCode();

            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP error: " + status);
            }

            try (InputStream input = connection.getInputStream()) {
                byte[] data = input.readNBytes(MAX_DOWNLOAD_SIZE + 1);

                if (data.length > MAX_DOWNLOAD_SIZE) {
                    throw new IOException("Dataset exceeds maximum download size.");
                }

                return data;
            }
        } finally {
            connection.disconnect();
        }
    }

    private static GoldDataset parseDownloaded(byte[] data) throws IOException {
        String content = new String(data, StandardCharsets.UTF_8);

        try (BufferedReader reader = new BufferedReader(new StringReader(content))) {
            return parse(reader);
        }
    }

    public static GoldDataset loadOnline() throws IOException {
        return parseDownloaded(download());
    }

    private static void saveCache(byte[] data) throws IOException {
        Path target = Path.of(CACHE_PATH).toAbsolutePath();

        Files.createDirectories(target.getParent());

        Path temporary = Files.createTempFile(
                target.getParent(), "gold-prices-", ".tmp"
        );

        try {
            Files.write(temporary, data);

            Files.move(
                    temporary,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static boolean isAtLeastAsRecent(GoldDataset first, GoldDataset second) {
        return first.getLatestPrice().getDate()
                .compareTo(second.getLatestPrice().getDate()) >= 0;
    }

    public static GoldDataset loadLatest() throws IOException {
        GoldDataset best = null;
        IOException failure = new IOException("No valid dataset available.");

        for (String path : new String[]{LOCAL_PATH, CACHE_PATH}) {
            if (path.equals(CACHE_PATH) && Files.notExists(Path.of(path))) {
                continue;
            }

            try {
                GoldDataset candidate = load(path);

                if (best == null || isAtLeastAsRecent(candidate, best)) {
                    best = candidate;
                }
            } catch (IOException e) {
                LOGGER.warning("Failed to load " + path + ": " + e.getMessage());
                failure.addSuppressed(e);
            }
        }

        try {
            byte[] data = download();
            GoldDataset online = parseDownloaded(data);

            if (best == null || isAtLeastAsRecent(online, best)) {
                try {
                    saveCache(data);
                } catch (IOException e) {
                    LOGGER.warning("Failed to save cache: " + e.getMessage());
                }

                return online;
            }

            LOGGER.warning("Online dataset is older than the offline dataset.");

        } catch (IOException e) {
            LOGGER.warning("Online loading failed: " + e.getMessage());
            failure.addSuppressed(e);
        }

        if (best != null) {
            LOGGER.info("Using offline dataset.");
            return best;
        }

        throw failure;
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