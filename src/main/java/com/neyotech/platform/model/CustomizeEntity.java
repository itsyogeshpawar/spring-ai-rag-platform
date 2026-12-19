package com.neyotech.platform.model;

public class CustomizeEntity {
    
    private String title;
    private String content;
    private String author;
    private String createdYearDate;
    private String facts;

    public CustomizeEntity(String title, String content, String author, String createdYearDate, String facts) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.createdYearDate = createdYearDate;
        this.facts = facts;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCreatedYearDate() {
        return createdYearDate;
    }

    public void setCreatedYearDate(String createdYearDate) {
        this.createdYearDate = createdYearDate;
    }

    public String getFacts() {
        return facts;
    }

    public void setFacts(String facts) {
        this.facts = facts;
    }

    // Getters and setters

}
