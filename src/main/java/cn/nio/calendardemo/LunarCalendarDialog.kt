package cn.nio.calendardemo

/**
 * @desc 功能描述
 * @Author Developer
 * @Date 2025/7/31-10:38
 */

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cn.nio.calendardemo.databinding.DialogLunarCalendarBinding
import cn.nio.calendardemo.network.HolidayNetWork
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.core.graphics.drawable.toDrawable
import cn.nio.calendardemo.databinding.ItemDayBinding
import cn.nio.calendardemo.item.HiAdapter
import cn.nio.calendardemo.item.MonthDataItem

class LunarCalendarDialog(
    context: Context,
    private val listener: OnDateRangeSelectedListener,
    private val initialStartDate: Date? = null,
    private var holidays: String? = null,
    private val initialEndDate: Date? = null,
    private val scheduleData: Map<String, ScheduleInfo>? = null,
) : Dialog(context, R.style.CalendarDialogStyle) {
    private val holidayData: MutableMap<String, HolidayInfo> by lazy {
        mutableMapOf()
    }
    private lateinit var binding: DialogLunarCalendarBinding
    //表示当前月份的Calendar
    private val currentMonthCal = Calendar.getInstance()
    private val today = Calendar.getInstance()
    // 原来的适配器（已注释，使用HiAdapter替代）
    // private val monthsAdapter = MonthsAdapter { dayData -> onDaySelected(dayData) }
    
    // 新的HiAdapter适配器
    private val monthsAdapter = HiAdapter(context)
    private val visibleMonths = mutableListOf<MonthData>()
    //选择当前的时间
    private var startDate: Calendar? =
        initialStartDate?.let { Calendar.getInstance().apply { time = it } }
    //选择的当前时间
    private var endDate: Calendar? =
        initialEndDate?.let { Calendar.getInstance().apply { time = it } }
    private var isDragging = false
    private var dragStartY = 0f
    private var totalDragDistance = 0f
    private val dragThreshold = 100f // 滑动阈值，达到此值触发月份切换

    interface OnDateRangeSelectedListener {
        fun onDateRangeSelected(startDate: Date, endDate: Date)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 设置对话框属性
        window?.apply {
            requestFeature(Window.FEATURE_NO_TITLE)
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        }
        binding = DialogLunarCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initMonthsData()
        setupRecyclerView()
        setupListeners()
        // 启动协程获取当年节假日数据
        CoroutineScope(Dispatchers.Main).launch {
            val year = Calendar.getInstance().get(Calendar.YEAR)
             try {
                val response = HolidayNetWork.queryDays(year)
                Log.d("HolidayNetWorkxxx", "year: $year")
                if (response.code == 0 && !response.holiday.isNullOrEmpty()){
                    val result = response.holiday
                    result.forEach {
                        key, value ->
                        val data = value.date
                        val name = value.name
                        val isHoliday = value.isHoliday
                        holidayData[data] = HolidayInfo(name, isHoliday)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                mutableMapOf<String, HolidayInfo>()
            }
            initMonthsData() // 重新初始化月份数据，应用新的节假日
            // 使用HiAdapter更新数据（已在initMonthsData中调用）
            // monthsAdapter.notifyDataSetChanged() // 刷新UI
        }
    }
    /**
     *
     * @author forchan
     * create at 2025-08-21 17:09
     * description:
     * 这段代码的功能是设置对话框的窗口属性：
     * 调用父类的onStart方法
     * 设置窗口宽度为屏幕宽度（MATCH_PARENT）
     * 设置窗口高度为自适应内容高度（WRAP_CONTENT）
     * 设置窗口位置在屏幕底部（BOTTOM）
     * 这样确保了日历对话框以底部弹出的形式全宽显示。
     */
    override fun onStart() {
        super.onStart()
        window?.apply {
            attributes = attributes.apply {
                width = WindowManager.LayoutParams.MATCH_PARENT
                height = WindowManager.LayoutParams.WRAP_CONTENT
                gravity = Gravity.BOTTOM
            }
        }
    }


    //初始化界面
    private fun initView() {
        // 初始化星期标题
        val weekTitles = listOf("日", "一", "二", "三", "四", "五", "六")
        binding.weekContainer.removeAllViews()
        weekTitles.forEach { title ->
            val textView = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                text = title
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(context, R.color.week_title_text))
                textSize = 14f
                setPadding(0, 16, 0, 16)
            }
            binding.weekContainer.addView(textView)
        }
    }


    /**
     * 初始化月份数据
     * 该方法用于初始化当前月份以及前后几个月份的数据，用于在日历视图中显示。
     * 默认显示过去1个月和未来6个月的数据，总共8个月的数据。
     * 每个月份的数据通过generateMonthData方法生成并添加到visibleMonths列表中。
     */
    private fun initMonthsData() {
        visibleMonths.clear()

        // 初始化当前月和未来几个月的数据
        for (i in -1..6) { // 显示过去1个月和未来6个月
            val monthCal = (currentMonthCal.clone() as Calendar).apply {
                add(Calendar.MONTH, i)
            }
            visibleMonths.add(generateMonthData(monthCal))
        }
        
        // 更新HiAdapter的数据项
        updateMonthsDataItems()
    }

    /**
     * 生成指定月份的日期数据
     *
     * 该函数根据传入的Calendar对象生成一个完整的月份数据，包括当前月的所有日期，
     * 以及前后月份的部分日期（用于填充日历视图的首尾空白）
     *
     * @param calendar 指定月份的Calendar对象
     * @return MonthData 包含年份、月份和该月所有日期数据的MonthData对象
     */
    private fun generateMonthData(calendar: Calendar): MonthData {
        val monthCalendar = calendar.clone() as Calendar
        monthCalendar.set(Calendar.DAY_OF_MONTH, 1)

        val month = monthCalendar.get(Calendar.MONTH)
        val year = monthCalendar.get(Calendar.YEAR)
        //这行代码的作用是获取当前月份的实际天数。具体来说：
        //Calendar.DAY_OF_MONTH 表示一个月中的日期字段（也就是一个月中的第几天）
        //getActualMaximum 方法会根据当前 Calendar 对象设置的年份和月份，返回该月的最大天数
        val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val firstDayOfWeek = monthCalendar.get(Calendar.DAY_OF_WEEK)

        val days = mutableListOf<DayData>()

        // 添加上个月的占位日期
        for (i in 1 until firstDayOfWeek) {
            val placeholderCal = (monthCalendar.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, -firstDayOfWeek + i)
            }
            days.add(
                DayData(
                    date = placeholderCal.time,
                    dayOfMonth = placeholderCal.get(Calendar.DAY_OF_MONTH),
                    isCurrentMonth = false,
                    isToday = isSameDay(placeholderCal, today),
                    isSelected = false,
                    isStartDate = false,
                    isEndDate = false,
                    isInRange = false,
                    lunarDate = getLunarDate(placeholderCal),
                    holiday = getHoliday(placeholderCal),
                    schedule = getSchedule(placeholderCal)
                )
            )
        }

        // 添加当前月的日期
        for (day in 1..daysInMonth) {
            val dayCal = (monthCalendar.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, day)
            }
            val isSelected = startDate?.let { isSameDay(dayCal, it) } ?: false ||
                    endDate?.let { isSameDay(dayCal, it) } ?: false
            val isStartDate = startDate?.let { isSameDay(dayCal, it) } ?: false
            val isEndDate = endDate?.let { isSameDay(dayCal, it) } ?: false
            val isInRange = isDateInRange(dayCal)

            days.add(
                DayData(
                    date = dayCal.time,
                    dayOfMonth = day,
                    isCurrentMonth = true,
                    isToday = isSameDay(dayCal, today),
                    isSelected = isSelected,
                    isStartDate = isStartDate,
                    isEndDate = isEndDate,
                    isInRange = isInRange,
                    //这里计算的农历日期是使用LunarConverter类中的getLunarDateString方法
                    lunarDate = getLunarDate(dayCal),
                    holiday = getHoliday(dayCal),
                    schedule = getSchedule(dayCal)
                )
            )
        }

        // 添加下个月的占位日期
        val remainingDays = 42 - days.size // 6行7列 = 42个单元格
        if (remainingDays > 0 && remainingDays < 7) {
            for (i in 1..remainingDays) {
                val placeholderCal = (monthCalendar.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, daysInMonth + i)
                }
                days.add(
                    DayData(
                        date = placeholderCal.time,
                        dayOfMonth = placeholderCal.get(Calendar.DAY_OF_MONTH),
                        isCurrentMonth = false,
                        isToday = isSameDay(placeholderCal, today),
                        isSelected = false,
                        isStartDate = false,
                        isEndDate = false,
                        isInRange = false,
                        lunarDate = getLunarDate(placeholderCal),
                        holiday = getHoliday(placeholderCal),
                        schedule = getSchedule(placeholderCal)
                    )
                )
            }
        }

        return MonthData(
            year = year,
            month = month,
            days = days
        )
    }

    private fun getLunarDate(calendar: Calendar): String {
        // 这里应该调用农历计算库，简化示例使用固定值
        return LunarConverter.getLunarDateString(calendar)
    }

    private fun getHoliday(calendar: Calendar): HolidayInfo? {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(calendar.time)
        return holidayData?.get(dateStr)
    }

    private fun getSchedule(calendar: Calendar): ScheduleInfo? {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(calendar.time)
        return scheduleData?.get(dateStr)
    }

    private fun setupRecyclerView() {
        binding.monthsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = monthsAdapter
        }
        
        // 初始化HiAdapter的月份数据项
        updateMonthsDataItems()
    }

    private fun setupListeners() {
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnConfirm.setOnClickListener {
            startDate?.let { sDate ->
                endDate?.let { eDate ->
                    if (sDate.time <= eDate.time) {
                        listener.onDateRangeSelected(sDate.time, eDate.time)
                        dismiss()
                    }
                }
            }
        }

        binding.swipeArea.setOnTouchListener { _, event ->
            // 根据触摸事件的动作类型进行不同处理
            when (event.action) {
                // 当用户首次触摸屏幕时
                MotionEvent.ACTION_DOWN -> {
                    // 记录触摸点的Y坐标作为起始位置
                    dragStartY = event.y
                    // 重置累计滑动距离
                    totalDragDistance = 0f
                    // 标记为未开始拖拽状态
                    isDragging = false
                }

                // 当用户在屏幕上移动手指时
                MotionEvent.ACTION_MOVE -> {
                    // 计算从起始点到当前点的Y轴位移
                    val dy = event.y - dragStartY
                    // 累计滑动的总距离（取绝对值）
                    totalDragDistance += Math.abs(dy)
                    // 如果累计滑动距离超过阈值，认为用户想要切换月份
                    if (totalDragDistance > dragThreshold) {
                        // 标记为正在拖拽状态
                        isDragging = true
                        // 处理月份切换逻辑
                        if (dy > 0) {
                            // 向下滑动，加载下一个月
                            loadNextMonth()
                        } else {
                            // 向上滑动，加载上一个月
                            loadPreviousMonth()
                        }
                        // 更新起始点为当前点，准备下一次滑动检测
                        dragStartY = event.y
                        // 重置累计距离
                        totalDragDistance = 0f
                    }
                }
            }
            // 返回true表示消费了这个触摸事件
            return@setOnTouchListener true
        }
    }

    private fun loadNextMonth() {
        val lastMonth = visibleMonths.last()
        val nextMonthCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, lastMonth.year)
            set(Calendar.MONTH, lastMonth.month)
            add(Calendar.MONTH, 1)
        }
        visibleMonths.removeAt(0)
        visibleMonths.add(generateMonthData(nextMonthCal))
        
        // 使用HiAdapter更新数据
        updateMonthsDataItems()
        
        // 原来的更新方式（已注释）
        // monthsAdapter.notifyDataSetChanged()
    }

    private fun loadPreviousMonth() {
        val firstMonth = visibleMonths.first()
        val prevMonthCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, firstMonth.year)
            set(Calendar.MONTH, firstMonth.month)
            add(Calendar.MONTH, -1)
        }
        visibleMonths.removeAt(visibleMonths.size - 1)
        visibleMonths.add(0, generateMonthData(prevMonthCal))
        
        // 使用HiAdapter更新数据
        updateMonthsDataItems()
        
        // 原来的更新方式（已注释）
        // monthsAdapter.notifyDataSetChanged()
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
    }

    private fun isDateInRange(date: Calendar): Boolean {
        val start = startDate ?: return false
        val end = endDate ?: return false

        val actualStart = if (start.timeInMillis <= end.timeInMillis) start else end
        val actualEnd = if (start.timeInMillis <= end.timeInMillis) end else start

        // 包含开始和结束日期（允许同一天）
        return date.timeInMillis >= actualStart.timeInMillis
                && date.timeInMillis <= actualEnd.timeInMillis
    }



    //选中事件
    private fun onDaySelected(dayData: DayData) {
        val selectedCal = Calendar.getInstance().apply { time = dayData.date }
        val selectedTime = selectedCal.timeInMillis

        when {
            // 情况1：未选择任何日期 → 当前日期设为开始时间
            startDate == null && endDate == null -> {
                startDate = selectedCal
            }
            // 情况2：已选择开始时间但未选择结束时间
            startDate != null && endDate == null -> {
                val start_time = startDate!!.timeInMillis

                if (selectedTime >= start_time) {
                    // 选中日期 ≥ 开始日期 → 设为结束时间（正常顺序）
                    endDate = selectedCal
                } else {
                    // 选中日期 < 开始日期 → 交换：当前日期为开始，原开始为结束
                    endDate = startDate
                    startDate = selectedCal
                }
            }
            // 情况3：已选择完整区间（开始和结束都存在）
            startDate != null && endDate != null -> {
                // 重置选择，将当前日期设为新的开始时间
                startDate = selectedCal
                endDate = null
            }
        }

        // 刷新所有月份数据
        refreshAllMonthsData()
    }

    /**
     * 手动设置开始和结束日期并刷新UI
     * @param start 新的开始日期（可为null，清除选择）
     * @param end 新的结束日期（可为null，清除选择）
     */
    fun setDateRange(start: Date?, end: Date?) {
        // 转换Date为Calendar对象
        startDate = start?.let {
            Calendar.getInstance().apply { time = it }
        }
        endDate = end?.let {
            Calendar.getInstance().apply { time = it }
        }

        // 确保开始日期始终不小于结束日期（符合业务逻辑）
        if (startDate != null && endDate != null) {
            if (startDate!!.timeInMillis < endDate!!.timeInMillis) {
                // 交换开始和结束日期
                val temp = startDate
                startDate = endDate
                endDate = temp
            }
        }

        // 刷新所有月份数据和UI
        refreshAllMonthsData()
    }

    private fun refreshAllMonthsData() {
        //刷新一下所有的时间段
        visibleMonths.forEachIndexed { index, monthData ->
            visibleMonths[index] = updateMonthData(monthData)
        }
        
        // 使用HiAdapter更新数据
        updateMonthsDataItems()
        
        // 原来的更新方式（已注释）
        // monthsAdapter.notifyDataSetChanged()
    }

    private fun updateMonthData(monthData: MonthData): MonthData {
        //updateDays = monthData.days.map{
        // val dayCal = Calendar.getInstance().apply { time = day.date }
        //val isSelected = startDate?.let { isSameDay(dayCal, it) } ?: false || endDate?.let{isSameDay(dayCal,it)}?:false
        // }
        //开始更新日期,通过这个数据结构l
        val updatedDays = monthData.days.map { day ->
            val dayCal = Calendar.getInstance().apply { time = day.date }
            //如果被选中的话
            val isSelected = startDate?.let { isSameDay(dayCal, it) } ?: false ||
                    endDate?.let { isSameDay(dayCal, it) } ?: false
            //是否有选中同一天？
            val isStartDate = startDate?.let { isSameDay(dayCal, it) } ?: false
            val isEndDate = endDate?.let { isSameDay(dayCal, it) } ?: false
            val isInRange = isDateInRange(dayCal)
            //选中的范围
            day.copy(
                isSelected = isSelected,
                isStartDate = isStartDate,
                isEndDate = isEndDate,
                isInRange = isInRange
            )
        }

        return monthData.copy(days = updatedDays)
    }

    //月份的适配器
//    inner class MonthsAdapter(
//        private val onDaySelected: (DayData) -> Unit
//    ) : RecyclerView.Adapter<MonthViewHolder>() {
//        //创建月视图容器
//        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthViewHolder {
////            val view =
////                //获取item_month的布局
////                LayoutInflater.from(parent.context).inflate(R.layout.item_month, parent, false)
//            val binding = ItemMonthBinding.inflate(LayoutInflater.from(parent.context), parent, false)
//            return MonthViewHolder(binding) { dayData ->
//                onDaySelected(dayData)
//            }
//        }
//
//
//        //将月份数据绑定到视图
//        override fun onBindViewHolder(holder: MonthViewHolder, position: Int) {
//            holder.bind(visibleMonths[position])
//        }
//
//        //返回月份总数
//        override fun getItemCount(): Int = visibleMonths.size
//    }


    //创建视图持有者
    //创建视图持有者
//    inner class MonthViewHolder(
//        val binding: ItemMonthBinding,
//        private val onDaySelected: (DayData) -> Unit
//    ) : RecyclerView.ViewHolder(binding.root) {
//        init {
//            //这个是初始化布局的参数，总共分为七列
//            binding.daysRecyclerView.layoutManager = GridLayoutManager(binding.root.context, 7)
//            binding.daysRecyclerView.adapter = DaysAdapter(emptyList()) { dayData ->
//                onDaySelected(dayData)
//            }
//        }
//
//        fun bind(monthData: MonthData) {
//            //创建绑定器
//            binding.monthTitle.text = "${monthData.year}年${monthData.month + 1}月"
//            (binding.daysRecyclerView.adapter as DaysAdapter).updateData(monthData.days) { dayData ->
//                onDaySelected(dayData)
//            }
//        }
//    }


    inner class DaysAdapter(private var days: List<DayData>) :
        RecyclerView.Adapter<DayViewHolder>() {
        //创建视图持有器
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
            val binding = ItemDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return DayViewHolder(binding)
        }
        //绑定数据工作
        override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
            holder.bind(days[position])
        }

        override fun getItemCount(): Int = days.size

        fun updateData(newDays: List<DayData>) {
            days = newDays
            notifyDataSetChanged()
        }
    }


    //具体到时间点的
    inner class DayViewHolder(private val binding: ItemDayBinding) : RecyclerView.ViewHolder(binding.root) {
        //视图持有者
//        private val dayContainer: View = itemView.findViewById(R.id.day_container)
//        private val dayOfMonth: TextView = itemView.findViewById(R.id.day_of_month)
//        private val lunarDate: TextView = itemView.findViewById(R.id.lunar_date)
//        private val holidayTag: TextView = itemView.findViewById(R.id.holiday_tag)
//        private val scheduleTag: TextView = itemView.findViewById(R.id.schedule_tag)
        private val dayContainer: View = binding.dayContainer
        private val dayOfMonth: TextView = binding.dayOfMonth
        private val lunarDate: TextView = binding.lunarDate
        private val holidayTag: TextView = binding.holidayTag
        private val scheduleTag: TextView = binding.scheduleTag



        private lateinit var dayData: DayData

        init {
            dayContainer.setOnClickListener { onDayClick() }
        }

        fun bind(day: DayData) {
            dayData = day
            // 设置日期数字
            dayOfMonth.text = day.dayOfMonth.toString()
            Log.d("HolidayNetWorkxxx", "dayOfMonth:${day.lunarDate}")
            // 设置农历日期
            lunarDate.text = day.lunarDate
            Log.d("HolidayNetWorkxxx", "lunarDate:${day.lunarDate}")
            // 设置节假日标签
            if (day.holiday!=null && !TextUtils.isEmpty(day.holiday.toString())) {
                holidayTag.visibility = View.VISIBLE
                holidayTag.text = day.holiday.name
                //设置日期提醒标签
                holidayTag.setBackgroundColor(
                    ContextCompat.getColor(
                        itemView.context,
                        if (day.holiday.isHoliday) R.color.holiday_bg else R.color.workday_bg
                    )
                )
            } else {
                holidayTag.visibility = View.GONE
            }

            // 设置排班标签
            if (day.schedule != null) {
                scheduleTag.visibility = View.VISIBLE
                scheduleTag.text = day.schedule.type
                //设置假期的背景色
                scheduleTag.setBackgroundColor(
                    ContextCompat.getColor(
                        itemView.context,
                        when (day.schedule.type) {
                            "早班" -> R.color.shift_morning
                            "中班" -> R.color.shift_afternoon
                            "晚班" -> R.color.shift_evening
                            else -> R.color.shift_normal
                        }
                    )
                )
            } else {
                //如果没有排班信息，则隐藏排班标签
                scheduleTag.visibility = View.GONE
            }

            // 设置日期样式
            if (!day.isCurrentMonth) {
                // 非当前月
                //设置日期->月份的颜色
                dayOfMonth.setTextColor(ContextCompat.getColor(itemView.context, R.color.gray))
                //设置农历日期->月份的颜色
                lunarDate.setTextColor(ContextCompat.getColor(itemView.context, R.color.gray_light))
                //设置背景色
                dayContainer.setBackgroundResource(0)
            } else {
                // 当前月
                dayOfMonth.setTextColor(
                    ContextCompat.getColor(
                        itemView.context,
                        R.color.normal_text
                    )
                )
                //设置农历日期->月份的色
                lunarDate.setTextColor(ContextCompat.getColor(itemView.context, R.color.lunar_text))
                // 今天
                if (day.isToday) {
                    //如果日期是今天，那么单独挑出来改变颜色
                    dayOfMonth.setTextColor(
                        ContextCompat.getColor(
                            itemView.context,
                            R.color.today_text
                        )
                    )
                }
                // 选中状态
                if (day.isSelected) {
                    // 同一天既是开始也是结束
                    //结束
                    if (day.isStartDate && day.isEndDate) {
                        //开始和结束时间一致，背景色也会发生变化
                        dayContainer.setBackgroundResource(R.drawable.bg_selected_date)
                    } else if (day.isStartDate) {
                        //如果是开始的时间
                        dayContainer.setBackgroundResource(R.drawable.bg_start_date)
                    } else if (day.isEndDate) {
                        //如果是结束的时间
                        dayContainer.setBackgroundResource(R.drawable.bg_end_date)
                    } else {
                        dayContainer.setBackgroundResource(R.drawable.bg_selected_date)
                    }
                    dayOfMonth.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
                    lunarDate.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
                } else if (day.isInRange) {
                    //如果选中的日期既不是 开头也不是结尾 而是范围内的话
                    dayContainer.setBackgroundResource(R.drawable.bg_in_range)
                } else {
                    dayContainer.setBackgroundResource(0)
                }
            }

            //周末样式的 - 使用更安全的位置计算
            val positionInMonth = try {
                (adapterPosition.takeIf { it != RecyclerView.NO_POSITION } ?: 0) % 42
            } catch (e: Exception) {
                0
            }
            if (positionInMonth % 7 == 0 || (positionInMonth + 1) % 7 == 0) {
                if (!day.isSelected) {
                    dayOfMonth.setTextColor(
                        ContextCompat.getColor(
                            itemView.context,
                            R.color.weekend_text
                        )
                    )
                }
            }
        }

        //日期点击事件
        fun onDayClick() {
            if (dayData.isCurrentMonth) {
                onDaySelected(dayData)
            }
        }
    }

    data class MonthData(
        val year: Int,
        val month: Int,
        val days: List<DayData>,
    )

    data class DayData(
        val date: Date,
        val dayOfMonth: Int,
        val isCurrentMonth: Boolean,
        val isToday: Boolean,
        val isSelected: Boolean,
        val isStartDate: Boolean,
        val isEndDate: Boolean,
        val isInRange: Boolean,
        val lunarDate: String,
        val holiday: HolidayInfo?,
        val schedule: ScheduleInfo?,
    )

    data class HolidayInfo(
        val name: String,
        val isHoliday: Boolean,
    )

    data class ScheduleInfo(
        val type: String,
        val description: String,
    )
    
    /**
     * 更新HiAdapter的月份数据项
     */
    private fun updateMonthsDataItems() {
        monthsAdapter.clearItems()
        val monthDataItems = visibleMonths.map { monthData ->
            MonthDataItem(monthData) { dayData ->
                onDaySelected(dayData)
            }
        }
        monthsAdapter.addItems(monthDataItems, false)
        monthsAdapter.notifyDataSetChanged()
    }
}