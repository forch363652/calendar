package cn.nio.calendardemo.item

import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import cn.nio.calendardemo.LunarCalendarDialog
import cn.nio.calendardemo.R
import cn.nio.calendardemo.databinding.ItemDayBinding

/**
 * 日期数据项，用于HiAdapter
 */
class DayDataItem(
    private val dayData: LunarCalendarDialog.DayData,
    private val onDaySelected: (LunarCalendarDialog.DayData) -> Unit
) : HiDataItem<LunarCalendarDialog.DayData, RecyclerView.ViewHolder>(dayData) {

    override fun getItemLayoutRes(): Int {
        return R.layout.item_day
    }
    
    override fun getItemView(parent: ViewGroup): View? {
        val binding = ItemDayBinding.inflate(
            android.view.LayoutInflater.from(parent.context), parent, false
        )
        
        // 创建并设置ViewHolder
        val viewHolder = DayViewHolder(binding)
        
        // 将ViewHolder绑定到View的tag中，以便后续使用
        binding.root.tag = viewHolder
        
        return binding.root
    }

    override fun onBindData(holder: RecyclerView.ViewHolder, position: Int) {
        // 从View的tag中获取我们创建的DayViewHolder
        val dayViewHolder = holder.itemView.tag as? DayViewHolder
        dayViewHolder?.bind(dayData, onDaySelected)
    }

    override fun getSpanSize(): Int {
        return 1 // 在7列网格中占1列
    }

    class DayViewHolder(val binding: ItemDayBinding) : RecyclerView.ViewHolder(binding.root) {
        private lateinit var dayData: LunarCalendarDialog.DayData
        private var onDaySelectedCallback: ((LunarCalendarDialog.DayData) -> Unit)? = null

        init {
            binding.dayContainer.setOnClickListener { onDayClick() }
        }

        fun bind(day: LunarCalendarDialog.DayData, onDaySelected: (LunarCalendarDialog.DayData) -> Unit) {
            dayData = day
            onDaySelectedCallback = onDaySelected
            
            // 设置日期数字
            binding.dayOfMonth.text = day.dayOfMonth.toString()
            
            // 设置农历日期
            binding.lunarDate.text = day.lunarDate
            
            // 设置节假日标签
            if (day.holiday != null && !TextUtils.isEmpty(day.holiday.name)) {
                binding.holidayTag.visibility = View.VISIBLE
                binding.holidayTag.text = day.holiday.name
                binding.holidayTag.setBackgroundColor(
                    ContextCompat.getColor(
                        itemView.context,
                        if (day.holiday.isHoliday) R.color.holiday_bg else R.color.workday_bg
                    )
                )
            } else {
                binding.holidayTag.visibility = View.GONE
            }

            // 设置排班标签
            if (day.schedule != null) {
                binding.scheduleTag.visibility = View.VISIBLE
                binding.scheduleTag.text = day.schedule.type
                binding.scheduleTag.setBackgroundColor(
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
                binding.scheduleTag.visibility = View.GONE
            }

            // 设置日期样式
            if (!day.isCurrentMonth) {
                // 非当前月
                binding.dayOfMonth.setTextColor(ContextCompat.getColor(itemView.context, R.color.gray))
                binding.lunarDate.setTextColor(ContextCompat.getColor(itemView.context, R.color.gray_light))
                binding.dayContainer.setBackgroundResource(0)
            } else {
                // 当前月
                binding.dayOfMonth.setTextColor(
                    ContextCompat.getColor(itemView.context, R.color.normal_text)
                )
                binding.lunarDate.setTextColor(ContextCompat.getColor(itemView.context, R.color.lunar_text))
                
                // 今天
                if (day.isToday) {
                    binding.dayOfMonth.setTextColor(
                        ContextCompat.getColor(itemView.context, R.color.today_text)
                    )
                }
                
                // 选中状态
                if (day.isSelected) {
                    if (day.isStartDate && day.isEndDate) {
                        binding.dayContainer.setBackgroundResource(R.drawable.bg_selected_date)
                    } else if (day.isStartDate) {
                        binding.dayContainer.setBackgroundResource(R.drawable.bg_start_date)
                    } else if (day.isEndDate) {
                        binding.dayContainer.setBackgroundResource(R.drawable.bg_end_date)
                    } else {
                        binding.dayContainer.setBackgroundResource(R.drawable.bg_selected_date)
                    }
                    binding.dayOfMonth.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
                    binding.lunarDate.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
                } else if (day.isInRange) {
                    binding.dayContainer.setBackgroundResource(R.drawable.bg_in_range)
                } else {
                    binding.dayContainer.setBackgroundResource(0)
                }
            }

            // 周末样式
            val positionInMonth = adapterPosition % 42
            if (positionInMonth % 7 == 0 || (positionInMonth + 1) % 7 == 0) {
                if (!day.isSelected) {
                    binding.dayOfMonth.setTextColor(
                        ContextCompat.getColor(itemView.context, R.color.weekend_text)
                    )
                }
            }
        }

        private fun onDayClick() {
            if (dayData.isCurrentMonth) {
                onDaySelectedCallback?.invoke(dayData)
            }
        }
    }
}
