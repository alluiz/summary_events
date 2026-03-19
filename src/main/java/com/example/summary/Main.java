package com.example.summary;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
  public static void main(String[] args) throws IOException {
    if (args.length < 1) {
      System.out.println("Uso: java -jar summary-events.jar <arquivo> [aliases.json]");
      return;
    }

    ObjectMapper mapper = new ObjectMapper();
    List<Event> events = readEvents(mapper, Path.of(args[0]));
    Map<String, String> aliases = readAliases(mapper, args);

    if (events.size() < 2) {
      System.out.println("Arquivo deve conter pelo menos dois eventos JSON.");
      return;
    }

    EventSummaryService service =
        new EventSummaryService(new ContentDiffer(), new SummaryFormatter(aliases));
    String summary = service.summarize(events.get(0), events.get(1));
    System.out.println(summary);
  }

  private static List<Event> readEvents(ObjectMapper mapper, Path path) throws IOException {
    List<Event> result = new ArrayList<>();
    try (InputStream inputStream = Files.newInputStream(path)) {
      MappingIterator<Event> iterator = mapper.readerFor(Event.class).readValues(inputStream);
      while (iterator.hasNext()) {
        result.add(iterator.next());
      }
    }
    return result;
  }

  private static Map<String, String> readAliases(ObjectMapper mapper, String[] args) throws IOException {
    if (args.length < 2) {
      return Map.of();
    }
    Path aliasPath = Path.of(args[1]);
    if (!Files.exists(aliasPath)) {
      return Map.of();
    }
    try (InputStream inputStream = Files.newInputStream(aliasPath)) {
      return mapper.readValue(inputStream, new TypeReference<Map<String, String>>() {});
    }
  }
}
