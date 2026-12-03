package tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.SelenideElement;
import config.Config;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.open;
import static io.restassured.RestAssured.given;

class DragAndDropTest {

    @BeforeAll
    static void printConfig() {
        Config.print();
    }

    @BeforeEach
    void setUp() {
        Configuration.browser = "chrome";
        Configuration.baseUrl = Config.UI_URL;
        Configuration.browserSize = "1440x900";
        Configuration.timeout = Config.ELEMENT_TIMEOUT;
        deleteAllProducts();
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }

    @Test
    void dragProductToCart() {
        addProductThroughAdmin(Config.PRODUCT_NAME, Config.PRODUCT_PRICE);

        open("/");
        dragToCart(Config.PRODUCT_NAME);

        $("#cart-count").shouldHave(text("1"));

        $("#open-cart-btn").click();
        $("#cart-items").shouldHave(text(Config.PRODUCT_NAME));
        $$("#cart-items .cart-item").shouldHave(size(1));
    }

    @Test
    void removeProductFromCart() {
        addProductThroughAdmin(Config.PRODUCT_NAME, Config.PRODUCT_PRICE);

        open("/");
        dragToCart(Config.PRODUCT_NAME);

        $("#open-cart-btn").click();
        SelenideElement cartItem = $$("#cart-items .cart-item").findBy(text(Config.PRODUCT_NAME));
        cartItem.shouldBe(visible);

        cartItem.find("button[data-action='remove']").click();

        $("#cart-items").shouldNotHave(text(Config.PRODUCT_NAME));
        $$("#cart-items .cart-item").shouldHave(size(0));
        $("#empty-cart").shouldBe(visible);
        $("#cart-count").shouldHave(text("0"));
    }

    // заходим в админку и добовляем товар из конфига
    private void addProductThroughAdmin(String name, String price) {
        open("/login");
        $("#username").setValue(Config.ADMIN_LOGIN);
        $("#password").setValue(Config.ADMIN_PASSWORD);
        $("form.login-form button[type='submit']").click();

        $("#n-name").setValue(name);
        $("#n-price").setValue(price);
        $("#add-btn").click();
        $("div.toast").shouldHave(text("Товар успешно добавлен!"));
    }

    // тащим карточку в кнопку корзины
    private void dragToCart(String productName) {
        SelenideElement card = $$(".product-card").findBy(text(productName));
        card.shouldBe(visible);
        card.dragAndDrop(DragAndDropOptions.to("#open-cart-btn"));
    }

    // чистим товары через апи, что бы имена не повторялись
    private void deleteAllProducts() {
        List<Integer> ids = given()
                .baseUri(Config.API_URL)
                .auth().basic(Config.ADMIN_LOGIN, Config.ADMIN_PASSWORD)
                .get("/goods/list?page=0&size=100")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("goods.id", Integer.class);

        for (Integer id : ids) {
            given()
                    .baseUri(Config.API_URL)
                    .auth().basic(Config.ADMIN_LOGIN, Config.ADMIN_PASSWORD)
                    .delete("/goods/" + id)
                    .then()
                    .statusCode(200);
        }
    }
}
