package net.minidev.json.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.JSONParser;
import net.minidev.json.parser.ParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** An escape sequence RFC 8259 does not define must not be accepted in strict mode. */
public class TestEscapeStrict {

  enum Backend {
    STRING,
    BYTE_ARRAY,
    READER,
    INPUT_STREAM;

    Object parse(int mode, String json) throws Exception {
      JSONParser p = new JSONParser(mode);
      byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
      switch (this) {
        case STRING:
          return p.parse(json);
        case BYTE_ARRAY:
          return p.parse(bytes);
        case READER:
          return p.parse(new StringReader(json));
        default:
          return p.parse(new ByteArrayInputStream(bytes));
      }
    }

    void mustReject(int mode, String json, int errorType) throws Exception {
      try {
        parse(mode, json);
        fail("Exception Should Occure parsing:" + json);
      } catch (ParseException e) {
        assertEquals(errorType, e.getErrorType(), json);
      }
    }
  }

  @ParameterizedTest
  @EnumSource(Backend.class)
  public void strictParserRejectsUnknownEscape(Backend backend) throws Exception {
    backend.mustReject(
        JSONParser.MODE_RFC4627, "{\"role\":\"ad\\qmin\"}", ParseException.ERROR_UNEXPECTED_CHAR);
    backend.mustReject(
        JSONParser.MODE_STRICTEST, "{\"role\":\"ad\\qmin\"}", ParseException.ERROR_UNEXPECTED_CHAR);
  }

  @ParameterizedTest
  @EnumSource(Backend.class)
  public void strictParserRejectsHexAndSimpleQuoteEscape(Backend backend) throws Exception {
    backend.mustReject(
        JSONParser.MODE_RFC4627, "{\"a\":\"\\x22\"}", ParseException.ERROR_UNEXPECTED_CHAR);
    backend.mustReject(
        JSONParser.MODE_RFC4627, "{\"a\":\"\\'\"}", ParseException.ERROR_UNEXPECTED_CHAR);
  }

  @ParameterizedTest
  @EnumSource(Backend.class)
  public void strictParserKeepsRfcEscapes(Backend backend) throws Exception {
    JSONObject o =
        (JSONObject)
            backend.parse(JSONParser.MODE_RFC4627, "{\"a\":\"\\\"\\\\\\/\\b\\f\\n\\r\\t\\u00e9\"}");
    assertEquals("\"\\/\b\f\n\r\t\u00e9", o.get("a"));
  }

  @ParameterizedTest
  @EnumSource(Backend.class)
  public void strictParserStillReportsTruncatedEscape(Backend backend) throws Exception {
    backend.mustReject(
        JSONParser.MODE_RFC4627, "{\"a\":\"ok\\", ParseException.ERROR_UNEXPECTED_EOF);
  }

  @Test
  public void permissiveModesAreUnchanged() throws Exception {
    for (int mode : new int[] {JSONParser.MODE_PERMISSIVE, JSONParser.MODE_JSON_SIMPLE}) {
      JSONObject o = (JSONObject) new JSONParser(mode).parse("{\"role\":\"ad\\qmin\"}");
      assertEquals("admin", o.get("role"));
      o = (JSONObject) new JSONParser(mode).parse("{\"a\":\"\\x41\\'\"}");
      assertEquals("A'", o.get("a"));
    }
  }
}
