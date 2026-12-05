package tr.apitest.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;
import tr.apitest.config.TestConfig;
import tr.apitest.data.PostTestData;

import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

/**
 * Shared setup for all API tests.
 * <ul>
 *   <li>{@link #requestSpec}: base URL, JSON content type and headers used by every request</li>
 *   <li>{@link #fastJsonResponse}: checks that every response is JSON and arrives within the time limit</li>
 * </ul>
 * Keeping these in one place means a new environment or a new time limit is a one-line change.
 */
public abstract class BaseApiTest {

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification fastJsonResponse;

    @BeforeAll
    static void setUpSpecifications() {
        // Print request and response only when a test fails: clean output, full detail on errors
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUrl())
                // send JSON as UTF-8 so non-English characters (ç, ğ, ş ...) arrive unchanged
                .setConfig(RestAssuredConfig.config().encoderConfig(
                        EncoderConfig.encoderConfig().defaultCharsetForContentType("UTF-8", ContentType.JSON)))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();

        fastJsonResponse = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(TestConfig.maxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .build();

        warmUpOnce();
    }

    private static boolean warmedUp = false;

    /**
     * The very first request of a JVM also pays for class loading, the TLS handshake and
     * JSON mapper start-up. One untimed GET and POST before the tests make the response-time
     * checks measure the service itself instead of this one-off start-up cost.
     */
    private static synchronized void warmUpOnce() {
        if (warmedUp) {
            return;
        }
        given().spec(requestSpec).get("/posts/1");
        given().spec(requestSpec).body(PostTestData.newPost()).post("/posts");
        warmedUp = true;
    }
}
