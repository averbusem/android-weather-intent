package com.example.gismeteo

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.net.toUri
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    companion object {
        private const val BASE_URL = "https://www.gismeteo.ru/"
    }

    data class City(val name: String, val gismeteoId: String)

    enum class ForecastPeriod(val urlPath: String) {
        TODAY(""),
        TOMORROW("tomorrow/"),
        THREE_DAYS("3-days/"),
        TEN_DAYS("10-days/"),
        TWO_WEEKS("2-weeks/"),
        MONTH("month/")
    }

    private val cities = listOf(
        City("Москва", "weather-moscow-4368"),
        City("Санкт-Петербург", "weather-sankt-peterburg-4079"),
        City("Нижний Новгород", "weather-nizhny-novgorod-4355"),
        City("Казань", "weather-kazan-4364"),
        City("Новосибирск", "weather-novosibirsk-4690"),
        City("Самара", "weather-samara-4618")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val spinner: Spinner = findViewById(R.id.citySpinner)
        val cityNames = cities.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cityNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val periodGroup: RadioGroup = findViewById(R.id.periodGroup)
        val weatherButton: Button = findViewById(R.id.weatherButton)

        periodGroup.check(R.id.radioToday)

        weatherButton.setOnClickListener {
            val selectedCityPosition = spinner.selectedItemPosition
            val selectedCity = cities[selectedCityPosition]

            val selectedPeriod = when (periodGroup.checkedRadioButtonId) {
                R.id.radioTomorrow -> ForecastPeriod.TOMORROW
                R.id.radio3Days -> ForecastPeriod.THREE_DAYS
                R.id.radio10Days -> ForecastPeriod.TEN_DAYS
                R.id.radio2Weeks -> ForecastPeriod.TWO_WEEKS
                R.id.radioMonth -> ForecastPeriod.MONTH
                else -> ForecastPeriod.TODAY
            }

            val url = "$BASE_URL${selectedCity.gismeteoId}/${selectedPeriod.urlPath}"

            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "Не найден браузер для открытия ссылки", Toast.LENGTH_SHORT).show()
            }
        }
    }
}