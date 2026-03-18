package com.restAssured.basics;

import com.restAssured.base.BaseTest;
import com.restAssured.pojo.User;
import com.restAssured.pojo.UserResponse;
import com.restAssured.specs.RequestSpecFactory;
import com.restAssured.specs.ResponseSpecFactory;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import java.lang.*;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;

public class GetUsersTest extends BaseTest {

    @Test
    public void getUsersList() {

        Response response =
                RestAssured
                        .given()
                            .spec(RequestSpecFactory.getRequestSpec())
                        .when()
                            .get("/users");
        response.then()
                .log().all()
                .spec(ResponseSpecFactory.getCommonResponseSpec())

                //Status and performance are covered in getCommonResponseSpec()

               /*
               // Status & basic checks
                .statusCode(200)
                .contentType("application/json")
                // Performance
                .time(lessThan(3000L))
                */

                // Header validation
                .header("Content-Type", containsString("application/json"))

                // Body validations (JSON Path)
                .body("users", notNullValue())
                .body("users.size()", greaterThan(0))
                .body("users[0].id", notNullValue())
                .body("users[0].firstName", notNullValue())

                // Top-level fields
                .body("total", greaterThan(0))
                .body("limit", equalTo(30));

/*
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Body:");
        System.out.println(response.getBody().asString());

 */
    }

    @Test
    public void getUsersListAndExtractUserId() {

        Response response =
                given()
                        .spec(RequestSpecFactory.getRequestSpec())
                        .when()
                        .get("/users");

        int userId =
                response.then()
                        .spec(ResponseSpecFactory.getCommonResponseSpec())
                        .body("users.size()", greaterThan(0))
                        .extract()
                        .path("users[0].id");

        System.out.println("Extracted User ID: " + userId);

        // Second API call using extracted ID
        given()
                .spec(RequestSpecFactory.getRequestSpec())
                .when()
                .get("/users/{id}", userId)
                .then()
                .spec(ResponseSpecFactory.getCommonResponseSpec())
                .body("id", equalTo(userId))
                .body("firstName", notNullValue());
    }

    @Test
    public void getUsersResponseAsString() {

        String responseBody =
                given()
                        .spec(RequestSpecFactory.getRequestSpec())
                        .when()
                        .get("/users")
                        .then()
                        .spec(ResponseSpecFactory.getCommonResponseSpec())
                        .extract()
                        .asString();

        System.out.println("Response as String:");
        System.out.println(responseBody);
    }

    @Test
    public void getUsersResponseAsMap() {

        Map<String, Object> responseMap =
                given()
                        .spec(RequestSpecFactory.getRequestSpec())
                        .when()
                        .get("/users")
                        .then()
                        .spec(ResponseSpecFactory.getCommonResponseSpec())
                        .extract()
                        .as(Map.class);

        // Print full map
        System.out.println("Response Map:");
        System.out.println(responseMap);

        // Access top-level fields
        int total = (int) responseMap.get("total");
        int limit = (int) responseMap.get("limit");

        System.out.println("Total Users: " + total);
        System.out.println("Limit: " + limit);
    }

    @Test
    public void getUsersUsingJsonPath() {

        Response response =
                given()
                        .spec(RequestSpecFactory.getRequestSpec())
                        .when()
                        .get("/users")
                        .then()
                        .spec(ResponseSpecFactory.getCommonResponseSpec())
                        .extract()
                        .response();

        JsonPath jsonPath = response.jsonPath();

        // Extract top-level fields
        int total = jsonPath.getInt("total");
        int limit = jsonPath.getInt("limit");

        System.out.println("Total: " + total);
        System.out.println("Limit: " + limit);

        // Extract first user details
        int firstUserId = jsonPath.getInt("users[0].id");
        String firstUserFirstName = jsonPath.getString("users[0].firstName");

        System.out.println("First User ID: " + firstUserId);
        System.out.println("First User First Name: " + firstUserFirstName);

        List<Integer> userIds = jsonPath.getList("users.id");
        List<String> firstNames = jsonPath.getList("users.firstName");

        System.out.println("User IDs: " + userIds);
        System.out.println("First Names: " + firstNames);

        List<String> usersAbove30 =
                jsonPath.getList("users.findAll { it.age > 30 }.firstName");

        System.out.println("Users above 30: " + usersAbove30);

    }


    @Test
    public void userResponseAsPojo(){

        UserResponse userResponse =
                given()
                        .spec(RequestSpecFactory.getRequestSpec())
                .when()
                        .get("/users")
                .then()
                        .spec(ResponseSpecFactory.getCommonResponseSpec())
                        .extract()
                        .as(UserResponse.class);

        System.out.println("Total user : "+userResponse.getUsers().size());
        System.out.println("Total : "+userResponse.getTotal());
        System.out.println("Limit : "+userResponse.getLimit());

        //validating first user
        User user = userResponse.getUsers().get(0);
        System.out.println("Id : "+user.getId());
        System.out.println("Email : "+user.getEmail());
        System.out.println("Firstname : "+user.getFirstname());
        System.out.println("Lastname : "+user.getLastName());
        System.out.println("Age : "+user.getAge());
    }

}
