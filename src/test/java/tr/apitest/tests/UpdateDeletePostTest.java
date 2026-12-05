package tr.apitest.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import tr.apitest.base.BaseApiTest;
import tr.apitest.model.Post;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.equalTo;

@Tag("regression")
@DisplayName("PUT and DELETE /posts/{id}")
class UpdateDeletePostTest extends BaseApiTest {

    @Test
    @DisplayName("PUT /posts/1 replaces the post and returns the new values")
    void updatePost_returnsUpdatedPost() {
        Post update = new Post(1, "Updated title", "Updated body");
        update.setId(1);

        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(update)
        .when()
                .put("/posts/{id}")
        .then()
                .spec(fastJsonResponse)
                .statusCode(200)
                .body("id", equalTo(1))
                .body("title", equalTo("Updated title"))
                .body("body", equalTo("Updated body"));
    }

    @Test
    @DisplayName("DELETE /posts/1 returns 200 and an empty body")
    void deletePost_returnsEmptyBody() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .delete("/posts/{id}")
        .then()
                .spec(fastJsonResponse)
                .statusCode(200)
                .body("$", anEmptyMap());
    }
}
