package com.example.mypartinmajor;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat; // New Import for text color fix
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

// PLACES API IMPORTS
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.AutocompletePrediction;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest;
import com.google.android.libraries.places.api.net.PlacesClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Popuplogic extends BottomSheetDialogFragment {


    public interface OnPlaceClickListener {
        void onPlaceClick(AutocompletePrediction prediction);
    }

    private EditText searchBar;
    private RecyclerView placesRecyclerView;
    private PlacesClient placesClient;
    private PlacesAdapter placesAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_location_popup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        if (!Places.isInitialized()) {
            Places.initialize(requireContext(), "AIzaSyA6LA5kY1ZSf0-8S8iNxjqtKzNnxpJE9sk");
        }
        placesClient = Places.createClient(requireContext());

        searchBar = view.findViewById(R.id.popup_search_bar);
        placesRecyclerView = view.findViewById(R.id.popup_places_recycler);

        setupSearchBar();


        view.findViewById(R.id.btnOptionAuto).setOnClickListener(v -> {
            dismiss();
            Intent intent = new Intent(getContext(), LocDetail.class);
            intent.putExtra("USE_GPS", true);
            startActivity(intent);
        });


        view.findViewById(R.id.btnOptionMap).setOnClickListener(v -> {
            dismiss();
            Intent intent = new Intent(getContext(), LocDetail.class);
            intent.putExtra("USE_GPS", false);
            startActivity(intent);
        });
    }

    private void setupSearchBar() {
        placesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        placesAdapter = new PlacesAdapter(new ArrayList<>(), prediction -> {
            String placeId = prediction.getPlaceId();
            List<Place.Field> placeFields = Arrays.asList(Place.Field.LAT_LNG);
            FetchPlaceRequest request = FetchPlaceRequest.newInstance(placeId, placeFields);

            placesClient.fetchPlace(request).addOnSuccessListener((response) -> {
                Place place = response.getPlace();
                if (place.getLatLng() != null) {
                    dismiss();
                    Intent intent = new Intent(getContext(), LocDetail.class);
                    intent.putExtra("LAT", place.getLatLng().latitude);
                    intent.putExtra("LNG", place.getLatLng().longitude);
                    intent.putExtra("USE_GPS", false);
                    startActivity(intent);
                }
            }).addOnFailureListener((exception) -> {
                Toast.makeText(getContext(), "Error fetching location coordinates", Toast.LENGTH_SHORT).show();
            });
        });

        placesRecyclerView.setAdapter(placesAdapter);

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().length() > 2) {
                    findPlaces(s.toString());
                } else {
                    placesRecyclerView.setVisibility(View.GONE);
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void findPlaces(String query) {
        FindAutocompletePredictionsRequest request = FindAutocompletePredictionsRequest.builder()
                .setQuery(query)
                .build();

        placesClient.findAutocompletePredictions(request).addOnSuccessListener((response) -> {

            placesAdapter.setPredictions(response.getAutocompletePredictions());
            placesRecyclerView.setVisibility(response.getAutocompletePredictions().isEmpty() ? View.GONE : View.VISIBLE);
        }).addOnFailureListener((exception) -> {

            Log.e("PlacesAPI", "Autocomplete failed:", exception);
            String errorMsg = "Search Error: " + exception.getMessage();
            Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
            placesRecyclerView.setVisibility(View.GONE);
        });
    }

    private class PlacesAdapter extends RecyclerView.Adapter<PlacesAdapter.PlaceViewHolder> {
        private List<AutocompletePrediction> predictions;
        private final OnPlaceClickListener listener;

        public PlacesAdapter(List<AutocompletePrediction> predictions, OnPlaceClickListener listener) {
            this.predictions = predictions;
            this.listener = listener;
        }

        public void setPredictions(List<AutocompletePrediction> predictions) {
            this.predictions = predictions;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new PlaceViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
            AutocompletePrediction prediction = predictions.get(position);

            holder.text1.setText(prediction.getPrimaryText(null));
            holder.text2.setText(prediction.getSecondaryText(null));
            holder.itemView.setOnClickListener(v -> listener.onPlaceClick(prediction));
        }

        @Override
        public int getItemCount() {
            return predictions.size();
        }

        class PlaceViewHolder extends RecyclerView.ViewHolder {
            TextView text1, text2;
            public PlaceViewHolder(@NonNull View itemView) {
                super(itemView);
                text1 = itemView.findViewById(android.R.id.text1);
                text2 = itemView.findViewById(android.R.id.text2);


                try {
                    int darkColor = ContextCompat.getColor(itemView.getContext(), android.R.color.black);
                    text1.setTextColor(darkColor);
                    text2.setTextColor(darkColor);
                } catch (Exception e) {

                    Log.e("ColorFix", "Failed to apply color fix: " + e.getMessage());
                }
            }
        }
    }
}