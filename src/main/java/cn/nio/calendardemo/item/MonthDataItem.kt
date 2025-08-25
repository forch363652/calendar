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
) : HiDataItem<LunarCalendarDialog.MonthData, HiViewHolder>(monthData) {
    private var hiadapter: HiAdapter? = null
    private lateinit var binding: ItemMonthBinding

    override fun getItemLayoutRes(): Int {
        return cn.nio.calendardemo.R.layout.item_month
    }

    override fun onBindData(holder: HiViewHolder, position: Int) {
        binding = ItemMonthBinding.bind(holder.itemView)
        binding.monthTitle.text = "${monthData.year}年${monthData.month + 1}月"
        if (hiadapter == null)  hiadapter = HiAdapter(holder.itemView.context)
        binding.daysRecyclerView.layoutManager = GridLayoutManager(holder.itemView.context, 7)
        hiadapter?.clearItems()
        val hiDataItems = mutableListOf<HiDataItem<*, *>>()
        monthData.days.map {
            hiDataItems.add(DayDataItem(it, onDaySelected))
        }
        hiadapter?.addItems(hiDataItems,false)

        binding.daysRecyclerView.adapter = hiadapter
//        binding.daysRecyclerView.adapter = daysHiAdapter
        // 从View的tag中获取我们创建的MonthViewHolder
//        val monthViewHolder = holder.itemView.tag as? MonthViewHolder
//        monthViewHolder?.bind(monthData, onDaySelected)
    }


//
//    private fun updateDaysData(days: List<LunarCalendarDialog.DayData>, onDaySelected: (LunarCalendarDialog.DayData) -> Unit) {
//        daysHiAdapter.clearItems()
//
//        // 将每个日期转换为DayDataItem
//        val dayDataItems = days.map { dayData ->
//            DayDataItem(dayData, onDaySelected)
//        }
//
//        // 添加到HiAdapter
//        daysHiAdapter.addItems(dayDataItems, false)
//        daysHiAdapter.notifyDataSetChanged()
//    }
//
//    override fun getSpanSize(): Int {
//        return 1 // 在垂直列表中占满一行
//    }
//
//    inner class MonthViewHolder(val binding: ItemMonthBinding) : RecyclerView.ViewHolder(binding.root) {
//        private lateinit var daysHiAdapter: HiAdapter
//
//        init {
//            // 初始化日期网格布局
//            binding.daysRecyclerView.layoutManager = GridLayoutManager(binding.root.context, 7)
//            daysHiAdapter = HiAdapter(binding.root.context)
//            binding.daysRecyclerView.adapter = daysHiAdapter
//        }
//
//        fun bind(monthData: LunarCalendarDialog.MonthData, onDaySelected: (LunarCalendarDialog.DayData) -> Unit) {
//            // 设置月份标题
//            binding.monthTitle.text = "${monthData.year}年${monthData.month + 1}月"
//
//            // 更新日期数据 - 使用HiAdapter和DayDataItem
//            updateDaysData(monthData.days, onDaySelected)
//        }
//
//        private fun updateDaysData(days: List<LunarCalendarDialog.DayData>, onDaySelected: (LunarCalendarDialog.DayData) -> Unit) {
//            daysHiAdapter.clearItems()
//
//            // 将每个日期转换为DayDataItem
//            val dayDataItems = days.map { dayData ->
//                DayDataItem(dayData, onDaySelected)
//            }
//
//            // 添加到HiAdapter
//            daysHiAdapter.addItems(dayDataItems, false)
//            daysHiAdapter.notifyDataSetChanged()
//        }
//    }

}

