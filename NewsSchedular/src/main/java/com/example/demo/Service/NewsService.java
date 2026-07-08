package com.example.demo.service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import com.example.demo.entity.Article;
import com.example.demo.repository.ArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class NewsService {

    private final ArticleRepository articleRepository;
    private final RestClient restClient;

    public NewsService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
        this.restClient = RestClient.builder().build();
    }

    @Transactional
    @Retry(name = "newsApiRetry", fallbackMethod = "fallbackTechNews")
    @CircuitBreaker(name = "newsApiCircuitBreaker", fallbackMethod = "fallbackTechNews")
    public int fetchAndSaveTechNews() {
        // Safe, zero-block open endpoint returning dummy post objects
        String providerUrl = "https://dummyjson.com/posts?limit=25";
        int newArticlesSavedCount = 0;

        try {
            // DummyJSON returns a root object, so we map it to a generic Map first
            Map<String, Object> apiResponse = restClient.get()
                    .uri(providerUrl)
                    .retrieve()
                    .body(Map.class);

            if (apiResponse != null && apiResponse.containsKey("posts")) {
                // Extract the list of posts from the root container
                List<Map<String, Object>> externalPosts = (List<Map<String, Object>>) apiResponse.get("posts");

                for (Map<String, Object> rawPost : externalPosts) {
                    // DummyJSON uses IDs instead of URLs, so we construct a dummy URL string for our unique constraint
                    Integer id = (Integer) rawPost.get("id");
                    String articleUrl = "https://dummyjson.com/posts/" + id;

                    String title = (String) rawPost.get("title");
                    String description = (String) rawPost.get("body"); // Maps 'body' to description
                    Integer views =(Integer) rawPost.get("views");

                    // The unique constraint guard using existsByUrl
                    if (!articleRepository.existsByUrl(articleUrl)) {
                        Article newArticle = Article.builder()
                                .title(title)
                                .description(description)
                                .url(articleUrl)
                                .source("DummyJSON API")
                                .publishedAt(LocalDateTime.now())
                                .viewsCount(views)
                                .build();

                        articleRepository.save(newArticle);
                        newArticlesSavedCount++;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error pulling news stream: " + e.getMessage());
            e.printStackTrace();
        }

        return newArticlesSavedCount;
    }


    // 💡 The Fallback method: Runs instantly if the live API crashes after all retries fail
    public int fallbackTechNews(Exception e) {
        System.err.println("🚨 [FALLBACK ACTIVATED] Live API is unavailable: " + e.getMessage());
        // SDE-2 Move: Log a high-priority alert or process a secondary mock/cached source
        return 0;
    }
    public void deleteAllRecords()
    {
        articleRepository.deleteAll();
    }
    public List<Article> getAllSavedArticles() {
        return articleRepository.findAll();
    }
}