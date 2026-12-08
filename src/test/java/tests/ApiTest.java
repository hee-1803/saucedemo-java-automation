package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ApiTest {

    @BeforeClass
    public void setupApi() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Test
    public void testGetPostById() {
        given()
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200) // Kiểm tra HTTP Status 200 OK
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", notNullValue());
    }

    @Test
    public void testCreateNewPost() {
        String requestBody = """
                {
                    "title": "Hoc Java Automation",
                    "body": "Test API bang RestAssured",
                    "userId": 1
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/posts")
                .then()
                .statusCode(201) // Kiểm tra HTTP Status 201 Created
                .body("title", equalTo("Hoc Java Automation"))
                .body("body", equalTo("Test API bang RestAssured"))
                .body("id", notNullValue());
    }
}