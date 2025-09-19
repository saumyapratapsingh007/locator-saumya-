package com.example.mypartinmajor;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.IOException;
import java.util.Locale;
import java.util.List;

import android.os.Handler;
import android.view.View;

public class LocDetail extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap gMap;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private FusedLocationProviderClient fusedLocationProviderClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locdetail);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        gMap = googleMap;
        gMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        gMap.getUiSettings().setZoomControlsEnabled(true);
        findViewById(R.id.map).setVisibility(View.VISIBLE);
        enableMyLocation();
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            gMap.setMyLocationEnabled(true);

            fusedLocationProviderClient.getCurrentLocation(
                            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                            null
                    )
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                            CameraPosition cameraPosition = new CameraPosition.Builder()
                                    .target(userLatLng)
                                    .zoom(18f)
                                    .bearing(90)
                                    .tilt(30)
                                    .build();

                            gMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition), 5000, null);
                            gMap.addMarker(new MarkerOptions().position(userLatLng).title("You are here"));

                            new Handler().postDelayed(() -> {
                                Geocoder geocoder = new Geocoder(LocDetail.this, Locale.getDefault());
                                try {
                                    List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                                    if (addresses != null && !addresses.isEmpty()) {
                                        Address address = addresses.get(0);

                                        String fullAddress = address.getAddressLine(0);
                                        String area = address.getSubLocality();
                                        String city = address.getLocality();
                                        String state = address.getAdminArea();
                                        String country = address.getCountryName();
                                        String postalCode = address.getPostalCode();

                                        Intent i5 = new Intent(LocDetail.this, Actualloc.class);
                                        i5.putExtra("et1", fullAddress);
                                        i5.putExtra("et2", area);
                                        i5.putExtra("et3", city);
                                        i5.putExtra("et5", state);
                                        i5.putExtra("et4", country);
                                        i5.putExtra("et6", postalCode);

                                        new androidx.appcompat.app.AlertDialog.Builder(LocDetail.this)
                                                .setTitle("Success")
                                                .setMessage("Location Fetched")
                                                .setPositiveButton("OK", (dialog, which) -> {
                                                    startActivity(i5);
                                                    finish();
                                                })
                                                .show();
                                    }
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }, 6000);
                        }
                    });

        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            }
        }
    }
}
