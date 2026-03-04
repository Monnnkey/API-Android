package com.example.myapplication;

import java.util.List;

public class PlaceResponse {
    private Features[] features;

    public Features[] getFeatures() {
        return features;
    }

    public static class Features {
        private Geometry geometry;
        private Properties properties;

        public Geometry getGeometry() { return geometry; }
        public Properties getProperties() { return properties; }
    }

    public static class Geometry {
        private double[] coordinates;

        public double[] getCoordinates() { return coordinates; }
    }

    public static class Properties {
        private String label;

        public String getLabel() { return label; }
    }
}