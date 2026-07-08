package com.example.demo.Schedular;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import com.example.demo.entity.Article;
import com.example.demo.service.NewsService;
import com.example.demo.service.EmailService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class NewsScheduler {

    private final NewsService newsService;
    private final EmailService emailService; // 💡 Inject your EmailService

    // Spring Boot automatically handles constructor injection for both services here
    public NewsScheduler(NewsService newsService, EmailService emailService) {
        this.newsService = newsService;
        this.emailService = emailService;
    }

    /**
     * ⏰ THE AUTOMATED MORNING PIPELINE (Runs at exactly 8:00 AM every single day)
     */
    @Scheduled(cron = "0 0 8 * * *")
    @SchedulerLock(
            name = "NewsDailyPipelineLock",
            lockAtMostFor = "10m", // Prevent lock hanging if instance dies mid-execution
            lockAtLeastFor = "1m"  // Prevent other instances from firing if clocks are slightly out of sync
    )
    public void fetchAndEmailNewsDaily() {
        System.out.println("⏰ [CRON START] Triggering automated morning news pipeline at: " + LocalDateTime.now());

        // 1. Trigger the scraper to fetch, validate duplicates, and save fresh data to PostgreSQL
        int newSavedCount = newsService.fetchAndSaveTechNews();
        System.out.println("⏰ [CRON DATABASE UPDATE] Scraping complete. Added " + newSavedCount + " fresh articles.");

        // 2. Query all current stored articles to compile our morning digest body
        List<Article> currentArticles = newsService.getAllSavedArticles();

        // 3. Dispatch the real HTML summary straight to your actual Gmail inbox
        // ⚠️ SWAP THIS with your real active Gmail address!
        emailService.sendDailyDigest("raunakmishra1235@gmail.com", currentArticles);

        System.out.println("⏰ [CRON END] Automated pipeline successfully finished execution.");
    }

    /**
     * 🛠️ DEVELOPMENT ONLY LOOP (Fires every 2 minutes for testing)
     * Feel free to comment this whole method out once you verify your console logs!

    @Scheduled(fixedRate = 120000)
    public void testPipelineAutomation() {
        System.out.println("🔄 [TEST CRON] Heartbeat: Executing full pipeline loop check...");

        int count = newsService.fetchAndSaveTechNews();
        List<Article> articles = newsService.getAllSavedArticles();

        // ⚠️ SWAP THIS with your real active Gmail address to test immediately!
        emailService.sendDailyDigest("raunakmishra1235@gmail.com", articles);

        System.out.println("🔄 [TEST CRON] Execution complete. New items: " + count);
    }
     */
}