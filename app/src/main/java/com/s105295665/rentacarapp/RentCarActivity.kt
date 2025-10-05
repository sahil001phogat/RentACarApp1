package com.s105295665.rentacarapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.slider.Slider
import com.s105295665.rentacarapp.models.Car
import com.s105295665.rentacarapp.repository.CarRepository

class RentCarActivity : AppCompatActivity() {
    private lateinit var car: Car
    private var selectedDaysCount = 1
    private var totalCost = 0

    // UI Components
    private lateinit var carImage: ImageView
    private lateinit var carName: TextView
    private lateinit var carModel: TextView
    private lateinit var carYear: TextView
    private lateinit var carRating: RatingBar
    private lateinit var carKilometers: TextView
    private lateinit var carCost: TextView
    private lateinit var daysSlider: Slider
    private lateinit var selectedDaysText: TextView
    private lateinit var totalCostText: TextView
    private lateinit var currentCredits: TextView
    private lateinit var errorMessage: TextView
    private lateinit var cancelButton: Button
    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rent_car)

        car = intent.getParcelableExtra("car") ?: run {
            finish()
            return
        }

        initializeViews()
        displayCarDetails()
        setupSlider()
        setupButtons()
        updateTotalCost()
    }

    private fun initializeViews() {
        carImage = findViewById(R.id.carImage)
        carName = findViewById(R.id.carName)
        carModel = findViewById(R.id.carModel)
        carYear = findViewById(R.id.carYear)
        carRating = findViewById(R.id.carRating)
        carKilometers = findViewById(R.id.carKilometers)
        carCost = findViewById(R.id.carCost)
        daysSlider = findViewById(R.id.daysSlider)
        selectedDaysText = findViewById(R.id.selectedDays)
        totalCostText = findViewById(R.id.totalCost)
        currentCredits = findViewById(R.id.currentCredits)
        errorMessage = findViewById(R.id.errorMessage)
        cancelButton = findViewById(R.id.cancelButton)
        saveButton = findViewById(R.id.saveButton)
    }

    private fun displayCarDetails() {
        carImage.setImageResource(car.imageResourceId)
        carName.text = car.name
        carModel.text = car.model
        carYear.text = car.year.toString()
        carRating.rating = car.rating
        carKilometers.text = getString(R.string.kilometers_format, car.kilometers)
        carCost.text = getString(R.string.daily_cost_format, car.dailyCost)
        currentCredits.text = getString(R.string.available_credits_format, CarRepository.userCredits)
    }

    private fun setupSlider() {
        daysSlider.addOnChangeListener { _, value, _ ->
            selectedDaysCount = value.toInt()
            updateTotalCost()
            selectedDaysText.text = getString(R.string.selected_days_format, selectedDaysCount)
        }
    }

    private fun updateTotalCost() {
        // FIXED: Calculate total cost = daily cost × number of days
        totalCost = car.dailyCost * selectedDaysCount
        totalCostText.text = getString(R.string.total_cost_format, totalCost)

        // Validate if user has enough credits for TOTAL cost
        if (totalCost > CarRepository.userCredits) {
            errorMessage.text = getString(
                R.string.insufficient_credits,
                totalCost,
                CarRepository.userCredits
            )
            errorMessage.visibility = View.VISIBLE
            saveButton.isEnabled = false
        } else if (totalCost > 400) {
            // Check if TOTAL cost exceeds 400 credit limit
            errorMessage.text = getString(R.string.rental_limit_exceeded)
            errorMessage.visibility = View.VISIBLE
            saveButton.isEnabled = false
        } else {
            errorMessage.visibility = View.GONE
            saveButton.isEnabled = true
        }
    }

    private fun setupButtons() {
        cancelButton.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        saveButton.setOnClickListener {
            // FIXED: Pass total cost (not daily cost) to rentCar function
            if (CarRepository.rentCar(car.id, totalCost)) {
                setResult(RESULT_OK)
                finish()
            } else {
                Toast.makeText(this, getString(R.string.rent_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
