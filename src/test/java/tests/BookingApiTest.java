package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class BookingApiTest {

    private String token;
    private int bookingId;

    @BeforeClass
    public void setupApi() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test
    public void testCreateAuthToken() {
        String authPayload = """
                {
                    "username": "admin",
                    "password": "password123"
                }
                """;

        token = given()
                .contentType(ContentType.JSON)
                .body(authPayload)
                .when()
                .post("/auth")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract().path("token"); // Trích xuất token lưu lại dùng cho các API sau
    }

    @Test
    public void testCreateBooking() {
        String bookingPayload = """
                {
                    "firstname": "Huy",
                    "lastname": "Ho",
                    "totalprice": 150,
                    "depositpaid": true,
                    "bookingdates": {
                        "checkin": "2026-12-10",
                        "checkout": "2026-12-15"
                    },
                    "additionalneeds": "Breakfast"
                }
                """;

        bookingId = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(bookingPayload)
                .when()
                .post("/booking") // Lưu ý: Restful-Booker trả về 200 cho POST /booking
                .then()
                .statusCode(200)
                .body("bookingid", notNullValue())
                .body("booking.firstname", equalTo("Huy"))
                .body("booking.totalprice", equalTo(150))
                .extract().path("bookingid"); // Trích xuất bookingid để sửa/xóa ở bước sau
    }

    @Test(dependsOnMethods = {"testCreateAuthToken", "testCreateBooking"})
    public void testUpdateBooking() {
        String updatedPayload = """
                {
                    "firstname": "Huy",
                    "lastname": "Ho",
                    "totalprice": 250,
                    "depositpaid": true,
                    "bookingdates": {
                        "checkin": "2026-12-10",
                        "checkout": "2026-12-18"
                    },
                    "additionalneeds": "Late Checkout"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Cookie", "token=" + token) // Truyền token vào Header để xác thực quyền sửa
                .body(updatedPayload)
                .when()
                .put("/booking/" + bookingId) // Truyền bookingId lấy từ bước tạo đơn
                .then()
                .statusCode(200)
                .body("totalprice", equalTo(250))
                .body("additionalneeds", equalTo("Late Checkout"));
    }

    @Test(dependsOnMethods = {"testUpdateBooking"})
    public void testDeleteBooking() {
        // 1. Gọi DELETE kèm token để xóa đơn
        given()
                .contentType(ContentType.JSON)
                .header("Cookie", "token=" + token)
                .when()
                .delete("/booking/" + bookingId)
                .then()
                .statusCode(201); // Restful-Booker quy định mã trả về của DELETE là 201

        // 2. Gọi lại GET để kiểm chứng dữ liệu thực sự không còn tồn tại (404)
        given()
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(404);
    }
}