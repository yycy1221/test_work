package org.breezyweather.sources

import breezyweather.domain.weather.model.DailyDewPoint
import breezyweather.domain.weather.model.DailyRelativeHumidity
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import org.breezyweather.unit.ratio.Ratio.Companion.percent
import org.breezyweather.unit.temperature.Temperature.Companion.deciCelsius
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import breezyweather.domain.weather.model.DailyPressure
import org.breezyweather.unit.pressure.Pressure.Companion.pascals
import breezyweather.domain.weather.model.DailyCloudCover
import breezyweather.domain.weather.model.DailyVisibility
import org.breezyweather.unit.distance.Distance.Companion.meters
import breezyweather.domain.weather.model.AirQuality
import org.breezyweather.unit.pollutant.PollutantConcentration.Companion.microgramsPerCubicMeter
import java.util.Date
import breezyweather.domain.weather.model.Precipitation
import breezyweather.domain.weather.wrappers.HourlyWrapper
import org.breezyweather.unit.precipitation.Precipitation.Companion.millimeters

/**
 * CommonConverter 单元测试类
 */
class CommonConverterTest {

    // ==========================================
    // 🏠 房间 1：测试 getWindDegree
    // ==========================================
    @Nested
    inner class GetWindDegreeTests {

        @Test
        fun `returns correct degree for valid string`() = runTest {
            getWindDegree("E") shouldBe 90.0
            getWindDegree("SSO") shouldBe 202.5
        }

        @Test
        fun `returns null for invalid string or null input`() = runTest {
            getWindDegree(null) shouldBe null
            getWindDegree("VR") shouldBe -1.0
            getWindDegree("xxx") shouldBe null // 测试无效字母
            getWindDegree("") shouldBe null    // 测试空字符串
        }
    }

    // ==========================================
    // 🏠 房间 2：测试 getDailyRelativeHumidity
    // ==========================================
    @Nested
    inner class GetDailyRelativeHumidityTests {

        @Test
        fun `handles null or empty values list`() = runTest {
            // 场景 1：如果没有提供逐小时的湿度数据(values)，应该直接返回原始的 initial 数据
            val initial = DailyRelativeHumidity(
                average = 50.percent,
                min = 40.percent,
                max = 60.percent
            )

            // 传 null 和 传空列表
            getDailyRelativeHumidity(initial, null) shouldBe initial
            getDailyRelativeHumidity(initial, emptyList()) shouldBe initial
        }

        @Test
        fun `calculates from values when initial is null`() = runTest {
            // 场景 2：如果没有原始数据 (initial = null)，应该通过计算 values 列表得出正确结果
            val values = listOf(40.percent, 50.percent, 60.percent)

            val result = getDailyRelativeHumidity(null, values)

            // 验证计算结果：
            result?.average shouldBe 50.percent
            result?.min shouldBe 40.percent
            result?.max shouldBe 60.percent
        }

        @Test
        fun `prefers valid initial data over calculation`() = runTest {
            // 场景 3：如果 initial 数据本身就是有效的，优先使用 initial，不去重新计算！
            val initial = DailyRelativeHumidity(
                average = 55.percent,
                min = 45.percent,
                max = 65.percent
            )
            val values = listOf(10.percent, 90.percent) // 干扰项

            val result = getDailyRelativeHumidity(initial, values)

            // 验证：完全没受 values 的影响
            result?.average shouldBe 55.percent
            result?.min shouldBe 45.percent
            result?.max shouldBe 65.percent
        }

        @Test
        fun `falls back to calculation if initial is invalid`() = runTest {
            // 场景 4：如果 initial 包含非法数据（比如湿度 -10% 或 150%），退级去拿 values 重新算
            val invalidInitial = DailyRelativeHumidity(
                average = 150.percent, // 湿度 150% 是非法的！
                min = null,            // 缺失数据
                max = (-10).percent    // 湿度负数是非法的！
            )
            val values = listOf(40.percent, 60.percent)

            val result = getDailyRelativeHumidity(invalidInitial, values)

            // 验证：成功拦截非法数据，并使用 values 计算出 50%
            result?.average shouldBe 50.percent
            result?.min shouldBe 40.percent
            result?.max shouldBe 60.percent
        }
    }

    // ==========================================
    // 🏠 房间 3：测试 getDailyDewPoint
    // ==========================================
    @Nested
    inner class GetDailyDewPointTests {

        @Test
        fun `handles null or empty values list`() = runTest {
            val initial = DailyDewPoint(
                average = 150.deciCelsius,
                min = 100.deciCelsius,
                max = 200.deciCelsius
            )

            getDailyDewPoint(initial, null) shouldBe initial
            getDailyDewPoint(initial, emptyList()) shouldBe initial
        }

        @Test
        fun `calculates from values when initial is null`() = runTest {
            val values = listOf(100.deciCelsius, 150.deciCelsius, 200.deciCelsius)

            val result = getDailyDewPoint(null, values)

            result?.average shouldBe 150.0.deciCelsius
            result?.min shouldBe 100.deciCelsius
            result?.max shouldBe 200.deciCelsius
        }

        @Test
        fun `prefers valid initial data over calculation`() = runTest {
            val initial = DailyDewPoint(
                average = 180.deciCelsius,
                min = 120.deciCelsius,
                max = 240.deciCelsius
            )
            val values = listOf(0.deciCelsius, 50.deciCelsius)

            val result = getDailyDewPoint(initial, values)

            result?.average shouldBe 180.deciCelsius
            result?.min shouldBe 120.deciCelsius
            result?.max shouldBe 240.deciCelsius
        }

        @Test
        fun `falls back to calculation if initial is partially invalid or missing`() = runTest {
            val invalidInitial = DailyDewPoint(
                average = null,
                min = (-3000).deciCelsius, // 非法极低温度，会被判定为无效
                max = null
            )
            val values = listOf(100.deciCelsius, 200.deciCelsius)

            val result = getDailyDewPoint(invalidInitial, values)

            result?.average shouldBe 150.0.deciCelsius
            result?.min shouldBe 100.deciCelsius
            result?.max shouldBe 200.deciCelsius
        }
    }

    // ==========================================
    // 🏠 房间 4：测试 getDailyPressure
    // ==========================================
    @Nested
    inner class GetDailyPressureTests {

        @Test
        fun `handles null or empty values list`() = runTest {
            // 场景 1：如果逐小时气压数据为空，直接返回 initial 数据
            val initial = DailyPressure(
                average = 101325.0.pascals, // 1个标准大气压
                min = 100000.0.pascals,
                max = 102000.0.pascals
            )

            getDailyPressure(initial, null) shouldBe initial
            getDailyPressure(initial, emptyList()) shouldBe initial
        }

        @Test
        fun `calculates from values when initial is null`() = runTest {
            // 场景 2：initial 为空，纯靠 values 列表计算
            // 模拟三个小时的气压：100000 Pa, 101000 Pa, 102000 Pa
            val values = listOf(100000.0.pascals, 101000.0.pascals, 102000.0.pascals)

            val result = getDailyPressure(null, values)

            // 验证计算结果：平均应为 101000，最小 100000，最大 102000
            result?.average shouldBe 101000.0.pascals
            result?.min shouldBe 100000.0.pascals
            result?.max shouldBe 102000.0.pascals
        }

        @Test
        fun `prefers valid initial data over calculation`() = runTest {
            // 场景 3：initial 数据合法，优先使用 initial，无视 values
            val initial = DailyPressure(
                average = 101500.0.pascals,
                min = 101000.0.pascals,
                max = 102000.0.pascals
            )
            // 干扰数据
            val values = listOf(50000.0.pascals, 60000.0.pascals)

            val result = getDailyPressure(initial, values)

            // 验证：不受干扰数据影响
            result?.average shouldBe 101500.0.pascals
            result?.min shouldBe 101000.0.pascals
            result?.max shouldBe 102000.0.pascals
        }

        @Test
        fun `falls back to calculation if initial is partially invalid or missing`() = runTest {
            // 场景 4：initial 数据包含非法气压（气压不可能为负数，会被过滤成 null）
            val invalidInitial = DailyPressure(
                average = null,
                min = (-1000.0).pascals, // 负数气压是非法的
                max = null
            )
            val values = listOf(100000.0.pascals, 102000.0.pascals)

            val result = getDailyPressure(invalidInitial, values)

            // 验证：成功拦截了负数非法气压，并使用 values 计算出 101000
            result?.average shouldBe 101000.0.pascals
            result?.min shouldBe 100000.0.pascals
            result?.max shouldBe 102000.0.pascals
        }
    }

    // ==========================================
    // 🏠 房间 5：测试 getDailyCloudCover (每日云量)
    // ==========================================
    @Nested
    inner class GetDailyCloudCoverTests {

        @Test
        fun `handles null or empty values list`() = runTest {
            val initial = DailyCloudCover(
                average = 50.percent, // 晴间多云
                min = 10.percent,
                max = 90.percent
            )

            getDailyCloudCover(initial, null) shouldBe initial
            getDailyCloudCover(initial, emptyList()) shouldBe initial
        }

        @Test
        fun `calculates from values when initial is null`() = runTest {
            // 模拟三个小时的云量：20%, 40%, 60%
            val values = listOf(20.percent, 40.percent, 60.percent)

            val result = getDailyCloudCover(null, values)

            // 验证计算结果：平均应为 40%
            result?.average shouldBe 40.percent
            result?.min shouldBe 20.percent
            result?.max shouldBe 60.percent
        }

        @Test
        fun `prefers valid initial data over calculation`() = runTest {
            val initial = DailyCloudCover(
                average = 80.percent, // 阴天
                min = 60.percent,
                max = 100.percent
            )
            val values = listOf(0.percent, 10.percent)

            val result = getDailyCloudCover(initial, values)

            // 验证：不受晴天干扰数据影响
            result?.average shouldBe 80.percent
            result?.min shouldBe 60.percent
            result?.max shouldBe 100.percent
        }

        @Test
        fun `falls back to calculation if initial is partially invalid or missing`() = runTest {
            // 云量只能在 0% 到 100% 之间
            val invalidInitial = DailyCloudCover(
                average = 150.percent, // 150% 非法云量
                min = null,
                max = (-20).percent    // 负数非法云量
            )
            val values = listOf(20.percent, 60.percent)

            val result = getDailyCloudCover(invalidInitial, values)

            // 验证：拦截了非法云量，并使用 values 计算出平均 40%
            result?.average shouldBe 40.percent
            result?.min shouldBe 20.percent
            result?.max shouldBe 60.percent
        }
    }

    // ==========================================
    // 🏠 房间 6：测试 getDailyVisibility (每日能见度)
    // ==========================================
    @Nested
    inner class GetDailyVisibilityTests {

        @Test
        fun `handles null or empty values list`() = runTest {
            val initial = DailyVisibility(
                average = 10000.0.meters, // 能见度 10 公里
                min = 5000.0.meters,
                max = 15000.0.meters
            )

            getDailyVisibility(initial, null) shouldBe initial
            getDailyVisibility(initial, emptyList()) shouldBe initial
        }

        @Test
        fun `calculates from values when initial is null`() = runTest {
            // 模拟能见度由差变好：1000m (大雾), 5000m (轻雾), 9000m (良好)
            val values = listOf(1000.0.meters, 5000.0.meters, 9000.0.meters)

            val result = getDailyVisibility(null, values)

            // 验证计算结果：平均能见度 5000 米
            result?.average shouldBe 5000.0.meters
            result?.min shouldBe 1000.0.meters
            result?.max shouldBe 9000.0.meters
        }

        @Test
        fun `prefers valid initial data over calculation`() = runTest {
            val initial = DailyVisibility(
                average = 20000.0.meters, // 极佳能见度
                min = 15000.0.meters,
                max = 30000.0.meters
            )
            val values = listOf(100.0.meters, 200.0.meters)

            val result = getDailyVisibility(initial, values)

            // 验证：不受大雾干扰数据影响
            result?.average shouldBe 20000.0.meters
            result?.min shouldBe 15000.0.meters
            result?.max shouldBe 30000.0.meters
        }

        @Test
        fun `falls back to calculation if initial is partially invalid or missing`() = runTest {
            // 能见度不可能为负数
            val invalidInitial = DailyVisibility(
                average = null,
                min = (-500.0).meters, // 非法负数能见度
                max = null
            )
            val values = listOf(1000.0.meters, 9000.0.meters)

            val result = getDailyVisibility(invalidInitial, values)

            // 验证：拦截了负数能见度，并使用 values 计算出平均 5000 米
            result?.average shouldBe 5000.0.meters
            result?.min shouldBe 1000.0.meters
            result?.max shouldBe 9000.0.meters
        }
    }

    // ==========================================
    // 🏠 房间 7：测试 ensureValidAirQuality (空气质量数据清洗)
    // ==========================================
    @Nested
    inner class EnsureValidAirQualityTests {

        @Test
        fun `returns empty map when input is empty`() = runTest {
            // 场景 1：如果没传数据，返回空 Map，不应该崩溃
            val result = ensureValidAirQuality(emptyMap())

            result shouldBe emptyMap()
        }

        @Test
        fun `keeps valid air quality data intact`() = runTest {
            // 场景 2：如果全是合法数据，洗完之后应该原封不动
            val date1 = Date(1000)
            val validAq = AirQuality(
                pM25 = 15.0.microgramsPerCubicMeter, // 合法的 PM2.5 浓度
                o3 = 50.0.microgramsPerCubicMeter    // 合法的 臭氧 浓度
            )
            val input = mapOf(date1 to validAq)

            val result = ensureValidAirQuality(input)

            // 验证：Map 里的元素没有发生改变
            result[date1] shouldBe validAq
        }

        @Test
        fun `filters out invalid fields using toValid`() = runTest {
            // 场景 3：包含非法数据（如负数浓度），toValid() 应该发挥作用把它变成 null
            val date2 = Date(2000)
            val invalidAq = AirQuality(
                pM25 = (-10.0).microgramsPerCubicMeter, // ❌ 非法：污染物浓度不可能为负数
                o3 = 40.0.microgramsPerCubicMeter       // ✅ 合法
            )
            val input = mapOf(date2 to invalidAq)

            val result = ensureValidAirQuality(input)

            // 验证：
            // 1. 依然保留了这个日期的记录
            result.containsKey(date2) shouldBe true
            // 2. 负数的 PM2.5 被清洗掉了（变成 null）
            result[date2]?.pM25 shouldBe null
            // 3. 合法的 O3 被成功保留下来了
            result[date2]?.o3 shouldBe 40.0.microgramsPerCubicMeter
        }

        @Test
        fun `processes multiple days correctly`() = runTest {
            // 场景 4：测试 Map 里的遍历逻辑，确保每一天都被处理了
            val date1 = Date(1000)
            val date2 = Date(2000)

            val input = mapOf(
                date1 to AirQuality(pM25 = 20.0.microgramsPerCubicMeter),
                date2 to AirQuality(pM25 = (-5.0).microgramsPerCubicMeter) // 含有非法数据
            )

            val result = ensureValidAirQuality(input)

            result.size shouldBe 2
            result[date1]?.pM25 shouldBe 20.0.microgramsPerCubicMeter
            result[date2]?.pM25 shouldBe null // 第二天的非法数据被清洗
        }
    }
}
