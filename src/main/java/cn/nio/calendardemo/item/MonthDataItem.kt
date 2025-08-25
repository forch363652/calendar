package cn.nio.calendardemo.item

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cn.nio.calendardemo.LunarCalendarDialog
import cn.nio.calendardemo.databinding.ItemMonthBinding

/**
 * 月份数据项，用于HiAdapter
 */
class MonthDataItem(
    private val monthData: LunarCalendarDialog.MonthData,
    private val onDaySelected: (LunarCalendarDialog.DayData) -> Unit
) : HiDataItem<LunarCalendarDialog.MonthData, RecyclerView.ViewHolder>(monthData) {

    override fun getItemLayoutRes(): Int {
        return cn.nio.calendardemo.R.layout.item_month
    }
    
    override fun getItemView(parent: ViewGroup): View? {
        val binding = cn.nio.calendardemo.databinding.ItemMonthBinding.inflate(
            android.view.LayoutInflater.from(parent.context), parent, false
        )
        
        // 创建并设置ViewHolder
        val viewHolder = MonthViewHolder(binding)
        
        // 将ViewHolder绑定到View的tag中，以便后续使用
        binding.root.tag = viewHolder
        
        return binding.root
    }

    override fun onBindData(holder: RecyclerView.ViewHolder, position: Int) {
        // 从View的tag中获取我们创建的MonthViewHolder
        val monthViewHolder = holder.itemView.tag as? MonthViewHolder
        monthViewHolder?.bind(monthData, onDaySelected)
    }

    override fun getSpanSize(): Int {
        return 1 // 在垂直列表中占满一行
    }

    class MonthViewHolder(val binding: ItemMonthBinding) : RecyclerView.ViewHolder(binding.root) {
        private lateinit var daysHiAdapter: HiAdapter

        init {
            // 初始化日期网格布局
            binding.daysRecyclerView.layoutManager = GridLayoutManager(binding.root.context, 7)
            daysHiAdapter = HiAdapter(binding.root.context)
            binding.daysRecyclerView.adapter = daysHiAdapter
        }

        fun bind(monthData: LunarCalendarDialog.MonthData, onDaySelected: (LunarCalendarDialog.DayData) -> Unit) {
            // 设置月份标题
            binding.monthTitle.text = "${monthData.year}年${monthData.month + 1}月"
            
            // 更新日期数据 - 使用HiAdapter和DayDataItem
            updateDaysData(monthData.days, onDaySelected)
        }
        
        private fun updateDaysData(days: List<LunarCalendarDialog.DayData>, onDaySelected: (LunarCalendarDialog.DayData) -> Unit) {
            daysHiAdapter.clearItems()
            
            // 将每个日期转换为DayDataItem
            val dayDataItems = days.map { dayData ->
                DayDataItem(dayData, onDaySelected)
            }
            
            // 添加到HiAdapter
            daysHiAdapter.addItems(dayDataItems, false)
            daysHiAdapter.notifyDataSetChanged()
        }
    }
}
