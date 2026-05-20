package com.example.yemekplani.model;

public class Yemek {
    private int yemekID;
    private String ad;
    private String kategori;
    private int kalori;
    private String tarif;

    public int getYemekID() { return yemekID; }
    public void setYemekID(int yemekID) { this.yemekID = yemekID; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public int getKalori() { return kalori; }
    public void setKalori(int kalori) { this.kalori = kalori; }

    public String getTarif() { return tarif; }
    public void setTarif(String tarif) { this.tarif = tarif; }

    @Override
    public String toString() {
        return ad + " (" + kategori + ") – " + kalori + " kalori";
    }
}

