package com.example.mypartinmajor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Actualloc extends AppCompatActivity {

    Button btnUpdate;
    TextInputEditText etFullAddress, etPostalCode, etCity, etState, etLandmarks, etCountry;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_actualloc);

        etFullAddress = findViewById(R.id.et1);
        etPostalCode = findViewById(R.id.et2);
        etCity = findViewById(R.id.et3);
        etState = findViewById(R.id.et4);
        etLandmarks = findViewById(R.id.et5);
        etCountry = findViewById(R.id.et6);
        btnUpdate = findViewById(R.id.up2);

        Intent intent = getIntent();
        String fullAddress = intent.getStringExtra("fullAddress");
        String postalCode = intent.getStringExtra("postalCode");
        String city = intent.getStringExtra("city");
        String state = intent.getStringExtra("state");
        String landmarks = intent.getStringExtra("landmarks");
        String country = intent.getStringExtra("country");

        etFullAddress.setText(fullAddress);
        etPostalCode.setText(postalCode);
        etCity.setText(city);
        etState.setText(state);
        etLandmarks.setText(landmarks);
        etCountry.setText(country);


        databaseReference = FirebaseDatabase.getInstance().getReference("Locations");

        btnUpdate.setOnClickListener(v -> {
            String fullAddr = etFullAddress.getText().toString();
            String postalCodeVal = etPostalCode.getText().toString();
            String cityVal = etCity.getText().toString();
            String stateVal = etState.getText().toString();
            String landmarksVal = etLandmarks.getText().toString();
            String countryVal = etCountry.getText().toString();


            if (fullAddr.isEmpty() || postalCodeVal.isEmpty() || cityVal.isEmpty()) {
                Toast.makeText(Actualloc.this, "Please check address fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            LocationData locationData = new LocationData(fullAddr, landmarksVal, cityVal, stateVal, countryVal, postalCodeVal);

            databaseReference.push().setValue(locationData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(Actualloc.this, "Data inserted successfully", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(Actualloc.this, "Data insertion failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }

    public static class LocationData {
        public String fullAddress;
        public String landmarks;
        public String city;
        public String state;
        public String country;
        public String postalCode;


        public LocationData() {
        }

        public LocationData(String fullAddress, String landmarks, String city, String state, String country, String postalCode) {
            this.fullAddress = fullAddress;
            this.landmarks = landmarks;
            this.city = city;
            this.state = state;
            this.country = country;
            this.postalCode = postalCode;
        }
    }
}