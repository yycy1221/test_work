/*
 * Breezy Weather - Unit Tests
 */

package org.breezyweather.unit.speed

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.test.runTest
import org.breezyweather.unit.speed.Speed.Companion.kilometersPerHour
import org.breezyweather.unit.speed.Speed.Companion.metersPerSecond
import org.breezyweather.unit.speed.Speed.Companion.milesPerHour
import org.breezyweather.unit.speed.Speed.Companion.knots
import org.breezyweather.unit.speed.Speed.Companion.centimetersPerSecond
import io.kotest.matchers.doubles.plusOrMinus
import org.breezyweather.unit.speed.SpeedUnit.CENTIMETER_PER_SECOND
import org.junit.jupiter.api.Test

class SpeedTest {

    // 构造函数测试
    @Test
    fun `create speed from meters per second`() = runTest {
        10.metersPerSecond.value shouldNotBe 0
    }

    @Test
    fun `create speed from kilometers per hour`() = runTest {
        36.kilometersPerHour.inMetersPerSecond shouldBe 10.0
    }

    @Test
    fun `create speed from miles per hour`() = runTest {
        60.milesPerHour.inMilesPerHour shouldBe 59.99463135289907
    }

    @Test
    fun `create speed from knots with precision`() = runTest {
        // 只要结果在 10.0 ± 0.01 范围内就算通过
        10.knots.inKnots shouldBe 10.0.plusOrMinus(0.01)
    }

    @Test
    fun `create speed from centimeters per second`() = runTest {
        1000.centimetersPerSecond.inMetersPerSecond shouldBe 10.0
    }

    // 单位转换测试
    @Test
    fun `convert meters per second to kilometers per hour`() = runTest {
        10.metersPerSecond.inKilometersPerHour shouldBe 36.0
    }

    @Test
    fun `convert kilometers per hour to meters per second`() = runTest {
        36.kilometersPerHour.inMetersPerSecond shouldBe 10.0
    }

    @Test
    fun `convert miles per hour to kilometers per hour`() = runTest {
        // 60 mph 大约等于 96.56 km/h
        60.milesPerHour.inKilometersPerHour.shouldBe(96.56.plusOrMinus(0.1))
    }

    @Test
    fun `convert knots to meters per second`() = runTest {
        // 1 knot 大约等于 0.514 m/s
        1.knots.inMetersPerSecond.shouldBe(0.514.plusOrMinus(0.01))
    }

    // 边界值测试
    @Test
    fun `speed zero value`() = runTest {
        0.kilometersPerHour.inMetersPerSecond shouldBe 0.0
    }

    @Test
    fun `negative speed should be allowed`() = runTest {
        (-10).kilometersPerHour.value shouldNotBe 0
    }

    // 验证测试
    @Test
    fun `toValidOrNull returns value for valid speed`() = runTest {
        100.kilometersPerHour.toValidOrNull() shouldNotBe null
        149.9.metersPerSecond.toValidOrNull() shouldNotBe null
        150.0.metersPerSecond.toValidOrNull() shouldNotBe null
    }


    @Test
    fun `toValidOrNull returns null for invalid speed`() = runTest {
        600.kilometersPerHour.toValidOrNull() shouldBe null
        150.1.metersPerSecond.toValidOrNull() shouldBe null
    }


    // 格式化测试
    @Test
    fun `toString with centimeters per second`() = runTest {
        1000.centimetersPerSecond.toString(CENTIMETER_PER_SECOND) shouldBe "1000cmps"
    }

    // 比较测试
    @Test
    fun `compare speeds`() = runTest {
        10.metersPerSecond shouldBe 36.kilometersPerHour
    }

    @Test
    fun `compare greater and less than`() = runTest {
        (10.metersPerSecond > 5.metersPerSecond) shouldBe true
        (50.kilometersPerHour < 40.milesPerHour) shouldBe true // 50km/h(约31mph) < 40mph
    }
}
