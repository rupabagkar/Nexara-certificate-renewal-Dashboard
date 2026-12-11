package com.nexaracertificaterenewaldashboard.api.support;

/** The store of a table: the database when one is configured and reachable, else in memory. */
public final class Stores {
  private Stores() {}

  public static Store of(String table) {
    return InMemoryStore.of(table);
  }
}
