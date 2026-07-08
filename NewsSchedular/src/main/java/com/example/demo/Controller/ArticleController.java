package com.example.demo.controller;

import com.example.demo.entity.Article;
import com.example.demo.service.NewsService;
import org.springframework.web.bind.annotation.*;
import com.example.demo.service.EmailService;
import java.util.List;

@RestController
@RequestMapping("/api/news")
public class ArticleController {

    private final NewsService newsService;
    private final EmailService emailService;

    public ArticleController(NewsService newsService, EmailService emailService) {
        this.newsService = newsService;
        this.emailService = emailService;
    }

    // 1. Hit this endpoint to manually trigger the API news fetch & duplicate filtering
    // we can remove this since we added same thing in news schedular
    @GetMapping("/fetch")
    public String triggerNewsFetch() {
        int savedCount = newsService.fetchAndSaveTechNews();
        List<Article> freshArticles = newsService.getAllSavedArticles();
        emailService.sendDailyDigest("pk2362002@gmail.com", freshArticles);
        return "Fetch complete! Discovered and saved " + savedCount + " brand new tech articles to your PostgreSQL database.";
    }

    // 2. Hit this endpoint to view everything currently stored in your DB
    @GetMapping("/all")
    public List<Article> viewStoredArticles() {
        return newsService.getAllSavedArticles();
    }

    @GetMapping("/deleteAll")
    public void DeleteAllRecords(){
        newsService.deleteAllRecords();
    }
}