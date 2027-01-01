package net.minidev.asm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class TestDefaultConverter {

  @Test
  public void testWrapperConvertersAcceptStrings() {
    assertEquals(Integer.valueOf(42), DefaultConverter.convertToInt("42"));
    assertEquals(Short.valueOf((short) 42), DefaultConverter.convertToShort("42"));
    assertEquals(Long.valueOf(42L), DefaultConverter.convertToLong("42"));
    assertEquals(Byte.valueOf((byte) 42), DefaultConverter.convertToByte("42"));
    assertEquals(Float.valueOf(1.5f), DefaultConverter.convertToFloat("1.5"));
    assertEquals(Double.valueOf(1.5d), DefaultConverter.convertToDouble("1.5"));
  }

  @Test
  public void testWrapperConvertersStillAcceptNumbersAndNull() {
    assertEquals(Integer.valueOf(42), DefaultConverter.convertToInt(42L));
    assertEquals(Long.valueOf(42L), DefaultConverter.convertToLong(42));
    assertNull(DefaultConverter.convertToInt(null));
    assertNull(DefaultConverter.convertToDouble(null));
  }

  @Test
  public void testBoolConverterAcceptsNumbers() {
    assertEquals(Boolean.TRUE, DefaultConverter.convertToBool(1));
    assertEquals(Boolean.FALSE, DefaultConverter.convertToBool(0));
    assertEquals(Boolean.TRUE, DefaultConverter.convertToBool("true"));
    assertNull(DefaultConverter.convertToBool(null));
  }
}
