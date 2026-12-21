package net.minidev.json.test.strict;

import net.minidev.json.JSONValue;
import net.minidev.json.parser.ParseException;
import net.minidev.json.test.MustThrows;
import org.junit.jupiter.api.Test;

public class TestMissingComma {
  @Test
  public void testMissingCommaString() throws Exception {
    String s = "[\"a\" \"b\"]";
    MustThrows.testStrictInvalidJson(s, ParseException.ERROR_UNEXPECTED_CHAR);
    JSONValue.parseWithException(s);
  }

  @Test
  public void testMissingCommaStringNoSpace() throws Exception {
    String s = "[\"a\"\"b\"]";
    MustThrows.testStrictInvalidJson(s, ParseException.ERROR_UNEXPECTED_CHAR);
    JSONValue.parseWithException(s);
  }

  @Test
  public void testMissingCommaObject() throws Exception {
    String s = "[{\"a\":1} {\"b\":2}]";
    MustThrows.testStrictInvalidJson(s, ParseException.ERROR_UNEXPECTED_CHAR);
    JSONValue.parseWithException(s);
  }

  @Test
  public void testMissingCommaArray() throws Exception {
    String s = "[[1] [2]]";
    MustThrows.testStrictInvalidJson(s, ParseException.ERROR_UNEXPECTED_CHAR);
    JSONValue.parseWithException(s);
  }

  @Test
  public void testMissingCommaAfterFirstComma() throws Exception {
    String s = "[1,\"a\" \"b\"]";
    MustThrows.testStrictInvalidJson(s, ParseException.ERROR_UNEXPECTED_CHAR);
    JSONValue.parseWithException(s);
  }

  @Test
  public void testCommaSeparatedArrayIsStillValid() throws Exception {
    JSONValue.parseStrict("[\"a\",\"b\"]");
    JSONValue.parseStrict("[ 1 , 2 , [ 3 ] , {\"a\":4} ]");
    JSONValue.parseStrict("[]");
    JSONValue.parseStrict("[[]]");
  }
}
