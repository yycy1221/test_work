package org.breezyweather.unit.pressure

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.test.runTest
import org.breezyweather.unit.pressure.Pressure.Companion.hectopascals
import org.breezyweather.unit.pressure.Pressure.Companion.pascals
import org.breezyweather.unit.pressure.Pressure.Companion.kilopascals
import org.breezyweather.unit.pressure.Pressure.Companion.millibars
import org.breezyweather.unit.pressure.Pressure.Companion.atmospheres
import org.breezyweather.unit.pressure.Pressure.Companion.millimetersOfMercury
import org.breezyweather.unit.pressure.Pressure.Companion.inchesOfMercury
import io.kotest.matchers.doubles.plusOrMinus
import org.junit.jupiter.api.Test

class PressureTest {

    // ======== 构造方法测试 ========

    @Test
    fun `create pressure from pascals`() = runTest {
        101325.pascals.value shouldNotBe 0
    }

    @Test
    fun `create pressure from kilopascals`() = runTest {
        101.325.kilopascals.inKilopascals shouldBe 101.325
    }

    @Test
    fun `create pressure from hectopascals`() = runTest {
        1013.25.hectopascals.value shouldNotBe 0
    }

    @Test
    fun `create pressure from millibars`() = runTest {
        1013.25.millibars.inMillibars shouldBe 1013.25
    }

    @Test
    fun `create pressure from atmospheres`() = runTest {
        1.atmospheres.inAtmospheres shouldBe 1.0
    }

    @Test
    fun `create pressure from millimeters of mercury`() = runTest {
        760.millimetersOfMercury.inHectopascals shouldBe 1013.25
    }

    @Test
    fun `create pressure from inches of mercury`() = runTest {
        29.92.inchesOfMercury.inHectopascals shouldBe 1013.25.plusOrMinus(0.1)
    }

    // ======== 单位转换测试 ========

    @Test
    fun `convert hPa to Pa`() = runTest {
        1013.25.hectopascals.inPascals shouldBe 101325.0
    }

    @Test
    fun `convert hPa to kPa`() = runTest {
        1013.25.hectopascals.inKilopascals shouldBe 101.325.plusOrMinus(0.001)
    }

    @Test
    fun `convert hPa to millibar`() = runTest {
        1013.25.hectopascals.inMillibars shouldBe 1013.25
    }

    @Test
    fun `convert hPa to atm`() = runTest {
        1013.25.hectopascals.inAtmospheres shouldBe 1.0.plusOrMinus(0.0001)
    }

    @Test
    fun `convert hPa to mmHg`() = runTest {
        1013.25.hectopascals.inMillimetersOfMercury shouldBe 760.0.plusOrMinus(0.01)
    }

    @Test
    fun `convert hPa to inHg`() = runTest {
        1013.25.hectopascals.inInchesOfMercury shouldBe 29.92.plusOrMinus(0.01)
    }

    @Test
    fun `convert atm to hPa`() = runTest {
        1.atmospheres.inHectopascals shouldBe 1013.25
    }

    @Test
    fun `convert mmHg to hPa`() = runTest {
        760.millimetersOfMercury.inHectopascals shouldBe 1013.25
    }

    // ======== 边界值测试 ========

    @Test
    fun `pressure zero value`() = runTest {
        0.hectopascals.inHectopascals shouldBe 0.0
    }

    @Test
    fun `negative pressure should be allowed`() = runTest {
        (-10).hectopascals.value shouldNotBe 0
    }

    // ======== 验证测试 ========

    @Test
    fun `toValidOrNull returns value for valid pressure`() = runTest {
        1013.hectopascals.toValidOrNull() shouldNotBe null
    }

    @Test
    fun `toValidOrNull returns null for too low pressure`() = runTest {
        100.hectopascals.toValidOrNull() shouldBe null
    }

    @Test
    fun `toValidOrNull returns null for too high pressure`() = runTest {
        2000.hectopascals.toValidOrNull() shouldBe null
    }

    // ======== 比较测试 ========

    @Test
    fun `compare pressures`() = runTest {
        1.atmospheres shouldBe 1013.25.hectopascals
    }
}
