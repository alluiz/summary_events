package com.example.summary;

public class Event {
  private String eventId;
  private String type;
  private String author;
  private String createdOn;
  private Content content;

  public String getEventId() {
    return eventId;
  }

  public void setEventId(String eventId) {
    this.eventId = eventId;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public String getCreatedOn() {
    return createdOn;
  }

  @com.fasterxml.jackson.annotation.JsonProperty("created_on")
  public void setCreatedOn(String createdOn) {
    this.createdOn = createdOn;
  }

  public Content getContent() {
    return content;
  }

  public void setContent(Content content) {
    this.content = content;
  }
}
