package net.minidev.json.testMapping;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minidev.json.JSONValue;
import net.minidev.json.parser.JSONParser;
import org.junit.jupiter.api.Test;

/**
 * Typed array mapping shifted elements after a null, truncated long values to int, threw
 * ClassCastException for a Float element in a Long[], and returned int arrays for short[]
 * targets.
 */
public class TestTypedArrayMapping {

  /** A null must keep its position instead of shifting the following elements left. */
  @Test
  public void wrapperArraysKeepNullPositions() {
    assertArrayEquals(new Integer[] {1, null, 3}, JSONValue.parse("[1,null,3]", Integer[].class));
    assertArrayEquals(new Long[] {1L, null, 3L}, JSONValue.parse("[1,null,3]", Long[].class));
    assertArrayEquals(
        new Short[] {(short) 1, null, (short) 3}, JSONValue.parse("[1,null,3]", Short[].class));
    assertArrayEquals(
        new Byte[] {(byte) 1, null, (byte) 3}, JSONValue.parse("[1,null,3]", Byte[].class));
    assertArrayEquals(
        new Float[] {1.5f, null, 3.5f}, JSONValue.parse("[1.5,null,3.5]", Float[].class));
    assertArrayEquals(
        new Double[] {1.5d, null, 3.5d}, JSONValue.parse("[1.5,null,3.5]", Double[].class));
    assertArrayEquals(
        new Boolean[] {true, null, false}, JSONValue.parse("[true,null,false]", Boolean[].class));
    assertArrayEquals(
        new Character[] {'a', null, 'c'}, JSONValue.parse("[\"a\",null,\"c\"]", Character[].class));
  }

  /** long[] used intValue(), so values outside the int range were silently truncated. */
  @Test
  public void primitiveLongArrayKeepsFullValue() {
    long[] r = JSONValue.parse("[5000000000,-5000000000]", long[].class);
    assertArrayEquals(new long[] {5000000000L, -5000000000L}, r);
  }

  /** A Float element (parser without hi-precision float) must not be cast to Long. */
  @Test
  public void longArrayAcceptsFloatElements() throws Exception {
    Long[] r = new JSONParser(JSONParser.USE_INTEGER_STORAGE).parse("[1.5,2]", Long[].class);
    assertArrayEquals(new Long[] {1L, 2L}, r);
  }

  /** short[] / Short[] were registered to the int mappers, returning the wrong array type. */
  @Test
  public void shortArraysUseShortMappers() {
    Object prim = JSONValue.parse("[1,2,3]", short[].class);
    assertEquals(short[].class, prim.getClass());
    assertArrayEquals(new short[] {1, 2, 3}, (short[]) prim);

    Object wrapper = JSONValue.parse("[1,2,3]", Short[].class);
    assertEquals(Short[].class, wrapper.getClass());
    assertArrayEquals(new Short[] {1, 2, 3}, (Short[]) wrapper);
  }
}
