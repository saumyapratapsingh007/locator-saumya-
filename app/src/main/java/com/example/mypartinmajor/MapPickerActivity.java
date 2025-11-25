package com.example.mypartinmajor;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapPickerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Button btnConfirm;
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_picker);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        btnConfirm = findViewById(R.id.btnConfirmLocation);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnConfirm.setOnClickListener(v -> {
            if (mMap != null) {

                LatLng center = mMap.getCameraPosition().target;


                btnConfirm.setText("Getting Address...");
                btnConfirm.setEnabled(false);

                fetchAddressAndPassToNextScreen(center);
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;


        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);


            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    LatLng currentLoc = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLoc, 15f));
                }
            });
        } else {

            LatLng lucknow = new LatLng(26.8467, 80.9462);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lucknow, 12f));
        }
    }

    private void fetchAddressAndPassToNextScreen(LatLng latLng) {
        new Thread(() -> {
            Geocoder geocoder = new Geocoder(MapPickerActivity.this, Locale.getDefault());
            String fullAddress = "Unknown Location";
            String postalCode = "";
            String city = "";

            try {
                List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address addressObj = addresses.get(0);
                    fullAddress = addressObj.getAddressLine(0);
                    postalCode = addressObj.getPostalCode();
                    city = addressObj.getLocality();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            String finalFullAddress = fullAddress;
            String finalPostalCode = postalCode;
            String finalCity = city;

            runOnUiThread(() -> {

                Intent intent = new Intent(MapPickerActivity.this, LocDetail.class);


                intent.putExtra("ADDRESS_LINE", finalFullAddress);
                intent.putExtra("POSTAL_CODE", finalPostalCode);
                intent.putExtra("CITY", finalCity);
                intent.putExtra("LAT", latLng.latitude);
                intent.putExtra("LNG", latLng.longitude);

                startActivity(intent);
                finish();
            });
        }).start();
    }
}