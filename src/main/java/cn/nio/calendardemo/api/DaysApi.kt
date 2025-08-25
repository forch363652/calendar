package cn.nio.calendardemo.api

import cn.nio.calendardemo.data.HolidayResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 *
 * @author forchan
 * create at 请求$ $
 */

interface DaysApi {
    @GET("holiday/year")
    suspend fun queryDays(@Query("year")year: Int): HolidayResponse
}