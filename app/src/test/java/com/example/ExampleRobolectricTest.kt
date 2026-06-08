package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.ExpressionEvaluator
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Calculator", appName)
  }

  @Test
  fun `test basic arithmetic parsing`() {
    val sum = ExpressionEvaluator.evaluate("15 + 35")
    assertEquals(50.0, sum, 0.001)

    val difference = ExpressionEvaluator.evaluate("100 - 45")
    assertEquals(55.0, difference, 0.001)

    val product = ExpressionEvaluator.evaluate("6 × 7")
    assertEquals(42.0, product, 0.001)

    val quotient = ExpressionEvaluator.evaluate("10 ÷ 4")
    assertEquals(2.5, quotient, 0.001)
  }

  @Test
  fun `test suffix percentage parsing`() {
    val percent = ExpressionEvaluator.evaluate("5%")
    assertEquals(0.05, percent, 0.001)

    val mathPercent = ExpressionEvaluator.evaluate("10 + 5%")
    assertEquals(10.05, mathPercent, 0.001)
  }

  @Test
  fun `test operator priority and brackets`() {
    val nested = ExpressionEvaluator.evaluate("2 + 3 × (4 - 1)")
    assertEquals(11.0, nested, 0.001)
  }
}
