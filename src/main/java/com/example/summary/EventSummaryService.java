package com.example.summary;

public class EventSummaryService {
  private final ContentDiffer contentDiffer;
  private final SummaryFormatter formatter;

  public EventSummaryService(ContentDiffer contentDiffer, SummaryFormatter formatter) {
    this.contentDiffer = contentDiffer;
    this.formatter = formatter;
  }

  public String summarize(Event previous, Event current) {
    if (previous == null || current == null) {
      return "Eventos invalidos.";
    }

    if (previous.getType() == null || current.getType() == null) {
      return "Eventos sem tipo nao podem ser comparados.";
    }

    if (!previous.getType().equals(current.getType())) {
      return "Tipos diferentes; nao foi possivel comparar.";
    }

    if (previous.getContent() == null || current.getContent() == null) {
      return "Eventos sem conteudo nao podem ser comparados.";
    }

    ContentDiff diff = contentDiffer.diff(previous.getContent(), current.getContent());
    return formatter.format(diff, current);
  }
}
