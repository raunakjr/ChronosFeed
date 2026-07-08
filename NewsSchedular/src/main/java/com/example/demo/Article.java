package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "articles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private Integer viewsCount;
    // unique = true ensures database level duplicate protection
    @Column(nullable = false, unique = true, columnDefinition = "TEXT")
    private String url;

    private String source; // e.g., "Dev.to", "NewsAPI"

    private LocalDateTime publishedAt;

    private LocalDateTime fetchedAt;

    // Automatically assigns the timestamp when we save a record
    @PrePersist
    protected void onCreate() {
        this.fetchedAt = LocalDateTime.now();
    }
}