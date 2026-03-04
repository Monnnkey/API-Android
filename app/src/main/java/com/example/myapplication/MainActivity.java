package com.example.myapplication;

import android.os.Bundle;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private MapView mapView;
    private PlacesService placesService;
    private SearchView search;
    private List<Marker> currentMarkers = new ArrayList<>();

    private static final String API_KEY = "eyJvcmciOiI1YjNjZTM1OTc4NTExMTAwMDFjZjYyNDgiLCJpZCI6IjFmYWFhZTRjYjE3YTQ4NGY5YjE1ZTRkYTFkOGYwYzU1IiwiaCI6Im11cm11cjY0In0=";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Configuration.getInstance().setUserAgentValue(getPackageName());

        mapView = findViewById(R.id.mapView4);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(new GeoPoint(52.729967, 15.238876));

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.openrouteservice.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        placesService = retrofit.create(PlacesService.class);
        searchLocation();
    }

    public void searchLocation() {
        search = findViewById(R.id.searchView2);
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                search.clearFocus();
                findLocation(query);
                return true;
            }
        });
    }

    private void findLocation(String query) {
        double centerLat = mapView.getMapCenter().getLatitude();
        double centerLon = mapView.getMapCenter().getLongitude();

        placesService.searchPlaces(API_KEY, query, 20, centerLat, centerLon, centerLat, centerLon, 15)
                .enqueue(new Callback<PlaceResponse>() {

                    @Override
                    public void onResponse(Call<PlaceResponse> call, Response<PlaceResponse> response) {
                        if (response.isSuccessful()) {

                            for (Marker marker : currentMarkers) {
                                mapView.getOverlays().remove(marker);
                            }
                            currentMarkers.clear();

                            for (PlaceResponse.Features feature : response.body().getFeatures()) {
                                double[] coords = feature.getGeometry().getCoordinates();
                                double lat = coords[1];
                                double lon = coords[0];
                                String label = feature.getProperties().getLabel();

                                GeoPoint point = new GeoPoint(lat, lon);

                                Marker marker = new Marker(mapView);
                                marker.setPosition(point);
                                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                                marker.setTitle(label);
                                mapView.getOverlays().add(marker);
                                currentMarkers.add(marker);
                            }

                            mapView.invalidate();
                            Toast.makeText(MainActivity.this,
                                    "Znaleziono: " + currentMarkers.size() + " miejsc",
                                    Toast.LENGTH_SHORT).show();

                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Nie znaleziono miejsc w promieniu 5km",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<PlaceResponse> call, Throwable t) {
                        Toast.makeText(MainActivity.this,
                                "Błąd połączenia: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}