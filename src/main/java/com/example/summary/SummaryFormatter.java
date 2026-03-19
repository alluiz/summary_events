package com.example.summary;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class SummaryFormatter {
  private static final int MAX_FIELDS = 3;
  private static final int MAX_ITEMS_DISPLAY = 2;
  private final TimeHumanizer timeHumanizer = new TimeHumanizer();
  private final java.util.Map<String, String> aliases;

  public SummaryFormatter() {
    this(java.util.Map.of());
  }

  public SummaryFormatter(java.util.Map<String, String> aliases) {
    this.aliases = aliases == null ? java.util.Map.of() : aliases;
  }

  public String format(ContentDiff diff, Event currentEvent) {
    if (diff == null || !diff.hasChanges()) {
      return "Nenhuma alteracao encontrada.";
    }

    String author = currentEvent != null ? currentEvent.getAuthor() : null;
    if (author == null || author.isBlank()) {
      author = "Autor desconhecido";
    }

    String action = buildAction(diff, author);
    List<String> changeSegments = buildChangeSegments(diff);

    String body = action;
    if (!changeSegments.isEmpty()) {
      List<String> limited = changeSegments;
      String overflowSuffix = "";
      if (changeSegments.size() > MAX_FIELDS) {
        limited = changeSegments.subList(0, MAX_FIELDS);
        int remaining = changeSegments.size() - MAX_FIELDS;
        overflowSuffix = "... e outras " + remaining + " alteracoes";
      }

      body = body + "; " + joinWithSemicolon(limited);
      if (!overflowSuffix.isBlank()) {
        body = body + "; " + overflowSuffix;
      }
    }

    String timeText = currentEvent != null ? timeHumanizer.humanize(currentEvent.getCreatedOn()) : "";
    if (!timeText.isBlank()) {
      if ("agora".equals(timeText)) {
        return body + " - agora";
      }
      return body + " - ha " + timeText;
    }
    return body;
  }

  private String buildAction(ContentDiff diff, String author) {
    if (diff.getEnabledChangedTo() != null) {
      return author + (diff.getEnabledChangedTo() ? " habilitou o recurso" : " desabilitou o recurso");
    }
    return author + " atualizou o recurso";
  }

  private List<String> buildChangeSegments(ContentDiff diff) {
    List<String> segments = new ArrayList<>();
    if (diff.getScopesDiff() != null && diff.getScopesDiff().hasChanges()) {
      segments.addAll(formatListChanges(diff.getScopesDiff(), "escopo", "escopos"));
    }
    if (diff.getGrantTypesDiff() != null && diff.getGrantTypesDiff().hasChanges()) {
      segments.addAll(formatListChanges(diff.getGrantTypesDiff(), "grant type", "grant types"));
    }
    if (diff.getCustomFieldChanges() != null && !diff.getCustomFieldChanges().isEmpty()) {
      for (FieldChange change : diff.getCustomFieldChanges()) {
        segments.add(formatFieldChange(change));
      }
    }
    return segments;
  }

  private List<String> formatListChanges(ListDiff diff, String singular, String plural) {
    List<String> parts = new ArrayList<>();
    if (!diff.getAdded().isEmpty()) {
      parts.add(formatChange("adicionado", "adicionados", diff.getAdded(), singular, plural));
    }
    if (!diff.getRemoved().isEmpty()) {
      parts.add(formatChange("removido", "removidos", diff.getRemoved(), singular, plural));
    }
    return parts;
  }

  private String formatChange(String verbSingular, String verbPlural, List<String> items, String singular, String plural) {
    int count = items.size();
    String noun = count == 1 ? singular : plural;
    String verb = count == 1 ? verbSingular : verbPlural;
    String itemsText = formatItems(items, singular, plural);
    return noun + " " + verb + ": '" + itemsText + "'";
  }

  private String formatFieldChange(FieldChange change) {
    String label = aliases.getOrDefault(change.getPath(), change.getPath());
    Object oldValue = change.getOldValue();
    Object newValue = change.getNewValue();

    if (newValue instanceof Boolean) {
      boolean enabled = (Boolean) newValue;
      String status = enabled ? "habilitado" : "desabilitado";
      return "'" + label + "' foi " + status;
    }

    if (oldValue instanceof Boolean && newValue == null) {
      return "'" + label + "' foi removido";
    }

    if (oldValue == null && newValue != null) {
      return "'" + label + "' foi definido como '" + newValue + "'";
    }

    if (oldValue != null && newValue == null) {
      return "'" + label + "' foi removido";
    }

    return "'" + label + "' foi alterado de '" + oldValue + "' para '" + newValue + "'";
  }

  private String formatItems(List<String> items, String singular, String plural) {
    if (items.size() <= MAX_ITEMS_DISPLAY) {
      return joinWithComma(items);
    }

    List<String> visible = items.subList(0, MAX_ITEMS_DISPLAY);
    int remaining = items.size() - MAX_ITEMS_DISPLAY;
    String noun = remaining == 1 ? singular : plural;
    return joinWithComma(visible) + ", e outro" + (remaining == 1 ? "" : "s") + " " + remaining + " " + noun;
  }

  private String joinWithSemicolon(List<String> parts) {
    if (parts.isEmpty()) {
      return "";
    }
    if (parts.size() == 1) {
      return parts.get(0);
    }
    StringJoiner joiner = new StringJoiner("; ");
    for (String part : parts) {
      joiner.add(part);
    }
    return joiner.toString();
  }

  private String joinWithComma(List<String> items) {
    StringJoiner joiner = new StringJoiner(", ");
    for (String item : items) {
      joiner.add(item);
    }
    return joiner.toString();
  }
}
