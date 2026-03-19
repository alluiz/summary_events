package com.example.summary;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ContentDiffer {
  public ContentDiff diff(Content previous, Content current) {
    Boolean enabledChangedTo = null;
    if (previous.isEnabled() != current.isEnabled()) {
      enabledChangedTo = current.isEnabled();
    }

    ListDiff scopesDiff = diffScopes(previous.getScopes(), current.getScopes());
    ListDiff grantTypesDiff = diffList(previous.getGrantTypes(), current.getGrantTypes());
    List<FieldChange> customFieldChanges =
        diffCustomFields(previous.getCustomFields(), current.getCustomFields(), "custom_fields");

    return new ContentDiff(enabledChangedTo, scopesDiff, grantTypesDiff, customFieldChanges);
  }

  private ListDiff diffScopes(String previousScopes, String currentScopes) {
    List<String> previous = splitScopes(previousScopes);
    List<String> current = splitScopes(currentScopes);
    return diffList(previous, current);
  }

  private List<String> splitScopes(String scopes) {
    if (scopes == null || scopes.trim().isEmpty()) {
      return List.of();
    }
    String[] parts = scopes.trim().split("\\s+");
    List<String> result = new ArrayList<>();
    for (String part : parts) {
      if (!part.isBlank()) {
        result.add(part);
      }
    }
    return result;
  }

  private ListDiff diffList(List<String> previous, List<String> current) {
    List<String> safePrevious = previous == null ? List.of() : previous;
    List<String> safeCurrent = current == null ? List.of() : current;

    Set<String> previousSet = new LinkedHashSet<>(safePrevious);
    Set<String> currentSet = new LinkedHashSet<>(safeCurrent);

    List<String> added = new ArrayList<>();
    for (String item : safeCurrent) {
      if (!previousSet.contains(item) && !added.contains(item)) {
        added.add(item);
      }
    }

    List<String> removed = new ArrayList<>();
    for (String item : safePrevious) {
      if (!currentSet.contains(item) && !removed.contains(item)) {
        removed.add(item);
      }
    }

    return new ListDiff(added, removed);
  }

  private List<FieldChange> diffCustomFields(
      Map<String, Object> previous,
      Map<String, Object> current,
      String prefix) {
    List<FieldChange> changes = new ArrayList<>();
    Map<String, Object> safePrevious = previous == null ? Map.of() : previous;
    Map<String, Object> safeCurrent = current == null ? Map.of() : current;

    Set<String> keys = new LinkedHashSet<>();
    keys.addAll(safePrevious.keySet());
    keys.addAll(safeCurrent.keySet());

    for (String key : keys) {
      String path = prefix + "." + key;
      Object prevValue = safePrevious.get(key);
      Object currValue = safeCurrent.get(key);

      if (prevValue instanceof Map || currValue instanceof Map) {
        Map<String, Object> prevMap = prevValue instanceof Map ? castMap(prevValue) : Map.of();
        Map<String, Object> currMap = currValue instanceof Map ? castMap(currValue) : Map.of();
        changes.addAll(diffCustomFields(prevMap, currMap, path));
        continue;
      }

      if (isComparableScalar(prevValue) || isComparableScalar(currValue)) {
        if (!valuesEqual(prevValue, currValue)) {
          changes.add(new FieldChange(path, prevValue, currValue));
        }
      }
    }

    return changes;
  }

  private boolean isComparableScalar(Object value) {
    return value instanceof String || value instanceof Number || value instanceof Boolean;
  }

  private boolean valuesEqual(Object left, Object right) {
    if (left == null && right == null) {
      return true;
    }
    if (left == null || right == null) {
      return false;
    }
    return left.equals(right);
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> castMap(Object value) {
    return (Map<String, Object>) value;
  }
}
