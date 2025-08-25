package cn.nio.calendardemo

import android.util.Log
import cn.nio.calendardemo.network.HolidayNetWork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okio.IOException
import org.json.JSONObject
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * @desc 功能描述
 * @Author Developer
 * @Date 2025/7/31-13:25
 */
object LunarCalendarNetUtil {
    private const val TAG = "HolidayUtils"
    private const val HOLIDAY_API_URL = "https://timor.tech/api/holiday/year/"

    // 初始化OkHttpClient（设置超时、支持HTTPS）
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS) // 连接超时
        .readTimeout(10, TimeUnit.SECONDS)    // 读取超时
        .build()
//    private fun fetchHolidayData(date: Date): LunarCalendarDialog.HolidayInfo? {
//        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
//        val url = "https://timor.tech/api/holiday/info/${sdf.format(date)}"
//        return try {
//            // 发起网络请求（需异步执行，此处简化）
//            val response = URL(url).readText()
//            val json = JSONObject(response)
//            val data = json.getJSONObject("holiday")
//            if (!data.isNull("holiday")) {
//                LunarCalendarDialog.HolidayInfo(
//                    name = data.getString("name"),
//                    isHoliday = data.getBoolean("holiday")
//                )
//            } else {
//                null
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//            null // 处理异常（如网络失败返回默认值）
//        }
//    }

    /**
     * 使用OkHttp获取当年节假日（协程版，支持取消）
     */
    suspend fun fetchYearHolidayMap(year:Int): Map<String, LunarCalendarDialog.HolidayInfo> =
        suspendCancellableCoroutine { continuation ->
            val url = "$HOLIDAY_API_URL$year"
            Log.d(TAG, "请求节假日：$url")
            val request = Request.Builder()
                .url(url)
                .addHeader(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
                ) // 模拟 Chrome 浏览器
                .addHeader("Content-Type", "application/json") // 新增该头
                .build()


            val call = okHttpClient.newCall(request)
            // 取消请求时回调
            continuation.invokeOnCancellation {
                call.cancel()
            }

            // 发起异步请求
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e(TAG, "请求失败：${e.message}")
                    if (!continuation.isCancelled) {
                        continuation.resumeWithException(e) // 传递异常到协程
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        if (response.isSuccessful) {
                            val responseBody = response.body?.string() ?: ""
                            Log.d(TAG, "请求成功：$responseBody")
                            val holidayMap = parseHolidayResponse(responseBody)
                            continuation.resume(holidayMap) // 成功返回结果
                        } else {
                            val errorMsg = "请求失败，状态码：${response.code}"
                            Log.e(TAG, errorMsg)
                            continuation.resumeWithException(IOException(errorMsg))
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "解析失败：${e.message}")
                        continuation.resumeWithException(e)
                    } finally {
                        response.close() // 关闭响应体
                    }
                }
            })
        }

    /**
     * 解析接口返回的JSON为Map<String, HolidayInfo>
     *     包含当年所有节假日的列表（键为 "yyyy-MM-dd"，值为 HolidayInfo）
     */
    private fun parseHolidayResponse(json: String): Map<String, LunarCalendarDialog.HolidayInfo> {
        val holidayMap = mutableMapOf<String, LunarCalendarDialog.HolidayInfo>()
        val jsonObject = JSONObject(json)

        // 检查接口返回状态（code=0 表示成功）
        if (jsonObject.getInt("code") == 0) {
           val data = jsonObject.getJSONObject("holiday")
            data.keys().forEachRemaining { key ->
                val dayObj = data.getJSONObject(key)
                val date = dayObj.getString("date") // 格式：yyyy-MM-dd
                val name = dayObj.getString("name")
                val isHoliday = dayObj.getBoolean("holiday") // 是否为法定节假日
                holidayMap[date] = LunarCalendarDialog.HolidayInfo(name, isHoliday)
            }
        } else {
            Log.e(TAG, "接口返回错误：${jsonObject.getString("msg")}")
        }
        return holidayMap
    }
}