package com.homework.media_management.entities;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Getter
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(length = 128, nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String contents;

    @Column(nullable = false)
    private LocalDate publishDate;

    protected Article() {
    }

    public Article(String title, String contents, User author, LocalDate publishDate) {
        update(title, contents, author, publishDate);
    }

    public void update(String title, String contents, User author, LocalDate publishDate) {
        this.title = title;
        this.contents = contents;
        this.author = author;
        this.publishDate = publishDate;
    }
}
