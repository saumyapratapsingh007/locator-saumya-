package com.example.mypartinmajor;

import static androidx.core.location.LocationManagerCompat.isLocationEnabled;

import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.view.animation.AnimationUtils;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.GoogleMap;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import android.widget.VideoView;
import android.media.MediaPlayer;
import android.widget.LinearLayout;




public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    ImageButton b1;
    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        VideoView videoView = findViewById(R.id.videoView);
        LinearLayout mainLayout = findViewById(R.id.linear);


        String videoPath ="android.resource://" + getPackageName() + "/" + R.raw.introvid;
        Uri uri = Uri.parse(videoPath);
        videoView.setVideoURI(uri);
        videoView.start();
        videoView.setOnCompletionListener(mp->{
            videoView.setVisibility(View.GONE);
            mainLayout.setVisibility(View.VISIBLE);
        });



        SupportMapFragment mapFragment=(SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment!=null){
            mapFragment.getMapAsync(this);
        }
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        b1 = findViewById(R.id.b1);


        b1.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent  i2= new Intent(MainActivity.this,  LocDetail.class);
                startActivity(i2);
                b1.startAnimation(pulse);


                LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
                if (isLocationEnabled(locationManager)) {
                    Toast.makeText(MainActivity.this, "Location is enabled", Toast.LENGTH_SHORT).show();
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {

                        }
                    },500);

                } else {
                    Intent i1 = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivity(i1);

                }
            }
        });



    }
    public void onMapReady(GoogleMap googleMap){
        mMap=googleMap;
        LatLng lucknow = new LatLng(26.8467, 80.9462);
        mMap.addMarker(new MarkerOptions().position(lucknow).title("Marker in Lucknow"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lucknow, 12f));
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            mMap.setMyLocationEnabled(true);
        }
    }
}