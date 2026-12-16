package com.example.ucakrezervasyon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class RezervasyonYonetici {

    // ---- SINGLETON PATTERN BAŞLANGICI ----
    private static RezervasyonYonetici instance;

    public static RezervasyonYonetici getInstance() {
        if (instance == null) {
            instance = new RezervasyonYonetici();
        }
        return instance;
    }
    // ---- SINGLETON PATTERN BİTİŞİ ----

    private List<Ucus> mevcutUcuslar;
    private List<Rezervasyon> tumRezervasyonlar;

    private RezervasyonYonetici() {
        this.mevcutUcuslar = VeriOrnekleri.ornekUcuslariYukle();
        this.tumRezervasyonlar = new ArrayList<>();
    }

    // 1. Uçuş Arama İşlemi (Zorlaştırılmış Şans Mantığı)
    public List<Ucus> ucusAra(String kalkis, String varis, String tarihStr) {
        List<Ucus> bulunanlar = new ArrayList<>();

        if (kalkis == null || kalkis.trim().isEmpty() || varis == null || varis.trim().isEmpty()) {
            return mevcutUcuslar;
        }

        // Önce mevcut (sabit) örnek uçuşlarda arayalım
        for (Ucus u : mevcutUcuslar) {
            if (u.getKalkisSehri().equalsIgnoreCase(kalkis.trim()) &&
                    u.getVarisSehri().equalsIgnoreCase(varis.trim())) {
                bulunanlar.add(u);
            }
        }

        // Sabit uçuş yoksa, ihtimali %30'a düşürdük! (0 ile 99 arası sayı tut, 30'dan küçükse)
        if (bulunanlar.isEmpty()) {
            Random rand = new Random();
            boolean ucusBulunduMu = rand.nextInt(100) < 30;

            if (ucusBulunduMu) {
                Ucus dinamikUcus = VeriOrnekleri.dinamikUcusUret(kalkis, varis, tarihStr);
                // DİKKAT: Artık mevcutUcuslar.add(dinamikUcus) yapmıyoruz!
                // Hafızaya kazımadığı için her butona basışta baştan zar atacak.
                bulunanlar.add(dinamikUcus);
            }
        }

        return bulunanlar;
    }

    // 2. Rezervasyon Oluşturma İşlemi
    public Rezervasyon rezervasyonOlustur(Yolcu yolcu, Ucus ucus, Koltuk koltuk) {
        if (!koltuk.isMusaitMi()) {
            throw new IllegalStateException("Seçtiğiniz koltuk ne yazık ki dolu!");
        }

        koltuk.rezerveEt();

        String rzvNo = "PNR" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Rezervasyon yeniRezervasyon = new Rezervasyon(rzvNo, yolcu, ucus, koltuk);

        tumRezervasyonlar.add(yeniRezervasyon);

        return yeniRezervasyon;
    }

    // 3. Rezervasyon İptal İşlemi
    public void rezervasyonIptalEt(String rzvNo) {
        Rezervasyon rzv = rezervasyonBul(rzvNo);
        if (rzv != null) {
            rzv.iptalEt();
        } else {
            throw new IllegalArgumentException("Belirtilen PNR numarasıyla rezervasyon bulunamadı.");
        }
    }

    public Rezervasyon rezervasyonBul(String rzvNo) {
        for (Rezervasyon r : tumRezervasyonlar) {
            if (r.getRezervasyonNo().equals(rzvNo)) {
                return r;
            }
        }
        return null;
    }

    public List<Rezervasyon> getTumRezervasyonlar() {
        return tumRezervasyonlar;
    }
}