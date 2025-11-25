package com.example.mypartinmajor;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.Task;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocDetail extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap gMap;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private static final int REQUEST_CHECK_SETTINGS = 2;
    private FusedLocationProviderClient fusedLocationProviderClient;

    private Button btnConfirm;
    private ImageView imgPin, imgShadow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locdetail);

        btnConfirm = findViewById(R.id.btnConfirmLocation);
        imgPin = findViewById(R.id.imgPin);
        imgShadow = findViewById(R.id.imgShadow);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnConfirm.setOnClickListener(v -> {
            if (gMap != null) {
                LatLng centerOfMap = gMap.getCameraPosition().target;
                Location centerLocation = new Location("map_center");
                centerLocation.setLatitude(centerOfMap.latitude);
                centerLocation.setLongitude(centerOfMap.longitude);
                getAddressAndStartActivity(centerLocation);
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        gMap = googleMap;
        gMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        gMap.getUiSettings().setZoomControlsEnabled(false);
        gMap.getUiSettings().setCompassEnabled(false);
        findViewById(R.id.map).setVisibility(View.VISIBLE);

        gMap.setOnCameraMoveStartedListener(reason -> {
            imgPin.animate().translationY(-50).setDuration(200).start();
            imgShadow.animate().alpha(0f).setDuration(200).start();
            btnConfirm.setVisibility(View.GONE);
        });

        gMap.setOnCameraIdleListener(() -> {
            imgPin.animate().translationY(0).setInterpolator(new OvershootInterpolator()).setDuration(500).start();
            imgShadow.animate().alpha(1f).setDuration(500).start();
            btnConfirm.setVisibility(View.VISIBLE);
        });

        double latitude = getIntent().getDoubleExtra("LAT", 0.0);
        double longitude = getIntent().getDoubleExtra("LNG", 0.0);
        boolean useGps = getIntent().getBooleanExtra("USE_GPS", true);

        if (latitude != 0.0 && longitude != 0.0) {
            LatLng selectedLoc = new LatLng(latitude, longitude);
            gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(selectedLoc, 15f));
        } else if (useGps) {
            checkLocationSettings();
        } else {
            LatLng defaultLoc = new LatLng(26.8467, 80.9462);
            gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 12f));
        }
    }

    private void checkLocationSettings() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000).build();
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        SettingsClient client = LocationServices.getSettingsClient(this);
        Task<LocationSettingsResponse> task = client.checkLocationSettings(builder.build());

        task.addOnSuccessListener(this, locationSettingsResponse -> {
            enableMyLocation();
        });

        task.addOnFailureListener(this, e -> {
            if (e instanceof ResolvableApiException) {
                try {
                    ResolvableApiException resolvable = (ResolvableApiException) e;
                    resolvable.startResolutionForResult(LocDetail.this, REQUEST_CHECK_SETTINGS);
                } catch (IntentSender.SendIntentException sendEx) {

                }
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            gMap.setMyLocationEnabled(true);
            fusedLocationProviderClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                            CameraPosition cameraPosition = new CameraPosition.Builder()
                                    .target(userLatLng)
                                    .zoom(18f)
                                    .bearing(90)
                                    .tilt(30)
                                    .build();
                            gMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition), 2000, null);
                        } else {
                            Toast.makeText(this, "Could not fetch current location", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void getAddressAndStartActivity(Location location) {
        btnConfirm.setEnabled(false);
        btnConfirm.setText("Fetching Address...");

        new Thread(() -> {
            Geocoder geocoder = new Geocoder(LocDetail.this, Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);

                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);

                    String fullAddress = (address.getAddressLine(0) != null) ? address.getAddressLine(0) : "";
                    String city = (address.getLocality() != null) ? address.getLocality() : address.getSubAdminArea();
                    String state = (address.getAdminArea() != null) ? address.getAdminArea() : "";
                    String country = (address.getCountryName() != null) ? address.getCountryName() : "";
                    String postalCode = (address.getPostalCode() != null) ? address.getPostalCode() : "";
                    String tempArea = address.getSubLocality();
                    if (tempArea == null) tempArea = address.getFeatureName();
                    if (tempArea == null) tempArea = "";

                    String finalFull = fullAddress; String finalCity = city; String finalState = state;
                    String finalCountry = country; String finalPostal = postalCode; String finalArea = tempArea;

                    runOnUiThread(() -> {
                        Intent i5 = new Intent(LocDetail.this, Actualloc.class);
                        i5.putExtra("fullAddress", finalFull);
                        i5.putExtra("postalCode", finalPostal);
                        i5.putExtra("city", finalCity);
                        i5.putExtra("state", finalState);
                        i5.putExtra("landmarks", finalArea);
                        i5.putExtra("country", finalCountry);
                        startActivity(i5);
                        finish();
                    });
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(LocDetail.this, "No address found here. Try moving map.", Toast.LENGTH_SHORT).show();
                        btnConfirm.setEnabled(true);
                        btnConfirm.setText("Confirm Location");
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(LocDetail.this, "Network Error: Check Internet", Toast.LENGTH_SHORT).show();
                    btnConfirm.setEnabled(true);
                    btnConfirm.setText("Confirm Location");
                });
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                checkLocationSettings();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            if (resultCode == RESULT_OK) {
                enableMyLocation();
            } else {
                Toast.makeText(this, "GPS is required for auto-location", Toast.LENGTH_SHORT).show();
            }
        }
    }
}