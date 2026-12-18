package com.project.api.base;

import com.project.api.config.TestConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;

import java.util.Locale;

import static org.hamcrest.Matchers.lessThan;

public abstract class BaseTest {

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification defaultResponseSpec;

    @BeforeAll
    static void setupSpecifications() {
        Locale.setDefault(Locale.ENGLISH);

        RestAssuredConfig restAssuredConfig = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", TestConfig.connectionTimeoutMs())
                        .setParam("http.socket.timeout", TestConfig.socketTimeoutMs()));

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUri())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.URI)
                .setConfig(restAssuredConfig)
                .build();

        defaultResponseSpec = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(TestConfig.maxResponseTimeMs()))
                .build();
    }
}