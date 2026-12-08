package com.tvos.launcher

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView

class AppDiffCallback(
    private val oldList: List<App>,
    private val newList: List<App>
) : DiffUtil.Callback() {
    override fun getOldListSize() = oldList.size
    override fun getNewListSize() = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) =
        oldList[oldItemPosition].pkg == newList[newItemPosition].pkg

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
        oldList[oldItemPosition] == newList[newItemPosition]
}

class AppAdapter : RecyclerView.Adapter<AppAdapter.ViewHolder>() {

    private var apps = listOf<App>()
    private var listener: ((App) -> Unit)? = null
    private var longListener: ((App) -> Unit)? = null

    fun setOnItemClickListener(listener: (App) -> Unit) {
        this.listener = listener
    }

    fun setOnItemLongClickListener(listener: (App) -> Unit) {
        this.longListener = listener
    }

    fun update(newApps: List<App>) {
        val diffCallback = AppDiffCallback(apps, newApps)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        apps = newApps
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = apps[position]
        holder.bind(app, listener, longListener)
    }

    override fun getItemCount() = apps.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val icon: ImageView = itemView.findViewById(R.id.icon)
        private val label: TextView = itemView.findViewById(R.id.label)

        fun bind(
            app: App,
            listener: ((App) -> Unit)?,
            longListener: ((App) -> Unit)?
        ) {
            icon.setImageDrawable(app.icon)
            label.text = app.label

            itemView.setOnClickListener { listener?.invoke(app) }
            itemView.setOnLongClickListener {
                longListener?.invoke(app)
                true
            }

            itemView.isFocusable = true
            itemView.setOnFocusChangeListener { view, focused ->
                view.animate()
                    .scaleX(if (focused) 1.1f else 1f)
                    .scaleY(if (focused) 1.1f else 1f)
                    .setDuration(120)
                    .start()
            }
        }
    }
}
