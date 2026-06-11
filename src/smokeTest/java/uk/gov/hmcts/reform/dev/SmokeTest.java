package uk.gov.hmcts.reform.dev;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static io.restassured.RestAssured.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class SmokeTest {

    @Value("${TEST_URL:http://localhost:4000}")
    private String testUrl;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = testUrl;
        RestAssured.useRelaxedHTTPSValidation();
    }

    @Test
    void shouldReturnWelcomeMessageFromRootEndpoint() {
        Response response = given()
            .contentType(ContentType.JSON)
            .when()
            .get("/")
            .then()
            .extract()
            .response();

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertTrue(response.asString().startsWith("Welcome"));
    }

    @Test
    void shouldReturnTasksEndpointSuccessfully() {
        Response response = given()
            .contentType(ContentType.JSON)
            .when()
            .get("/tasks")
            .then()
            .extract()
            .response();

        Assertions.assertEquals(200, response.statusCode());
    }

    @Test
    void shouldCreateTaskSuccessfully() {
        String requestBody = """
            {
              "title": "Smoke test task",
              "description": "Created by smoke test",
              "dueDateTime": "2026-06-20T10:00:00"
            }
            """;

        Response response = given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
            .post("/tasks")
            .then()
            .extract()
            .response();

        Assertions.assertEquals(201, response.statusCode());
        Assertions.assertEquals("Smoke test task", response.jsonPath().getString("title"));
        Assertions.assertEquals("TODO", response.jsonPath().getString("status"));
    }
}
