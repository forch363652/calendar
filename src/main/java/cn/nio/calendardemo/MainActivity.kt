package cn.nio.calendardemo

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import cn.nio.calendardemo.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
//        // 获取节假日数据（实际应用中可能从网络或数据库获取）
//        val holidayData = mapOf(
//            "2025-10-01" to LunarCalendarDialog.HolidayInfo("国庆", false),
//            "2025-10-06" to LunarCalendarDialog.HolidayInfo("中秋节", true),
//            "2026-01-01" to LunarCalendarDialog.HolidayInfo("元旦", true),
//            "2026-02-19" to LunarCalendarDialog.HolidayInfo("春节", true),
//            // 更多节假日数据...
//        )
class MainActivity : AppCompatActivity() {
    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!



    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(_binding?.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    fun initView(){
        // 获取排班数据
        val scheduleData = mapOf(
            "2026-01-05" to LunarCalendarDialog.ScheduleInfo("早班", "08:00-16:00"),
            "2026-01-06" to LunarCalendarDialog.ScheduleInfo("中班", "16:00-24:00"),
            // 更多排班数据...
        )

        // 显示日历弹窗
        val dialog = LunarCalendarDialog(
            context = this,
            listener = object : LunarCalendarDialog.OnDateRangeSelectedListener {
                override fun onDateRangeSelected(startDate: Date, endDate: Date) {
                    // 处理选择的日期范围
                    val format = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
                    Toast.makeText(
                        this@MainActivity,
                        "开始日期: ${format.format(startDate)}\n结束日期: ${format.format(endDate)}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            scheduleData = scheduleData
        )
        binding.calendarButton.setOnClickListener {
            dialog.show()
        }
    }

}