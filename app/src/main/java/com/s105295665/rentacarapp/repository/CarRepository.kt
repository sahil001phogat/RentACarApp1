package com.s105295665.rentacarapp.repository

import com.s105295665.rentacarapp.R
import com.s105295665.rentacarapp.models.Car

class CarRepository {
    companion object {
        private var cars = mutableListOf<Car>(
            Car(1, "Honda", "Jazz", 2022, 4.5f, 25000, 80, R.drawable.car1),
            Car(2, "Ford", "Focus", 2021, 4.2f, 30000, 70, R.drawable.car2),
            Car(3, "Toyota", "Camry Ascent", 2023, 4.8f, 15000, 120, R.drawable.car3),
            Car(4, "Toyota", "Corolla", 2020, 3.9f, 45000, 60, R.drawable.car4),
            Car(5, "Toyota", "Yaris", 2022, 4.6f, 20000, 100, R.drawable.car5)
        )

        var userCredits = 500

        fun getCars(): List<Car> = cars.filter { !it.isRented }

        fun getAllCars(): List<Car> = cars

        fun getFavoriteCars(): List<Car> = cars.filter { it.isFavorite }

        fun rentCar(carId: Int): Boolean {
            val car = cars.find { it.id == carId }
            return if (car != null && userCredits >= car.dailyCost) {
                car.isRented = true
                userCredits -= car.dailyCost
                true
            } else false
        }

        fun cancelRental(carId: Int) {
            val car = cars.find { it.id == carId }
            car?.let {
                it.isRented = false
                userCredits += it.dailyCost
            }
        }

        fun toggleFavorite(carId: Int) {
            cars.find { it.id == carId }?.let {
                it.isFavorite = !it.isFavorite
            }
        }
    }
}
