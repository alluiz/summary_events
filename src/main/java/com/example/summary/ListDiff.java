package com.example.summary;

import java.util.List;

public class ListDiff {
  private final List<String> added;
  private final List<String> removed;

  public ListDiff(List<String> added, List<String> removed) {
    this.added = added;
    this.removed = removed;
  }

  public List<String> getAdded() {
    return added;
  }

  public List<String> getRemoved() {
    return removed;
  }

  public boolean hasChanges() {
    return !added.isEmpty() || !removed.isEmpty();
  }
}
