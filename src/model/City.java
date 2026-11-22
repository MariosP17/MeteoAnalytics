package model;


public class City {
    private int id;
    private String name;
    private double Latitude;
    private double Longitude;

    public City(int id, String name, double Latitude, double Longitude) {
        this.id = id;
        this.name = name;
        this.Latitude = Latitude;
        this.Longitude = Longitude;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getLatitude() {
        return Latitude;
    }

    public void setLatitude(double latitude) {
        this.Latitude = latitude;
    }

    public double getLongitude() {
        return Longitude;
    }

    public void setLongitude(double longitude) {
        this.Longitude = longitude;
    }

    public void setCoordinates(double lat, double lon){
        this.Latitude = lat;
        this.Longitude = lon;
    }

    public Coordinates getCoordinates(){
        return new Coordinates(Latitude,Longitude);
    }


}

