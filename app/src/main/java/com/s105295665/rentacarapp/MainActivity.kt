package com.s105295665.rentacarapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.s105295665.rentacarapp.adapters.FavoriteCarAdapter
import com.s105295665.rentacarapp.models.Car
import com.s105295665.rentacarapp.repository.CarRepository
import com.s105295665.rentacarapp.utils.ThemeManager

class MainActivity : AppCompatActivity() {
    private var currentCarIndex = 0
    private var displayedCars = mutableListOf<Car>()
    private var allCars = mutableListOf<Car>()
    private lateinit var themeManager: ThemeManager

    // UI Components
    private lateinit var creditsText: TextView
    private lateinit var darkModeSwitch: Switch
    private lateinit var searchView: SearchView
    private lateinit var sortSpinner: Spinner
    private lateinit var favoritesLabel: TextView
    private lateinit var favoritesRecyclerView: RecyclerView
    private lateinit var carImage: ImageView
    private lateinit var carName: TextView
    private lateinit var carModel: TextView
    private lateinit var carYear: TextView
    private lateinit var carRating: RatingBar
    private lateinit var carKilometers: TextView
    private lateinit var carCost: TextView
    private lateinit var previousButton: Button
    private lateinit var nextButton: Button
    private lateinit var favoriteButton: Button
    private lateinit var rentButton: Button
    private lateinit var cancelRentalButton: Button

    companion object {
        const val RENT_REQUEST_CODE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        themeManager = ThemeManager(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        loadCars()
        setupUI()
        displayCurrentCar()
    }

    private fun initializeViews() {
        creditsText = findViewById(R.id.creditsText)
        darkModeSwitch = findViewById(R.id.darkModeSwitch)
        searchView = findViewById(R.id.searchView)
        sortSpinner = findViewById(R.id.sortSpinner)
        favoritesLabel = findViewById(R.id.favoritesLabel)
        favoritesRecyclerView = findViewById(R.id.favoritesRecyclerView)
        carImage = findViewById(R.id.carImage)
        carName = findViewById(R.id.carName)
        carModel = findViewById(R.id.carModel)
        carYear = findViewById(R.id.carYear)
        carRating = findViewById(R.id.carRating)
        carKilometers = findViewById(R.id.carKilometers)
        carCost = findViewById(R.id.carCost)
        previousButton = findViewById(R.id.previousButton)
        nextButton = findViewById(R.id.nextButton)
        favoriteButton = findViewById(R.id.favoriteButton)
        rentButton = findViewById(R.id.rentButton)
        cancelRentalButton = findViewById(R.id.cancelRentalButton)
    }

    private fun loadCars() {
        allCars = CarRepository.getCars().toMutableList()
        displayedCars = allCars.toMutableList()
    }

    private fun setupUI() {
        updateCreditsDisplay()
        setupDarkModeToggle()
        setupSearchView()
        setupSortSpinner()
        setupButtons()
        updateFavorites()
        updateCancelButtonVisibility()
    }

    private fun updateCreditsDisplay() {
        creditsText.text = getString(R.string.credits_format, CarRepository.userCredits)
    }

    private fun setupDarkModeToggle() {
        darkModeSwitch.isChecked = themeManager.isDarkMode()
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            themeManager.setDarkMode(isChecked)
        }
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterCars(newText ?: "")
                return true
            }
        })
    }

    private fun filterCars(query: String) {
        displayedCars = if (query.isEmpty()) {
            allCars.toMutableList()
        } else {
            allCars.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.model.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        currentCarIndex = 0
        displayCurrentCar()
    }

    private fun setupSortSpinner() {
        val sortOptions = arrayOf("Rating (High to Low)", "Year (Newest to Oldest)", "Cost (Low to High)")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sortOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        sortSpinner.adapter = adapter
        sortSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                sortCars(position)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun sortCars(sortType: Int) {
        displayedCars = when (sortType) {
            0 -> displayedCars.sortedByDescending { it.rating }.toMutableList()
            1 -> displayedCars.sortedByDescending { it.year }.toMutableList()
            2 -> displayedCars.sortedBy { it.dailyCost }.toMutableList()
            else -> displayedCars
        }
        currentCarIndex = 0
        displayCurrentCar()
    }

    private fun setupButtons() {
        previousButton.setOnClickListener {
            if (currentCarIndex > 0) {
                currentCarIndex--
                displayCurrentCar()
            }
        }

        nextButton.setOnClickListener {
            if (currentCarIndex < displayedCars.size - 1) {
                currentCarIndex++
                displayCurrentCar()
            }
        }

        favoriteButton.setOnClickListener {
            if (displayedCars.isNotEmpty()) {
                val car = displayedCars[currentCarIndex]
                CarRepository.toggleFavorite(car.id)
                updateFavoriteButton()
                updateFavorites()
            }
        }

        rentButton.setOnClickListener {
            if (displayedCars.isNotEmpty()) {
                val car = displayedCars[currentCarIndex]
                val intent = Intent(this, RentCarActivity::class.java)
                intent.putExtra("car", car)
                startActivityForResult(intent, RENT_REQUEST_CODE)
            }
        }

        // FIXED: Cancel rental button functionality
        cancelRentalButton.setOnClickListener {
            showCancelRentalDialog()
        }
    }

    private fun displayCurrentCar() {
        if (displayedCars.isEmpty()) {
            showSnackbar("No cars available")
            return
        }

        val car = displayedCars[currentCarIndex]

        carImage.setImageResource(car.imageResourceId)
        carName.text = car.name
        carModel.text = car.model
        carYear.text = car.year.toString()
        carRating.rating = car.rating
        carKilometers.text = getString(R.string.kilometers_format, car.kilometers)
        carCost.text = getString(R.string.daily_cost_format, car.dailyCost)

        updateFavoriteButton()
        updateNavigationButtons()
    }

    private fun updateFavoriteButton() {
        if (displayedCars.isNotEmpty()) {
            val car = displayedCars[currentCarIndex]
            favoriteButton.text = if (car.isFavorite)
                getString(R.string.favorited) else getString(R.string.favorite)
        }
    }

    private fun updateNavigationButtons() {
        previousButton.isEnabled = currentCarIndex > 0
        nextButton.isEnabled = currentCarIndex < displayedCars.size - 1
    }

    private fun updateFavorites() {
        val favoriteCars = CarRepository.getFavoriteCars()
        if (favoriteCars.isNotEmpty()) {
            favoritesLabel.visibility = View.VISIBLE
            favoritesRecyclerView.visibility = View.VISIBLE

            val adapter = FavoriteCarAdapter(favoriteCars) { car ->
                val index = displayedCars.indexOfFirst { it.id == car.id }
                if (index != -1) {
                    currentCarIndex = index
                    displayCurrentCar()
                }
            }
            favoritesRecyclerView.layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
            favoritesRecyclerView.adapter = adapter
        } else {
            favoritesLabel.visibility = View.GONE
            favoritesRecyclerView.visibility = View.GONE
        }
    }

    // FIXED: Update cancel button visibility
    private fun updateCancelButtonVisibility() {
        val hasRentedCars = CarRepository.hasRentedCars()
        cancelRentalButton.visibility = if (hasRentedCars) View.VISIBLE else View.GONE
    }

    // FIXED: Show dialog to cancel rental with proper buttons
    private fun showCancelRentalDialog() {
        val rentedCars = CarRepository.getRentedCars()

        if (rentedCars.isEmpty()) {
            showSnackbar("No rented cars to cancel")
            return
        }

        // If only ONE rented car, skip selection dialog and go straight to confirmation
        if (rentedCars.size == 1) {
            confirmCancelRental(rentedCars[0])
            return
        }

        // If MULTIPLE rented cars, show selection dialog
        val carNames = rentedCars.map { "${it.name} - ${it.dailyCost} credits/day" }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Select Rental to Cancel")
            .setItems(carNames) { dialog, which ->
                val selectedCar = rentedCars[which]
                dialog.dismiss()
                confirmCancelRental(selectedCar)
            }
            .setNegativeButton("Close") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // FIXED: Confirm cancellation with YES/NO buttons
    private fun confirmCancelRental(car: Car) {
        AlertDialog.Builder(this)
            .setTitle("Confirm Cancellation")
            .setMessage("Are you sure you want to cancel the rental for ${car.name}?\n\n${car.dailyCost} credits will be restored to your account.")
            .setPositiveButton("Yes, Cancel Rental") { dialog, _ ->
                cancelRental(car)
                dialog.dismiss()
            }
            .setNegativeButton("No, Keep Rental") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    // Cancel the rental and restore credits
    private fun cancelRental(car: Car) {
        if (CarRepository.cancelRental(car.id)) {
            loadCars()
            displayCurrentCar()
            updateCreditsDisplay()
            updateCancelButtonVisibility()

            Snackbar.make(
                findViewById(android.R.id.content),
                "Rental cancelled for ${car.name}. ${car.dailyCost} credits restored!",
                Snackbar.LENGTH_LONG
            ).show()
        } else {
            showSnackbar("Failed to cancel rental")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RENT_REQUEST_CODE) {
            when (resultCode) {
                RESULT_OK -> {
                    showSnackbar(getString(R.string.car_rented_success))
                    loadCars()
                    if (currentCarIndex >= displayedCars.size && displayedCars.isNotEmpty()) {
                        currentCarIndex = 0
                    }
                    displayCurrentCar()
                    updateCreditsDisplay()
                    updateCancelButtonVisibility()
                }
                RESULT_CANCELED -> {
                    showSnackbar(getString(R.string.rental_cancelled))
                }
            }
        }
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show()
    }
}
