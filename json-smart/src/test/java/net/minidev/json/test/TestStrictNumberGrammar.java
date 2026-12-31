package net.minidev.json.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.JSONParser;
import net.minidev.json.parser.ParseException;
import org.junit.jupiter.api.Test;

/**
 * Strict modes accepted number forms that JSON does not allow: a lone "-" parsed as 0, and "1."
 * / "-.5" were accepted because Java float parsing allows them. RFC 8259 requires digits on both
 * sides of the decimal point and at least one digit after an optional minus.
 */
public class TestStrictNumberGrammar {

  private static final int[] STRICT_MODES = {JSONParser.MODE_RFC4627, JSONParser.MODE_STRICTEST};

  private static final String[] INVALID = {
    "-",
    "1.",
    "-.5",
    "1.e5",
    "[-]",
    "[1.]",
    "{\"x\":-}",
    "{\"x\":1.}",
    "{\"x\":-.5}",
  };

  @Test
  public void strictModesRejectInvalidNumberForms() {
    for (int mode : STRICT_MODES) {
      for (String json : INVALID) {
        assertThrows(
            ParseException.class,
            () -> new JSONParser(mode).parse(json),
            "mode " + mode + " accepted invalid number in " + json);
      }
    }
  }

  /** The stream parser shares readNumber logic with the memory parser; pin it too. */
  @Test
  public void strictModesRejectInvalidNumberFormsFromReader() {
    for (int mode : STRICT_MODES) {
      for (String json : INVALID) {
        assertThrows(
            ParseException.class,
            () -> new JSONParser(mode).parse(new StringReader(json)),
            "mode " + mode + " accepted invalid number from reader in " + json);
      }
    }
  }

  @Test
  public void strictModesStillAcceptValidNumbers() throws Exception {
    for (int mode : STRICT_MODES) {
      assertEquals(0, new JSONParser(mode).parse("0"));
      assertEquals(0, new JSONParser(mode).parse("-0"));
      assertEquals(42, new JSONParser(mode).parse("42"));
      assertEquals(-42, new JSONParser(mode).parse("-42"));
      assertEquals(1.5d, new JSONParser(mode).parse("1.5"));
      assertEquals(-0.5d, new JSONParser(mode).parse("-0.5"));
      assertEquals(1.0e10d, new JSONParser(mode).parse("1e10"));
      assertEquals(1.0e10d, new JSONParser(mode).parse("1E+10"));
      assertEquals(1.5e-3d, new JSONParser(mode).parse("1.5e-3"));

      JSONObject o = (JSONObject) new JSONParser(mode).parse("{\"a\":-0.5,\"b\":[1,2.5e3]}");
      assertEquals(-0.5d, o.get("a"));
    }
  }

  /** Permissive parsing keeps accepting the lenient float forms it accepted before. */
  @Test
  public void permissiveModeKeepsLenientFloatForms() throws Exception {
    assertEquals(1.0d, new JSONParser(JSONParser.MODE_PERMISSIVE).parse("1."));
    assertEquals(-0.5d, new JSONParser(JSONParser.MODE_PERMISSIVE).parse("-.5"));
  }
}
