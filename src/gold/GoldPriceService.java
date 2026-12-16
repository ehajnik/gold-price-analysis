package gold;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.logging.Logger;

public final class GoldPriceService {
    private static final String API_URL = "https://api.gold-api.com/price/XAU";

    private static final int TIMEOUT = 5000;
    private static final Duration MAX_QUOTE_AGE = Duration.ofDays(4);

    private static final Logger LOGGER = Logger.getLogger(GoldPriceService.class.getName());

    private GoldPriceService() {
    }

    public static final class Quote {
        private final double price;
        private final String date;
        private final boolean marketQuote;

        private Quote(double price, String date, boolean marketQuote) {
            this.price = price;
            this.date = date;
            this.marketQuote = marketQuote;
        }

        public double getPrice() {
            return price;
        }

        public String getDate() {
            return date;
        }

        public boolean isMarketQuote() {
            return marketQuote;
        }
    }

    public static Quote fetchCurrentQuote() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(API_URL).toURL().openConnection();

        try {
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();

            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP error: " + status);
            }

            try (InputStream input = connection.getInputStream()) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode response = mapper.readTree(input);

                if (response == null || !response.isObject()) {
                    throw new IOException("Invalid API response.");
                }

                if (!"XAU".equals(response.path("symbol").asText())) {
                    throw new IOException("Unexpected asset symbol.");
                }

                if (response.has("currency") && !"USD".equals(response.path("currency").asText())) {
                    throw new IOException("Unexpected currency.");
                }

                JsonNode priceNode = response.path("price");

                if (!priceNode.isNumber()) {
                    throw new IOException("Missing or invalid gold price.");
                }

                double price = priceNode.asDouble();

                if (!InputValidator.isValidAmount(price)) {
                    throw new IOException("Invalid gold price: " + price);
                }

                String date = response.path("updatedAt").asText();
                Instant updatedAt;

                try {
                    updatedAt = Instant.parse(date);
                } catch (DateTimeParseException e) {
                    throw new IOException("Invalid price timestamp.", e);
                }

                Instant now = Instant.now();

                if (updatedAt.isAfter(now.plusSeconds(300))) {
                    throw new IOException("Price timestamp is in the future.");
                }

                if (updatedAt.isBefore(now.minus(MAX_QUOTE_AGE))) {
                    throw new IOException("Market quote is outdated.");
                }

                return new Quote(price, date, true);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static Quote getHistoricalQuote(GoldDataset dataset) {
        GoldPrice latest = dataset.getLatestPrice();

        return new Quote(latest.getPrice(), latest.getDate(), false);
    }

    public static Quote getLatestQuote(GoldDataset dataset) {
        return getLatestQuote(dataset, true);
    }

    public static Quote getLatestQuote(GoldDataset dataset, boolean useMarketPrice) {
        if (dataset == null) {
            throw new IllegalArgumentException("Dataset cannot be null.");
        }

        if (!useMarketPrice) {
            return getHistoricalQuote(dataset);
        }

        try {
            return fetchCurrentQuote();
        } catch (IOException e) {
            LOGGER.warning("Market price retrieval failed: " + e.getMessage());
            LOGGER.info("Using latest historical gold price.");

            return getHistoricalQuote(dataset);
        }
    }
}