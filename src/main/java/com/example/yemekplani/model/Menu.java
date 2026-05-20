package com.example.yemekplani.model;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.WeekFields;

public class Menu {
    private int menuId;
    private LocalDate tarih;
    private Yemek anaYemek;
    private Yemek corba;
    private Yemek yanYemek;
    private Yemek tatli;
    private boolean tatilMi;
    private Yemek diger;


    public Menu() {}

    public Menu(LocalDate tarih, Yemek anaYemek) {
        this.tarih = tarih;
        this.anaYemek = anaYemek;
    }

    public Menu(LocalDate tarih, Yemek anaYemek, Yemek corba) {
        this.tarih = tarih;
        this.anaYemek = anaYemek;
        this.corba = corba;
    }

    public Menu(LocalDate tarih, Yemek anaYemek, Yemek corba, Yemek yanYemek, Yemek tatli) {
        this.tarih = tarih;
        this.anaYemek = anaYemek;
        this.corba = corba;
        this.yanYemek = yanYemek;
        this.tatli = tatli;
    }

    public Menu(LocalDate tarih, boolean tatilMi) {
        this.tarih = tarih;
        this.tatilMi = tatilMi;
    }

    public Yemek getDiger() { return diger; }
    public void setDiger(Yemek diger) { this.diger = diger; }
    public String getDigerAdi() { return diger != null ? diger.getAd() : ""; }

    public int getMenuId() { return menuId; }
    public void setMenuId(int menuId) { this.menuId = menuId; }
    public LocalDate getTarih() { return tarih; }
    public void setTarih(LocalDate tarih) { this.tarih = tarih; }
    public Yemek getAnaYemek() { return anaYemek; }
    public void setAnaYemek(Yemek anaYemek) { this.anaYemek = anaYemek; }
    public Yemek getCorba() { return corba; }
    public void setCorba(Yemek corba) { this.corba = corba; }
    public Yemek getYanYemek() { return yanYemek; }
    public void setYanYemek(Yemek yanYemek) { this.yanYemek = yanYemek; }
    public Yemek getTatli() { return tatli; }
    public void setTatli(Yemek tatli) { this.tatli = tatli; }
    public boolean isTatilMi() { return tatilMi; }
    public void setTatilMi(boolean tatilMi) { this.tatilMi = tatilMi; }

    public int getAnaYemekId() { return anaYemek != null ? anaYemek.getYemekID() : -1; }
    public int getCorbaId() { return corba != null ? corba.getYemekID() : -1; }
    public int getYanYemekId() { return yanYemek != null ? yanYemek.getYemekID() : -1; }
    public int getTatliId() { return tatli != null ? tatli.getYemekID() : -1; }

    public String getAnaYemekAdi() { return anaYemek != null ? anaYemek.getAd() : ""; }
    public String getCorbaAdi() { return corba != null ? corba.getAd() : ""; }
    public String getYanYemekAdi() { return yanYemek != null ? yanYemek.getAd() : ""; }
    public String getTatliAdi() { return tatli != null ? tatli.getAd() : ""; }

    public DayOfWeek getGunAdi() { return tarih.getDayOfWeek(); }
    public int getHaftaNumarasi() { return tarih.get(WeekFields.ISO.weekOfWeekBasedYear()); }

    public String getGunAdiTurkce() {
        return switch(tarih.getDayOfWeek()) {
            case MONDAY -> "Pazartesi";
            case TUESDAY -> "Salı";
            case WEDNESDAY -> "Çarşamba";
            case THURSDAY -> "Perşembe";
            case FRIDAY -> "Cuma";
            case SATURDAY -> "Cumartesi";
            case SUNDAY -> "Pazar";
        };
    }

    public int getToplamKalori() {
        int toplam = 0;
        if (anaYemek != null) toplam += anaYemek.getKalori();
        if (corba != null) toplam += corba.getKalori();
        if (yanYemek != null) toplam += yanYemek.getKalori();
        if (tatli != null) toplam += tatli.getKalori();
        if (diger != null) toplam += diger.getKalori();
        return toplam;
    }

    @Override
    public String toString() {
        return "Menu{menuId=" + menuId +
                ", tarih=" + tarih +
                ", anaYemek=" + anaYemek +
                ", corba=" + corba +
                ", yanYemek=" + yanYemek +
                ", tatli=" + tatli +
                ", tatilMi=" + tatilMi +
                '}';
    }
}

