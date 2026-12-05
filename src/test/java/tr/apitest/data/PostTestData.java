package tr.apitest.data;

import tr.apitest.model.Post;

/**
 * Central place for test data, so test methods only describe behaviour.
 */
public final class PostTestData {

    /** JSONPlaceholder always contains exactly 100 posts. */
    public static final int TOTAL_POSTS = 100;

    /** The id the fake API assigns to every newly created post. */
    public static final int NEW_POST_ID = TOTAL_POSTS + 1;

    private PostTestData() {
    }

    public static Post newPost() {
        return new Post(1, "Rest Assured regression test", "This post was created by an automated API test.");
    }

    public static Post newPost(int userId, String title, String body) {
        return new Post(userId, title, body);
    }
}
