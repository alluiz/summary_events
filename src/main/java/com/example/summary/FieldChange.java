package com.example.summary;

public class FieldChange {
  private final String path;
  private final Object oldValue;
  private final Object newValue;

  public FieldChange(String path, Object oldValue, Object newValue) {
    this.path = path;
    this.oldValue = oldValue;
    this.newValue = newValue;
  }

  public String getPath() {
    return path;
  }

  public Object getOldValue() {
    return oldValue;
  }

  public Object getNewValue() {
    return newValue;
  }
}
