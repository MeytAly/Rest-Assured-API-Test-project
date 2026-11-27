package com.project.api.tests;

import com.project.api.base.BaseTest;
import com.project.api.models.PostPayload;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("regression")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PostApiRegressionTest extends BaseTest {

    @Test
    @Order(1)
    @DisplayName("GET /posts/{id} - Kayıt detayı, status code ve yanıt süresi kontrolü")
    void shouldGetPostByIdSuccessfully() {
        System.out.println("\n=== [TEST 1] GET /posts/1 - Kayıt detayını getir ===");
        given()
            .spec(requestSpec)
            .pathParam("id", 1)
        .when()
            .get("/posts/{id}")
        .then()
            .log().status().log().body()
            .spec(defaultResponseSpec)
            .statusCode(200)
            .time(lessThan(2000L))
            .body("id", equalTo(1))
            .body("userId", equalTo(1))
            .body("title", not(emptyOrNullString()));
    }

    @Test
    @Order(2)
    @DisplayName("POST /posts - JSON request body ile yeni kayıt oluşturma kontrolü")
    void shouldCreateNewPostWithJsonBody() {
        System.out.println("\n=== [TEST 2] POST /posts - Yeni kayıt oluştur ===");
        PostPayload newPost = new PostPayload(
                "Otomatik Regresyon Testi",
                "Rest Assured ve JUnit 5 ile POST istegi dogrulamasi",
                10
        );

        given()
            .spec(requestSpec)
            .body(newPost)
            .log().body()
        .when()
            .post("/posts")
        .then()
            .log().status().log().body()
            .spec(defaultResponseSpec)
            .statusCode(201)
            .time(lessThan(2500L))
            .body("id", notNullValue())
            .body("title", equalTo(newPost.getTitle()))
            .body("body", equalTo(newPost.getBody()))
            .body("userId", equalTo(10));
    }

    @Test
    @Order(3)
    @DisplayName("GET /posts/{id} - Olmayan kayıt için 404 negatif regresyon kontrolü")
    void shouldReturn404WhenPostDoesNotExist() {
        System.out.println("\n=== [TEST 3] GET /posts/999999 - Olmayan kaydı kontrol et ===");
        given()
            .spec(requestSpec)
            .pathParam("id", 999999)
        .when()
            .get("/posts/{id}")
        .then()
            .log().status().log().body()
            .statusCode(404)
            .time(lessThan(2000L));
    }
}