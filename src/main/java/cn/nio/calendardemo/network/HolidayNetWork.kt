package cn.nio.calendardemo.network

import android.util.Log
import cn.nio.calendardemo.LunarCalendarDialog
import cn.nio.calendardemo.api.DaysApi
import cn.nio.calendardemo.http.NetServiceCreator
import org.json.JSONObject

/**
 *
 * @author forchan
 * create at $ $
 */
object HolidayNetWork {
    //创建DaysApi接口的动态代理对象
    private val DaysService = NetServiceCreator.create(DaysApi::class.java)

    suspend fun queryDays(year: Int) = DaysService.queryDays(year)


    /**
     * 解析接口返回的JSON为Map<String, HolidayInfo>
     *     包含当年所有节假日的列表（键为 "yyyy-MM-dd"，值为 HolidayInfo）
     */
    fun parseHolidayResponse(data: JSONObject): Map<String, LunarCalendarDialog.HolidayInfo> {
        val holidayMap = mutableMapOf<String, LunarCalendarDialog.HolidayInfo>()
        data.keys().forEachRemaining { key ->
            val dayObj = data.getJSONObject(key)
            val date = dayObj.getString("date") // 格式：yyyy-MM-dd
            val name = dayObj.getString("name")
            val isHoliday = dayObj.getBoolean("holiday") // 是否为法定节假日
            holidayMap[date] = LunarCalendarDialog.HolidayInfo(name, isHoliday)
        }
        return holidayMap
    }

}