package com.example.summary;

public class ContentDiff {
  private final Boolean enabledChangedTo;
  private final ListDiff scopesDiff;
  private final ListDiff grantTypesDiff;
  private final java.util.List<FieldChange> customFieldChanges;

  public ContentDiff(
      Boolean enabledChangedTo,
      ListDiff scopesDiff,
      ListDiff grantTypesDiff,
      java.util.List<FieldChange> customFieldChanges) {
    this.enabledChangedTo = enabledChangedTo;
    this.scopesDiff = scopesDiff;
    this.grantTypesDiff = grantTypesDiff;
    this.customFieldChanges = customFieldChanges;
  }

  public Boolean getEnabledChangedTo() {
    return enabledChangedTo;
  }

  public ListDiff getScopesDiff() {
    return scopesDiff;
  }

  public ListDiff getGrantTypesDiff() {
    return grantTypesDiff;
  }

  public java.util.List<FieldChange> getCustomFieldChanges() {
    return customFieldChanges;
  }

  public boolean hasChanges() {
    return enabledChangedTo != null
        || (scopesDiff != null && scopesDiff.hasChanges())
        || (grantTypesDiff != null && grantTypesDiff.hasChanges())
        || (customFieldChanges != null && !customFieldChanges.isEmpty());
  }
}
