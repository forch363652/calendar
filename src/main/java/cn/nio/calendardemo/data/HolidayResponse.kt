package cn.nio.calendardemo.data

import com.google.gson.annotations.SerializedName

/**
 *
 * @author forchan
 * create at 创建数据模型类$ $
 */

data class HolidayResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("holiday")
    val holiday: Map<String, HolidayInfo>? = null,

    @SerializedName("msg")
    val message: String? = null
)


data class HolidayInfo(
    @SerializedName("name")
    val name: String,

    @SerializedName("holiday")
    val isHoliday: Boolean,

    @SerializedName("wage")
    val wage: Int? = null,

    @SerializedName("date")
    val date: String,

    @SerializedName("rest")
    val rest: Int? = null
)