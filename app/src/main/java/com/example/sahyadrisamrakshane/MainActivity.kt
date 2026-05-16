package com.example.sahyadrisamrakshane

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var db: FirebaseFirestore
    private var currentLat: Double = 0.0
    private var currentLon: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Firebase
        db = FirebaseFirestore.getInstance()

        // Initialize location
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Setup alert type spinner
        val alertTypes = listOf(
            "🔥 Forest Fire",
            "⛰️ Landslide",
            "🪓 Illegal Tree Cutting",
            "🐘 Wildlife Sighting"
        )
        val spinner = findViewById<Spinner>(R.id.spinnerAlertType)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, alertTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Get GPS location
        getLocation()

        // Capture photo button
        findViewById<Button>(R.id.btnCapture).setOnClickListener {
            Toast.makeText(this, "Camera coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Submit button
        findViewById<Button>(R.id.btnSubmit).setOnClickListener {
            submitAlert(spinner.selectedItem.toString())
        }
    }

    private fun getLocation() {
        val tvGps = findViewById<TextView>(R.id.tvGpsCoords)
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                currentLat = location.latitude
                currentLon = location.longitude
                tvGps.text = "Lat: $currentLat\nLon: $currentLon"
            } else {
                // Default location for emulator testing (Bengaluru)
                currentLat = 13.2167
                currentLon = 77.4977
                tvGps.text = "Lat: 13.2167\nLon: 77.4977 (default)"
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            getLocation()
        }
    }

    private fun submitAlert(alertType: String) {
        val description = findViewById<EditText>(R.id.etDescription).text.toString()

        val alert = hashMapOf(
            "alertType" to alertType,
            "description" to description,
            "latitude" to currentLat,
            "longitude" to currentLon,
            "status" to "Reported",
            "timestamp" to Date().toString()
        )

        db.collection("alerts")
            .add(alert)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "✅ Alert submitted successfully!",
                    Toast.LENGTH_LONG
                ).show()
                findViewById<EditText>(R.id.etDescription).text.clear()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "❌ Failed: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}