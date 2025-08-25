package cn.nio.calendardemo.item

import android.util.SparseArray
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * 封装一个通用的 ViewHolder，支持通过 ID 查找并缓存 item 中的 View
 */
class HiViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
    private var viewCache = SparseArray<View>()
    
    fun <T : View> findViewById(viewId: Int): T? {
        var view = viewCache.get(viewId)
        if (view == null) {
            view = itemView.findViewById<T>(viewId)
            viewCache.put(viewId, view)
        }
        return view as? T
    }
}