package net.minidev.asm;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

public class TestDefaultConverterBool {

  @Test
  public void testNumericZeroIsFalse() {
    assertFalse(DefaultConverter.convertTobool(0));
    assertFalse(DefaultConverter.convertTobool(0L));
    assertFalse(DefaultConverter.convertTobool(0.0));
    assertFalse(DefaultConverter.convertTobool(-0.0));
    assertFalse(DefaultConverter.convertTobool(0.0f));
    assertFalse(DefaultConverter.convertTobool(new BigDecimal("0.00")));
  }

  @Test
  public void testNonZeroIsTrue() {
    assertTrue(DefaultConverter.convertTobool(1));
    assertTrue(DefaultConverter.convertTobool(0.5));
    assertTrue(DefaultConverter.convertTobool(-1));
    assertTrue(DefaultConverter.convertTobool(Double.NaN));
  }
}
