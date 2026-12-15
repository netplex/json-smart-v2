package net.minidev.json.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class TestUtf8 {
  public static Stream<Arguments> languages() {
    return Stream.of(
        Arguments.of("Sinhala", "සිංහල ජාතිය"),
        Arguments.of("Japanese", "日本語"),
        Arguments.of("Russian", "Русский"),
        Arguments.of("Farsi", "فارسی"),
        Arguments.of("Korean", "한국어"),
        Arguments.of("Armenian", "Հայերեն"),
        Arguments.of("Hindi", "हिन्दी"),
        Arguments.of("Hebrew", "עברית"),
        Arguments.of("Chinese", "中文"),
        Arguments.of("Amharic", "አማርኛ"),
        Arguments.of("Malayalam", "മലയാളം"),
        Arguments.of("Assyrian Neo-Aramaic", "ܐܬܘܪܝܐ"),
        Arguments.of("Georgian", "მარგალური"),
        Arguments.of(
            "Emojis",
            "🐶🐱🐭🐹🐰🦊🐻🐼🐻‍❄🐨🐯🦁🐮🐷🐽🐸🐵🙈🙉🙊🐒🐔🐧🐦🐤🐣🐥🦆🦅🦉🦇🐺🐗🐴🦄🐝🐛"));
  }
  ;

  @ParameterizedTest
  @MethodSource("languages")
  public void supportI18nString(String language, String nonLatinText) throws Exception {
    String json = "{\"key\":\"" + nonLatinText + "\"}";
    JSONObject obj = (JSONObject) JSONValue.parse(json);
    String actual = (String) obj.get("key");
    assertEquals(nonLatinText, actual, "Parsing String " + language + " text");
  }

  @ParameterizedTest
  @MethodSource("languages")
  public void supportI18nStringReader(String language, String nonLatinText) throws Exception {
    String json = "{\"key\":\"" + nonLatinText + "\"}";
    StringReader reader = new StringReader(json);
    JSONObject obj = (JSONObject) JSONValue.parse(reader);

    String actual = (String) obj.get("key");
    assertEquals(nonLatinText, actual, "Parsing StringReader " + language + " text");
  }

  @ParameterizedTest
  @MethodSource("languages")
  public void supportI18nByteArrayInputStream(String language, String nonLatinText)
      throws Exception {
    String json = "{\"key\":\"" + nonLatinText + "\"}";
    ByteArrayInputStream bis = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
    JSONObject obj = (JSONObject) JSONValue.parse(bis);
    String actual = (String) obj.get("key");
    assertEquals(nonLatinText, actual, "Parsing ByteArrayInputStream " + language + " text");
  }

  @ParameterizedTest
  @MethodSource("languages")
  public void supportI18nBytes(String language, String nonLatinText) throws Exception {
    String json = "{\"key\":\"" + nonLatinText + "\"}";
    byte[] bs = json.getBytes(StandardCharsets.UTF_8);
    JSONObject obj = JSONValue.parse(bs, JSONObject.class);
    String actual = (String) obj.get("key");
    assertEquals(nonLatinText, actual, "Parsing bytes[] " + language + " text");
  }

  /**
   * An escape sequence sends the string through readString2, which reads the input byte by byte.
   */
  @ParameterizedTest
  @MethodSource("languages")
  public void supportI18nBytesInEscapedString(String language, String nonLatinText)
      throws Exception {
    String json = "{\"key\":\"" + nonLatinText + "\\t" + nonLatinText + "\"}";
    byte[] bs = json.getBytes(StandardCharsets.UTF_8);
    JSONObject obj = JSONValue.parse(bs, JSONObject.class);
    String actual = (String) obj.get("key");
    assertEquals(
        nonLatinText + "\t" + nonLatinText,
        actual,
        "Parsing escaped bytes[] " + language + " text");
  }

  /** A non quoted key and value are cut out of the input by byte offset. */
  @ParameterizedTest
  @MethodSource("languages")
  public void supportI18nBytesNotQuoted(String language, String nonLatinText) throws Exception {
    String json = "{" + nonLatinText + ":" + nonLatinText + "}";
    byte[] bs = json.getBytes(StandardCharsets.UTF_8);
    JSONObject obj = JSONValue.parse(bs, JSONObject.class);
    String actual = (String) obj.get(nonLatinText);
    assertEquals(nonLatinText, actual, "Parsing non quoted bytes[] " + language + " text");
  }

  /** A byte sequence that is not UTF-8 is replaced the same way the UTF-8 charset replaces it. */
  @Test
  public void malformedBytesAreReplaced() throws Exception {
    byte[][] inputs = {
      {(byte) 0xC3}, // truncated two byte sequence
      {(byte) 0xA9}, // lone continuation byte
      {(byte) 0xC0, (byte) 0xAF}, // overlong solidus
      {(byte) 0xED, (byte) 0xA0, (byte) 0x80}, // high surrogate half
      {(byte) 0xF4, (byte) 0x90, (byte) 0x80, (byte) 0x80}, // above U+10FFFF
      {(byte) 0xE6, (byte) 0x97}, // truncated three byte sequence
      {(byte) 0xFF},
    };
    byte[] prefix = "{\"key\":\"\\t".getBytes(StandardCharsets.UTF_8);
    byte[] suffix = "\"}".getBytes(StandardCharsets.UTF_8);
    for (byte[] input : inputs) {
      byte[] json = new byte[prefix.length + input.length + suffix.length];
      System.arraycopy(prefix, 0, json, 0, prefix.length);
      System.arraycopy(input, 0, json, prefix.length, input.length);
      System.arraycopy(suffix, 0, json, prefix.length + input.length, suffix.length);

      JSONObject fromBytes = JSONValue.parse(json, JSONObject.class);
      JSONObject fromString =
          JSONValue.parse(new String(json, StandardCharsets.UTF_8), JSONObject.class);
      assertEquals(fromString.get("key"), fromBytes.get("key"), "Parsing malformed bytes[]");
    }
  }
}
