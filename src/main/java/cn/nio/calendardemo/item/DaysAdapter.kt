package cn.nio.calendardemo.item

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import cn.nio.calendardemo.LunarCalendarDialog
import cn.nio.calendardemo.databinding.ItemDayBinding

/**
 * 日期网格适配器，用于在月份项内部显示日期
 */
class DaysAdapter(
    private var days: List<LunarCalendarDialog.DayData>,
    private var onDaySelected: (LunarCalendarDialog.DayData) -> Unit
) : RecyclerView.Adapter<DaysAdapter.DayViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val binding = ItemDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        holder.bind(days[position], onDaySelected)
    }

    override fun getItemCount(): Int = days.size

    fun updateData(newDays: List<LunarCalendarDialog.DayData>, newOnDaySelected: (LunarCalendarDialog.DayData) -> Unit) {
        days = newDays
        onDaySelected = newOnDaySelected
        notifyDataSetChanged()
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
            if (day.holiday != null && !day.holiday.name.isEmpty()) {
                binding.holidayTag.visibility = android.view.View.VISIBLE
                binding.holidayTag.text = day.holiday.name
                binding.holidayTag.setBackgroundColor(
                    androidx.core.content.ContextCompat.getColor(
                        itemView.context,
                        if (day.holiday.isHoliday) cn.nio.calendardemo.R.color.holiday_bg else cn.nio.calendardemo.R.color.workday_bg
                    )
                )
            } else {
                binding.holidayTag.visibility = android.view.View.GONE
            }

            // 设置排班标签
            if (day.schedule != null) {
                binding.scheduleTag.visibility = android.view.View.VISIBLE
                binding.scheduleTag.text = day.schedule.type
                binding.scheduleTag.setBackgroundColor(
                    androidx.core.content.ContextCompat.getColor(
                        itemView.context,
                        when (day.schedule.type) {
                            "早班" -> cn.nio.calendardemo.R.color.shift_morning
                            "中班" -> cn.nio.calendardemo.R.color.shift_afternoon
                            "晚班" -> cn.nio.calendardemo.R.color.shift_evening
                            else -> cn.nio.calendardemo.R.color.shift_normal
                        }
                    )
                )
            } else {
                binding.scheduleTag.visibility = android.view.View.GONE
            }

            // 设置日期样式
            if (!day.isCurrentMonth) {
                // 非当前月
                binding.dayOfMonth.setTextColor(androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.gray))
                binding.lunarDate.setTextColor(androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.gray_light))
                binding.dayContainer.setBackgroundResource(0)
            } else {
                // 当前月
                binding.dayOfMonth.setTextColor(
                    androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.normal_text)
                )
                binding.lunarDate.setTextColor(androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.lunar_text))
                
                // 今天
                if (day.isToday) {
                    binding.dayOfMonth.setTextColor(
                        androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.today_text)
                    )
                }
                
                // 选中状态
                if (day.isSelected) {
                    if (day.isStartDate && day.isEndDate) {
                        binding.dayContainer.setBackgroundResource(cn.nio.calendardemo.R.drawable.bg_selected_date)
                    } else if (day.isStartDate) {
                        binding.dayContainer.setBackgroundResource(cn.nio.calendardemo.R.drawable.bg_start_date)
                    } else if (day.isEndDate) {
                        binding.dayContainer.setBackgroundResource(cn.nio.calendardemo.R.drawable.bg_end_date)
                    } else {
                        binding.dayContainer.setBackgroundResource(cn.nio.calendardemo.R.drawable.bg_in_range)
                    }
                    binding.dayOfMonth.setTextColor(androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.white))
                    binding.lunarDate.setTextColor(androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.white))
                } else if (day.isInRange) {
                    binding.dayContainer.setBackgroundResource(cn.nio.calendardemo.R.drawable.bg_in_range)
                } else {
                    binding.dayContainer.setBackgroundResource(0)
                }
            }

            // 周末样式 - 使用更安全的位置计算
            val positionInMonth = try {
                (adapterPosition.takeIf { it != RecyclerView.NO_POSITION } ?: 0) % 42
            } catch (e: Exception) {
                0
            }
            if (positionInMonth % 7 == 0 || (positionInMonth + 1) % 7 == 0) {
                if (!day.isSelected) {
                    binding.dayOfMonth.setTextColor(
                        androidx.core.content.ContextCompat.getColor(itemView.context, cn.nio.calendardemo.R.color.weekend_text)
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
