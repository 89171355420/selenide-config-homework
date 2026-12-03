package config;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream stream = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            PROPS.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException("не смог прочитать config.properties", e);
        }
    }

    public static final String UI_URL = PROPS.getProperty("ui.url");
    public static final String API_URL = PROPS.getProperty("api.url");
    public static final long ELEMENT_TIMEOUT = Long.parseLong(PROPS.getProperty("element.timeout"));
    public static final boolean LOGGING_ENABLED = Boolean.parseBoolean(PROPS.getProperty("logging.enabled"));
    public static final String ADMIN_LOGIN = PROPS.getProperty("admin.login");
    public static final String ADMIN_PASSWORD = PROPS.getProperty("admin.password");
    public static final String PRODUCT_NAME = PROPS.getProperty("product.name");
    public static final String PRODUCT_PRICE = PROPS.getProperty("product.price");

    public static void print() {
        System.out.println("===== Параметры конфигурации =====");
        System.out.println("URL стенда: " + UI_URL);
        System.out.println("URL API: " + API_URL);
        System.out.println("Таймаут поиска элементов: " + ELEMENT_TIMEOUT + " мс");
        System.out.println("Режим логирования: " + LOGGING_ENABLED);
        System.out.println("Стартовый товар: " + PRODUCT_NAME + " (цена " + PRODUCT_PRICE + ")");
        System.out.println("=================================");
    }
}
