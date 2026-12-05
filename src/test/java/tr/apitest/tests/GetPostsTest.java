package tr.apitest.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tr.apitest.base.BaseApiTest;
import tr.apitest.data.PostTestData;
import tr.apitest.model.Post;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Tag("regression")
@DisplayName("GET /posts")
class GetPostsTest extends BaseApiTest {

    private static final String FIRST_POST_TITLE =
            "sunt aut facere repellat provident occaecati excepturi optio reprehenderit";

    @Test
    @Tag("smoke")
    @DisplayName("GET /posts/1 returns 200, the expected post and answers in time")
    void getSinglePost_returnsExpectedPost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(fastJsonResponse)                 // JSON + response time limit
                .statusCode(200)                        // status code check
                .body("id", equalTo(1))                 // response body checks
                .body("userId", equalTo(1))
                .body("title", equalTo(FIRST_POST_TITLE))
                .body("body", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("GET /posts returns all 100 posts, each with an id")
    void getAllPosts_returnsFullList() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts")
        .then()
                .spec(fastJsonResponse)
                .statusCode(200)
                .body("$", hasSize(PostTestData.TOTAL_POSTS))
                .body("id", everyItem(notNullValue()));
    }

    @ParameterizedTest(name = "GET /posts/{0} returns the post with id {0}")
    @ValueSource(ints = {1, 50, 100})
    @DisplayName("GET /posts/{id} works for the first, a middle and the last post")
    void getPostById_returnsMatchingId(int id) {
        given()
                .spec(requestSpec)
                .pathParam("id", id)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(fastJsonResponse)
                .statusCode(200)
                .body("id", equalTo(id));
    }

    @Test
    @DisplayName("GET /posts?userId=1 returns only the 10 posts of user 1")
    void getPostsByUser_filtersByQueryParameter() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 1)
        .when()
                .get("/posts")
        .then()
                .spec(fastJsonResponse)
                .statusCode(200)
                .body("$", hasSize(10))
                .body("userId", everyItem(equalTo(1)));
    }

    @Test
    @DisplayName("GET /posts/1 matches the Post JSON schema")
    void getSinglePost_matchesJsonSchema() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts/1")
        .then()
                .spec(fastJsonResponse)
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("GET /posts/1 can be mapped to a Post object")
    void getSinglePost_deserializesToModel() {
        Post post = given()
                .spec(requestSpec)
        .when()
                .get("/posts/1")
        .then()
                .spec(fastJsonResponse)
                .statusCode(200)
                .extract()
                .as(Post.class);

        assertAll("post fields",
                () -> assertEquals(1, post.getId()),
                () -> assertEquals(1, post.getUserId()),
                () -> assertEquals(FIRST_POST_TITLE, post.getTitle()),
                () -> assertFalse(post.getBody().isBlank()));
    }

    @Test
    @DisplayName("GET /posts/9999 returns 404 for a post that does not exist")
    void getMissingPost_returns404() {
        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(fastJsonResponse)
                .statusCode(404);
    }
}
