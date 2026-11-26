package com.project.api.base;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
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
    protected static final long MAX_RESPONSE_TIME_MS = 2000L;

    @BeforeAll
    static void setupSpecifications() {
        Locale.setDefault(Locale.ENGLISH);

        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://jsonplaceholder.typicode.com")
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.URI)
                .build();

        defaultResponseSpec = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(MAX_RESPONSE_TIME_MS))
                .build();
    }
}