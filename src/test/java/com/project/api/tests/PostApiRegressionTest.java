package com.project.api.tests;

import com.project.api.base.BaseTest;
import com.project.api.models.PostPayload;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("regression")
class PostApiRegressionTest extends BaseTest {

    @Test
    @DisplayName("GET /posts/{id} - Kayıt detayı, status code ve yanıt süresi kontrolü")
    void shouldGetPostByIdSuccessfully() {
        given()
            .spec(requestSpec)
            .pathParam("id", 1)
        .when()
            .get("/posts/{id}")
        .then()
            .log().ifValidationFails()
            .spec(defaultResponseSpec)
            .statusCode(200)
            .time(lessThan(2000L))
            .body("id", equalTo(1))
            .body("userId", equalTo(1))
            .body("title", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("POST /posts - JSON request body ile yeni kayıt oluşturma kontrolü")
    void shouldCreateNewPostWithJsonBody() {
        PostPayload newPost = new PostPayload(
                "Otomatik Regresyon Testi",
                "Rest Assured ve JUnit 5 ile POST istegi dogrulamasi",
                10
        );

        given()
            .spec(requestSpec)
            .body(newPost)
        .when()
            .post("/posts")
        .then()
            .log().ifValidationFails()
            .spec(defaultResponseSpec)
            .statusCode(201)
            .time(lessThan(2500L))
            .body("id", notNullValue())
            .body("title", equalTo(newPost.getTitle()))
            .body("body", equalTo(newPost.getBody()))
            .body("userId", equalTo(10));
    }

    @Test
    @DisplayName("GET /posts/{id} - Olmayan kayıt için 404 negatif regresyon kontrolü")
    void shouldReturn404WhenPostDoesNotExist() {
        given()
            .spec(requestSpec)
            .pathParam("id", 999999)
        .when()
            .get("/posts/{id}")
        .then()
            .log().ifValidationFails()
            .statusCode(404)
            .time(lessThan(2000L));
    }
}