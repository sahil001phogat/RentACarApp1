package com.s105295665.rentacarapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.s105295665.rentacarapp.R
import com.s105295665.rentacarapp.models.Car

class FavoriteCarAdapter(
    private val cars: List<Car>,
    private val onCarClick: (Car) -> Unit
) : RecyclerView.Adapter<FavoriteCarAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val carImage: ImageView = view.findViewById(R.id.carImage)
        val carName: TextView = view.findViewById(R.id.carName)
        val carCost: TextView = view.findViewById(R.id.carCost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_car, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val car = cars[position]
        holder.carImage.setImageResource(car.imageResourceId)
        holder.carName.text = car.name
        holder.carCost.text = "${car.dailyCost} credits/day"

        holder.itemView.setOnClickListener { onCarClick(car) }
    }

    override fun getItemCount() = cars.size
}
