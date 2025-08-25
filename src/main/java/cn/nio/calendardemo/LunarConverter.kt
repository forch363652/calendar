package cn.nio.calendardemo

import java.util.Calendar

object LunarConverter {
    //农历信息组
    // 修正后的农历年份信息数组（1900-2100）
    private val lunarInfo = longArrayOf(
        0x04bd8L,
        0x04ae0L,
        0x0a570L,
        0x054d5L,
        0x0d260L,
        0x0d950L,
        0x16554L,
        0x056a0L,
        0x09ad0L,
        0x055d2L,
        0x04ae0L,
        0x0a5b6L,
        0x0a4d0L,
        0x0d250L,
        0x1d255L,
        0x0b540L,
        0x0d6a0L,
        0x0ada2L,
        0x095b0L,
        0x14977L,
        0x04970L,
        0x0a4b0L,
        0x0b4b5L,
        0x06a50L,
        0x06d40L,
        0x1ab54L,
        0x02b60L,
        0x09570L,
        0x052f2L,
        0x04970L,
        0x06566L,
        0x0d4a0L,
        0x0ea50L,
        0x06e95L,
        0x05ad0L,
        0x02b60L,
        0x186e3L,
        0x092e0L,
        0x1c8d7L,
        0x0c950L,
        0x0d4a0L,
        0x1d8a6L,
        0x0b550L,
        0x056a0L,
        0x1a5b4L,
        0x025d0L,
        0x092d0L,
        0x0d2b2L,
        0x0a950L,
        0x0b557L,
        0x06ca0L,
        0x0b550L,
        0x15355L,
        0x04da0L,
        0x0a5d0L,
        0x14573L,
        0x052d0L,
        0x0a9a8L,
        0x0e950L,
        0x06aa0L,
        0x0aea6L,
        0x0ab50L,
        0x04b60L,
        0x0aae4L,
        0x0a570L,
        0x05260L,
        0x0f263L,
        0x0d950L,
        0x05b57L,
        0x056a0L,
        0x096d0L,
        0x04dd5L,
        0x04ad0L,
        0x0a4d0L,
        0x0d4d4L,
        0x0d250L,
        0x0d558L,
        0x0b540L,
        0x0b5a0L,
        0x195a6L,
        0x095b0L,
        0x049b0L,
        0x0a974L,
        0x0a4b0L,
        0x0b27aL,
        0x06a50L,
        0x06d40L,
        0x0af46L,
        0x0ab60L,
        0x09570L,
        0x04af5L,
        0x04970L,
        0x064b0L,
        0x074a3L,
        0x0ea50L,
        0x06b58L,
        0x055c0L,
        0x0ab60L,
        0x096d5L,
        0x092e0L,
        0x0c960L,
        0x0d954L,
        0x0d4a0L,
        0x0da50L,
        0x07552L,
        0x056a0L,
        0x0abb7L,
        0x025d0L,
        0x092d0L,
        0x0cab5L,
        0x0a950L,
        0x0b4a0L,
        0x0baa4L,
        0x0ad50L,
        0x055d9L,
        0x04ba0L,
        0x0a5b0L,
        0x15176L,
        0x052b0L,
        0x0a930L,
        0x07954L,
        0x06aa0L,
        0x0ad50L,
        0x05b52L,
        0x04b60L,
        0x0a6e6L,
        0x0a4e0L,
        0x0d260L,
        0x0ea65L,
        0x0d530L,
        0x05aa0L,
        0x076a3L,
        0x096d0L,
        0x04bd7L,
        0x04ad0L,
        0x0a4d0L,
        0x1d0b6L,
        0x0d250L,
        0x0d520L,
        0x0dd45L,
        0x0b5a0L,
        0x056d0L,
        0x055b2L,
        0x049b0L,
        0x0a577L,
        0x0a4b0L,
        0x0aa50L,
        0x1b255L,
        0x06d20L,
        0x0ada0L,
        0x14b63L,
        0x09370L,
        0x049f0L,
        0x0a570L,
        0x05460L,
        0x0d160L,
        0x0e968L,
        0x0d520L,
        0x0daa0L,
        0x16aa6L, // 2000-2009
        0x056d0L,
        0x04ae0L,
        0x0a9d4L,
        0x0a2d0L,
        0x0d150L,
        0x0f252L,
        0x0d520L,
        0x0d5a0L,
        0x0b5a0L,
        0x0b6a6L, // 2010-2019
        0x096d0L,
        0x092b0L,
        0x0a9b8L,
        0x0a4b0L,
        0x0b25aL,
        0x06a50L,
        0x06d40L,
        0x0af46L,
        0x0ab60L,
        0x09570L, // 2020-2029
        0x04af5L,
        0x04970L,
        0x064b0L,
        0x074a3L,
        0x0ea50L,
        0x06b58L,
        0x055c0L,
        0x0ab60L,
        0x096d5L,
        0x092e0L, // 2030-2039
        0x0c960L,
        0x0d954L,
        0x0d4a0L,
        0x0da50L,
        0x07552L,
        0x056a0L,
        0x0abb7L,
        0x025d0L,
        0x092d0L,
        0x0cab5L, // 2040-2049
        0x0a950L,
        0x0b4a0L,
        0x0baa4L,
        0x0ad50L,
        0x055d9L,
        0x04ba0L,
        0x0a5b0L,
        0x15176L,
        0x052b0L,
        0x0a930L, // 2050-2059
        0x07954L,
        0x06aa0L,
        0x0ad50L,
        0x05b52L,
        0x04b60L,
        0x0a6e6L,
        0x0a4e0L,
        0x0d260L,
        0x0ea65L,
        0x0d530L, // 2060-2069
        0x05aa0L,
        0x076a3L,
        0x096d0L,
        0x04bd7L,
        0x04ad0L,
        0x0a4d0L,
        0x1d0b6L,
        0x0d250L,
        0x0d520L,
        0x0dd45L, // 2070-2079
        0x0b5a0L,
        0x056d0L,
        0x055b2L,
        0x049b0L,
        0x0a577L,
        0x0a4b0L,
        0x0aa50L,
        0x1b255L,
        0x06d20L,
        0x0ada0L, // 2080-2089
        0x14b63L,
        0x09370L,
        0x049f0L,
        0x0a570L,
        0x05460L,
        0x0d160L,
        0x0e968L,
        0x0d520L,
        0x0daa0L,
        0x16aa6L, // 2090-2099
        0x056d0L,
        0x04ae0L,
        0x0a9d4L // 2100
    )

    // 农历月份名称
    private val lunarMonthNames = arrayOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月"
    )

    // 农历日名称
    private val lunarDayNames = arrayOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    // 生肖名称
    private val zodiacNames = arrayOf(
        "猴", "鸡", "狗", "猪", "鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊"
    )

    // 天干
    private val heavenlyStems = arrayOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")

    // 地支
    private val earthlyBranches =
        arrayOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")

    // 基准日期：1900年1月31日（农历正月初一）
    private val baseDate = Calendar.getInstance().apply {
        set(1900, Calendar.JANUARY, 31)
    }

    /**
     * 将阳历日期转换为农历日期
     * @param year 阳历年份 (1900-2100)
     * @param month 阳历月份 (1-12)
     * @param day 阳历日期
     * @return 农历日期字符串
     */
    fun solarToLunar(year: Int, month: Int, day: Int): String {
        require(year in 1900..2100) { "年份超出范围(1900-2100)" }
        require(month in 1..12) { "月份无效" }
        require(day in 1..31) { "日期无效" }

        val inputDate = Calendar.getInstance().apply {
            set(year, month - 1, day)
        }

        // 计算天数差
        val daysDiff = daysBetween(baseDate, inputDate)

        // 农历年计算
        var lunarYear = 1900
        var daysRemaining = daysDiff
        while (daysRemaining > 0) {
            val daysInYear = getLunarYearDays(lunarYear)
            if (daysRemaining < daysInYear) break
            daysRemaining -= daysInYear
            lunarYear++
        }

        // 农历月日计算
        val leapMonth = getLeapMonth(lunarYear)
        val months = getLunarMonths(lunarYear)

        var lunarMonth = 0
        var daysCount = daysRemaining
        for (i in months.indices) {
            val daysInMonth = months[i]
            if (daysCount < daysInMonth) {
                lunarMonth = i
                break
            }
            daysCount -= daysInMonth
        }

        val lunarDay = daysCount + 1
        val isLeap = leapMonth > 0 && lunarMonth == leapMonth

        // 构建结果字符串
        return buildLunarDateString(lunarYear, lunarMonth, lunarDay, leapMonth, isLeap)
    }

    // 计算两个日期之间的天数差
    private fun daysBetween(start: Calendar, end: Calendar): Int {
        val diffMillis = end.timeInMillis - start.timeInMillis
        return (diffMillis / (24 * 60 * 60 * 1000)).toInt()
    }

    // 获取农历年的总天数
    private fun getLunarYearDays(year: Int): Int {
        val months = getLunarMonths(year)
        return months.sum()
    }

    // 获取闰月月份（0表示无闰月）
    private fun getLeapMonth(year: Int): Int {
        return (lunarInfo[year - 1900] and 0xf).toInt()
    }

    // 获取农历年所有月份的天数（正序存储：0=正月）
    private fun getLunarMonths(year: Int): IntArray {
        val yearData = lunarInfo[year - 1900]
        val leapMonth = getLeapMonth(year)
        val monthCount = if (leapMonth > 0) 13 else 12

        val months = IntArray(monthCount)
        var monthData = (yearData shr 4) and 0xFFF  // 获取12个月的大小月信息

        // 正序存储：0=正月
        for (i in 0 until 12) {
            // 取最高位判断月份天数
            months[i] = if (monthData and 0x800 != 0L) 30 else 29
            monthData = (monthData shl 1) and 0xFFF  // 左移并保持12位
        }

        // 处理闰月
        if (leapMonth > 0) {
            // 闰月天数由第16位决定 (0x10000)
            val leapMonthSize = if (yearData and 0x10000 != 0L) 30 else 29

            // 在闰月位置插入闰月
            for (i in monthCount - 1 downTo leapMonth) {
                months[i] = months[i - 1]
            }
            months[leapMonth] = leapMonthSize
        }

        return months
    }

    // 修复月份索引计算
    private fun buildLunarDateString(
        year: Int,
        monthIndex: Int,
        day: Int,
        leapMonth: Int,
        isLeap: Boolean,
    ): String {
        // 干支年份计算（修正算法）
        val stemIndex = (year - 4) % 10
        val branchIndex = (year - 4) % 12
        val stemBranch = heavenlyStems[stemIndex] + earthlyBranches[branchIndex]

        // 生肖计算
        val zodiac = zodiacNames[year % 12]

        // 修复月份索引问题
        val monthName = when {
            isLeap -> "闰" + lunarMonthNames[leapMonth - 1]
            else -> {
                // 调整非闰月的月份索引
                val adjustedIndex = if (leapMonth > 0 && monthIndex > leapMonth) {
                    monthIndex - 1
                } else {
                    monthIndex
                }
                lunarMonthNames[adjustedIndex]
            }
        }

        // 日期处理
        val dayName = lunarDayNames[day - 1]

        return "$stemBranch($zodiac)年 $monthName$dayName"
    }

    fun getLunarDateString(calendar: Calendar): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1 // 注意Calendar的月份是从0开始的
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        println("今天阳历是: $year 年$month 月$day 日")
        val lunarDate = solarToLunar(year, month, day)
        println("对应的农历是: $lunarDate")
        val lunarDateArrayEnd = lunarDate.split(" ")[1]
        val dayName = lunarDateArrayEnd.substring(lunarDateArrayEnd.indexOf("月") + 1)
        if (dayName == "初一") {
            return lunarDateArrayEnd.substring(0, lunarDateArrayEnd.indexOf("月") + 1)
        }
        return dayName
    }
}

// 测试用例
fun main() {
    // 测试2025年8月14日
    println("2025-08-14: " + LunarConverter.solarToLunar(2025, 8, 14))  // 乙巳(蛇)年 闰六月廿一
    println("2026-02-09: " + LunarConverter.solarToLunar(2026, 2, 9))  //

    println("2026-03-01: " + LunarConverter.solarToLunar(2026, 3, 1)) // 癸卯(兔)年 闰二月初一

    // 测试2023年闰二月后
    println("2023-04-20: " + LunarConverter.solarToLunar(2023, 4, 20)) // 癸卯(兔)年 三月初一

    // 测试2024年春节
    println("2024-02-10: " + LunarConverter.solarToLunar(2024, 2, 10)) // 甲辰(龙)年 正月初一

    // 测试2000年春节
    println("2000-02-05: " + LunarConverter.solarToLunar(2000, 2, 5))  // 庚辰(龙)年 正月初一
}