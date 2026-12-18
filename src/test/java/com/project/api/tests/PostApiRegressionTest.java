package com.project.api.tests;

import com.project.api.base.BaseTest;
import com.project.api.config.TestConfig;
import com.project.api.models.PostPayload;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("regression")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PostApiRegressionTest extends BaseTest {

    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_ORANGE = "\u001B[38;5;208m";
    private static final String ANSI_PURPLE = "\u001B[35m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_BLUE = "\u001B[34m";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    @Order(1)
    @DisplayName("GET /posts/{id} - Kayıt detayı, status code ve yanıt süresi kontrolü")
    void shouldGetPostByIdSuccessfully() {
        printTestHeader(1, "GET /posts/1 - Kayıt detayını getir");
        printExpectedValue("Aranan kayıt ID'si", "1");
        Response response = given()
            .spec(requestSpec)
            .pathParam("id", 1)
        .when()
            .get("/posts/{id}");

        printResponse(response, 200, Set.of("id", "userId"));
        response.then()
            .spec(defaultResponseSpec)
            .statusCode(200)
            .time(lessThan(TestConfig.maxResponseTimeMs()))
            .body("id", equalTo(1))
            .body("userId", equalTo(1))
            .body("title", not(emptyOrNullString()));
        printTestPassed(1);
    }

    @Test
    @Order(2)
    @DisplayName("POST /posts - JSON request body ile yeni kayıt oluşturma kontrolü")
    void shouldCreateNewPostWithJsonBody() {
        printTestHeader(2, "POST /posts - Yeni kayıt oluştur");
        PostPayload newPost = new PostPayload(
                "Otomatik Regresyon Testi",
                "Rest Assured ve JUnit 5 ile POST istegi dogrulamasi",
                10
        );

        printColoredJson(
                "Gönderilen JSON",
                OBJECT_MAPPER.valueToTree(newPost),
                Set.of("title", "body", "userId"),
                false
        );
        Response response = given()
            .spec(requestSpec)
            .body(newPost)
        .when()
            .post("/posts");

        printResponse(response, 201, Set.of("title", "body", "userId"));
        response.then()
            .spec(defaultResponseSpec)
            .statusCode(201)
            .time(lessThan(TestConfig.maxResponseTimeMs()))
            .body("id", notNullValue())
            .body("title", equalTo(newPost.getTitle()))
            .body("body", equalTo(newPost.getBody()))
            .body("userId", equalTo(newPost.getUserId()));
        printTestPassed(2);
    }

    @Test
    @Order(3)
    @DisplayName("GET /posts/{id} - Olmayan kayıt için 404 negatif regresyon kontrolü")
    void shouldReturn404WhenPostDoesNotExist() {
        printTestHeader(3, "GET /posts/999999 - Olmayan kaydı kontrol et");
        printExpectedValue("Aranan kayıt ID'si", "999999");
        Response response = given()
            .spec(requestSpec)
            .pathParam("id", 999999)
        .when()
            .get("/posts/{id}");

        printResponse(response, 404, Set.of());
        response.then()
            .spec(defaultResponseSpec)
            .statusCode(404)
            .time(lessThan(TestConfig.maxResponseTimeMs()));
        printTestPassed(3);
    }

    private static void printTestHeader(int testNumber, String description) {
        System.out.printf("%n%s=== [TEST %d] %s ===%s%n", ANSI_ORANGE, testNumber, description, ANSI_RESET);
    }

    private static void printTestPassed(int testNumber) {
        System.out.printf("%s[TEST %d] Doğrulama başarılı.%s%n", ANSI_GREEN, testNumber, ANSI_RESET);
    }

    private static void printExpectedValue(String label, String value) {
        System.out.printf("%s%s:%s %s%s%s%n", ANSI_PURPLE, label, ANSI_RESET, ANSI_BLUE, value, ANSI_RESET);
    }

    private static void printResponse(Response response, int expectedStatusCode, Set<String> expectedFields) {
        int actualStatusCode = response.statusCode();
        String statusColor = actualStatusCode >= 400 ? ANSI_RED : ANSI_GREEN;
        System.out.printf(
                "HTTP durum kodu: %s%d%s (beklenen: %s%d%s)%n",
                statusColor,
                actualStatusCode,
                ANSI_RESET,
                ANSI_BLUE,
                expectedStatusCode,
                ANSI_RESET
        );
        System.out.printf(
                "Yanıt süresi: %s%d ms%s (beklenen üst sınır: %s%d ms%s)%n",
                ANSI_BLUE,
                response.time(),
                ANSI_RESET,
                ANSI_BLUE,
                TestConfig.maxResponseTimeMs(),
                ANSI_RESET
        );

        String rawResponse = response.asString();
        if (rawResponse == null || rawResponse.isBlank()) {
            System.out.printf("%sYanıt gövdesi boş.%s%n", statusColor, ANSI_RESET);
            return;
        }

        final JsonNode responseBody;
        try {
            responseBody = OBJECT_MAPPER.readTree(rawResponse);
        } catch (JsonProcessingException exception) {
            System.out.printf(
                    "%sGeçerli JSON değil. Ham yanıt:%s%n%s%n",
                    ANSI_RED,
                    ANSI_RESET,
                    rawResponse
            );
            return;
        }
        if (responseBody == null) {
            System.out.printf("%sYanıt gövdesi boş.%s%n", statusColor, ANSI_RESET);
            return;
        }

        printColoredJson("Dönen JSON", responseBody, expectedFields, actualStatusCode >= 400);
    }

    private static void printColoredJson(
            String label,
            JsonNode json,
            Set<String> expectedFields,
            boolean isErrorResponse
    ) {
        System.out.println(label + ":");
        printJsonNode(json, 0, null, expectedFields, isErrorResponse);
        System.out.println();
    }

    private static void printJsonNode(
            JsonNode node,
            int indentation,
            String fieldName,
            Set<String> expectedFields,
            boolean isErrorResponse
    ) {
        if (node.isObject()) {
            System.out.print("{");
            if (node.size() > 0) {
                System.out.println();
                var fields = node.fields();
                while (fields.hasNext()) {
                    var field = fields.next();
                    System.out.printf(
                            "%s%s%s%s: ",
                            "  ".repeat(indentation + 1),
                            ANSI_PURPLE,
                            OBJECT_MAPPER.valueToTree(field.getKey()),
                            ANSI_RESET
                    );
                    printJsonNode(
                            field.getValue(),
                            indentation + 1,
                            field.getKey(),
                            expectedFields,
                            isErrorResponse
                    );
                    if (fields.hasNext()) {
                        System.out.print(",");
                    }
                    System.out.println();
                }
                System.out.print("  ".repeat(indentation));
            }
            System.out.print("}");
        } else if (node.isArray()) {
            System.out.print("[");
            for (int i = 0; i < node.size(); i++) {
                if (i > 0) {
                    System.out.print(", ");
                }
                printJsonNode(node.get(i), indentation + 1, fieldName, expectedFields, isErrorResponse);
            }
            System.out.print("]");
        } else {
            String valueColor = fieldName != null && expectedFields.contains(fieldName)
                    ? ANSI_BLUE
                    : isErrorResponse ? ANSI_RED : ANSI_GREEN;
            System.out.print(valueColor + node + ANSI_RESET);
        }
    }
}