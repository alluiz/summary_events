package com.example.summary;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;

public class TimeHumanizer {
  public String humanize(String isoUtc) {
    if (isoUtc == null || isoUtc.isBlank()) {
      return "";
    }
    Instant eventTime;
    try {
      eventTime = OffsetDateTime.parse(isoUtc).toInstant();
    } catch (Exception ex) {
      return "";
    }

    Instant now = Instant.now();
    if (eventTime.isAfter(now)) {
      return "agora";
    }

    Duration duration = Duration.between(eventTime, now);
    long seconds = duration.getSeconds();

    if (seconds <= 0) {
      return "agora";
    }

    if (seconds < 60) {
      return formatUnit(seconds, "segundo", "segundos");
    }

    long minutes = seconds / 60;
    if (minutes < 60) {
      return formatUnit(minutes, "minuto", "minutos");
    }

    long hours = minutes / 60;
    if (hours < 24) {
      return formatUnit(hours, "hora", "horas");
    }

    long days = hours / 24;
    if (days < 30) {
      return formatUnit(days, "dia", "dias");
    }

    long months = days / 30;
    if (months < 12) {
      return formatUnit(months, "mes", "meses");
    }

    long years = months / 12;
    return formatUnit(years, "ano", "anos");
  }

  private String formatUnit(long value, String singular, String plural) {
    if (value <= 1) {
      return "1 " + singular;
    }
    return value + " " + plural;
  }
}
