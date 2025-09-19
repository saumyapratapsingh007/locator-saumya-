package com.example.mypartinmajor;

import android.os.Bundle;
import android.telephony.mbms.StreamingServiceInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Actualloc extends AppCompatActivity {
    Button up2;
    EditText fullAddressBox, areaBox, cityBox, stateBox, countryBox, postalCodeBox;
    DatabaseReference databaseReference;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_actualloc);


        fullAddressBox = findViewById(R.id.et1);
        areaBox = findViewById(R.id.et2);
        cityBox = findViewById(R.id.et3);
        stateBox = findViewById(R.id.et5);
        countryBox = findViewById(R.id.et4);
        postalCodeBox = findViewById(R.id.et6);

        up2 = findViewById(R.id.up2);

        String fullAddress = getIntent().getStringExtra("et1");
        String area = getIntent().getStringExtra("et2");
        String city = getIntent().getStringExtra("et3");
        String state = getIntent().getStringExtra("et5");
        String country = getIntent().getStringExtra("et4");
        String postalCode = getIntent().getStringExtra("et6");

        fullAddressBox.setText(fullAddress);
        areaBox.setText(area);
        cityBox.setText(city);
        stateBox.setText(state);
        countryBox.setText(country);
        postalCodeBox.setText(postalCode);

        databaseReference = FirebaseDatabase.getInstance().getReference("Locations");
        up2.setOnClickListener( v -> {
            String fullAddr = fullAddressBox.getText().toString();
            String areaVal = areaBox.getText().toString();
            String cityVal = cityBox.getText().toString();
            String stateVal = stateBox.getText().toString();
            String countryVal = countryBox.getText().toString();
            String postalCodeVal = postalCodeBox.getText().toString();
            LocationData locationData = new LocationData(fullAddr, areaVal, cityVal, stateVal, countryVal, postalCodeVal);
            databaseReference.push().setValue(locationData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(Actualloc.this, "Data inserted successfully", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(Actualloc.this, "Data insertion failed", Toast.LENGTH_SHORT).show());

        });

    }
    public static class LocationData {
        public String fullAddress;
        public String area;
        public String city;
        public String state;
        public String country;
        public String postalCode;
         public LocationData() {}
        public LocationData(String fullAddress, String area, String city, String state, String country, String postalCode) {
             this.fullAddress=fullAddress;
             this.area=area;
             this.city=city;
             this.state=state;
             this.country=country;
             this.postalCode=postalCode;
        }
    }
}