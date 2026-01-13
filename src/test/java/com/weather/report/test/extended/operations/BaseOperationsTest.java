package com.weather.report.test.extended.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;

import com.weather.report.test.BasePersistenceTest;

public class BaseOperationsTest extends BasePersistenceTest {

  protected static <T> T getSingle(Collection<T> c) {
    assertNotNullOrEmpty(c);
    assertEquals(1, c.size(), "Expected exactly 1 element, but was: " + c.size());
    return c.iterator().next();
  }

  protected static void assertNotNullOrEmpty(Collection<?> c) {
    assertTrue(c != null && !c.isEmpty(), "Expected non-null and non-empty collection, but was: " + describe(c));
  }

  protected static void assertNullOrEmpty(Collection<?> c) {
    assertTrue(c == null || c.isEmpty(), "Expected null or empty collection, but was: " + describe(c));
  }

  private static String describe(Collection<?> c) {
    if (c == null) {
      return "null";
    }
    return "size=" + c.size();
  }

}
