package tr.apitest.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tr.apitest.base.BaseApiTest;
import tr.apitest.data.PostTestData;
import tr.apitest.model.Post;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("regression")
@DisplayName("POST /posts")
class CreatePostTest extends BaseApiTest {

    @Test
    @Tag("smoke")
    @DisplayName("POST /posts with a JSON body returns 201 and the created post")
    void createPost_returnsCreatedPost() {
        Post newPost = PostTestData.newPost();

        given()
                .spec(requestSpec)
                .body(newPost)                          // request body: Post object -> JSON
        .when()
                .post("/posts")
        .then()
                .spec(fastJsonResponse)                 // JSON + response time limit
                .statusCode(201)                        // 201 Created
                .body("id", equalTo(PostTestData.NEW_POST_ID))
                .body("userId", equalTo(newPost.getUserId()))
                .body("title", equalTo(newPost.getTitle()))
                .body("body", equalTo(newPost.getBody()));
    }

    @Test
    @DisplayName("POST /posts with a raw JSON string body returns the same values")
    void createPost_withRawJsonString() {
        String json = """
                {
                  "userId": 7,
                  "title": "Raw JSON request",
                  "body": "Request body written as a Java text block"
                }
                """;

        given()
                .spec(requestSpec)
                .body(json)
        .when()
                .post("/posts")
        .then()
                .spec(fastJsonResponse)
                .statusCode(201)
                .body("userId", equalTo(7))
                .body("title", equalTo("Raw JSON request"));
    }

    @ParameterizedTest(name = "[{index}] user {0} creates \"{1}\"")
    @CsvSource({
            "1,  First post,              Hello from user one",
            "5,  Türkçe karakterler,      Çalışma ağı şifresi güçlü olmalı",
            "10, Special chars !?&%,      Body with \"quotes\" and symbols #@"
    })
    @DisplayName("POST /posts echoes different users, titles and characters correctly")
    void createPost_echoesRequestData(int userId, String title, String body) {
        Post request = PostTestData.newPost(userId, title, body);

        Post created = given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post("/posts")
        .then()
                .spec(fastJsonResponse)
                .statusCode(201)
                .extract()
                .as(Post.class);

        assertAll("created post",
                () -> assertEquals(PostTestData.NEW_POST_ID, created.getId()),
                () -> assertEquals(request.getUserId(), created.getUserId()),
                () -> assertEquals(request.getTitle(), created.getTitle()),
                () -> assertEquals(request.getBody(), created.getBody()));
    }
}
