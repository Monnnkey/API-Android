package com.example.myapplication;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface PlacesService {
    @GET("geocode/search")
    Call<PlaceResponse> searchPlaces(
            @Query("api_key") String apiKey,
            @Query("text") String text,
            @Query("size") int size,
            @Query("focus.point.lat") double lat,
            @Query("focus.point.lon") double lon,
            @Query("boundary.circle.lat") double boundaryLat,
            @Query("boundary.circle.lon") double boundaryLon,
            @Query("boundary.circle.radius") int radius
    );
}