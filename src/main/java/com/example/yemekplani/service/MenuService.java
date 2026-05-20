package com.example.yemekplani.service;

import com.example.yemekplani.dao.KullaniciGunKuraliDAO;
import com.example.yemekplani.dao.KullaniciTercihDAO;
import com.example.yemekplani.dao.YemekDAO;
import com.example.yemekplani.model.Menu;
import com.example.yemekplani.model.Yemek;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MenuService {
    private final YemekDAO yemekDAO = new YemekDAO();
    private final KullaniciGunKuraliDAO kuralDAO = new KullaniciGunKuraliDAO();

    public List<Menu> GeneratePlan(LocalDate startDate, LocalDate endDate) {
        System.out.println("=== MENÜ OLUŞTURMA BAŞLADI ===");
        List<Yemek> allFoods = yemekDAO.findAll();
        Map<String, Set<String>> preferences = getUserPreferencesFromDB();
        List<Menu> plan = new ArrayList<>();
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            DayOfWeek dayOfWeek = currentDate.getDayOfWeek();
            String dayName = getDayNameInTurkish(dayOfWeek);

            if (preferences.containsKey(dayName)) {
                Set<String> dayPreferences = preferences.get(dayName);

                if (isRealHoliday(currentDate)) {
                    plan.add(new Menu(currentDate, true));
                } else {
                    Menu dailyMenu = createDailyMenu(currentDate, dayPreferences, allFoods);
                    plan.add(dailyMenu);
                }
            } else {
                Menu emptyMenu = new Menu();
                emptyMenu.setTarih(currentDate);
                emptyMenu.setTatilMi(false);
                plan.add(emptyMenu);
            }
            currentDate = currentDate.plusDays(1);
        }

        System.out.println("=== OLUŞTURULAN MENÜ BOYUTU: " + plan.size() + " ===");
        return plan;
    }

    private boolean isRealHoliday(LocalDate date) {
        return false;
    }

    private Menu createDailyMenu(LocalDate date, Set<String> preferences, List<Yemek> allFoods) {
        System.out.println("--- " + getDayNameInTurkish(date.getDayOfWeek()) + " (" + date + ") ---");
        System.out.println("Tercihler: " + preferences);
        Menu menu = new Menu();
        menu.setTarih(date);
        menu.setTatilMi(false);

        if (preferences.contains("Et") || preferences.contains("Sebze") ||
                preferences.contains("Bakliyat") || preferences.contains("Kıyma")) {
            Set<String> anaYemekKategorileri = new HashSet<>();
            if (preferences.contains("Et")) anaYemekKategorileri.add("Et");
            if (preferences.contains("Sebze")) anaYemekKategorileri.add("Sebze");
            if (preferences.contains("Bakliyat")) anaYemekKategorileri.add("Bakliyat");
            if (preferences.contains("Kıyma")) anaYemekKategorileri.add("Kıyma");
            Yemek anaYemek = selectRandomFoodByCategory(allFoods, anaYemekKategorileri, null);
            menu.setAnaYemek(anaYemek);
        }

        if (preferences.contains("Çorba")) {
            Yemek corba = selectRandomFoodByCategory(allFoods, Collections.singleton("Çorba"), null);
            menu.setCorba(corba);
        }

        if (preferences.contains("Yan Yemek")) {
            Yemek yanYemek = selectRandomFoodByCategory(allFoods, Collections.singleton("Yan Yemek"), null);
            menu.setYanYemek(yanYemek);
        }

        if (preferences.contains("Tatlı")) {
            Yemek tatli = selectRandomFoodByCategory(allFoods, Collections.singleton("Tatlı"), null);
            menu.setTatli(tatli);
        }

        if (preferences.contains("Diğer")) {
            Yemek diger = selectRandomFoodByCategory(allFoods, Collections.singleton("Diğer"), null);
            menu.setDiger(diger);
        }

        System.out.println("Seçilenler:");
        System.out.println("  Ana Yemek: " + (menu.getAnaYemek() != null ? menu.getAnaYemek().getAd() : "YOK"));
        System.out.println("  Çorba: " + (menu.getCorba() != null ? menu.getCorba().getAd() : "YOK"));
        System.out.println("  Yan Yemek: " + (menu.getYanYemek() != null ? menu.getYanYemek().getAd() : "YOK"));
        System.out.println("  Tatlı: " + (menu.getTatli() != null ? menu.getTatli().getAd() : "YOK"));
        System.out.println("  Diğer: " + (menu.getDiger() != null ? menu.getDigerAdi() : "YOK")); // YENİ

        return menu;
    }

    private Yemek selectRandomFoodByCategory(List<Yemek> allFoods, Set<String> categories, String defaultCategory) {
        List<Yemek> filteredFoods = allFoods.stream()
                .filter(food -> categories.contains(food.getKategori()))
                .collect(Collectors.toList());

        if (filteredFoods.isEmpty() && defaultCategory != null) {
            filteredFoods = allFoods.stream()
                    .filter(food -> food.getKategori().equals(defaultCategory))
                    .collect(Collectors.toList());
        }

        if (filteredFoods.isEmpty()) {
            return null;
        }

        Random random = new Random();
        return filteredFoods.get(random.nextInt(filteredFoods.size()));
    }

    private Map<String, Set<String>> getUserPreferencesFromDB() {
        int preferenceId = KullaniciTercihDAO.getOrCreateTercih();
        return kuralDAO.findMapByTercih(preferenceId);
    }

    private boolean isHoliday(LocalDate date) {
        return false;
    }

    private String getDayNameInTurkish(DayOfWeek dayOfWeek) {
        switch (dayOfWeek) {
            case MONDAY: return "Pazartesi";
            case TUESDAY: return "Salı";
            case WEDNESDAY: return "Çarşamba";
            case THURSDAY: return "Perşembe";
            case FRIDAY: return "Cuma";
            case SATURDAY: return "Cumartesi";
            case SUNDAY: return "Pazar";
            default: return dayOfWeek.toString();
        }
    }
}

