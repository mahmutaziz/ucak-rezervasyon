package com.example.ucakrezervasyon;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class RezervasyonYonetici {

    private static RezervasyonYonetici instance;

    public static RezervasyonYonetici getInstance() {
        if (instance == null) {
            instance = new RezervasyonYonetici();
        }
        return instance;
    }

    private List<Ucus> mevcutUcuslar;
    private List<Rezervasyon> tumRezervasyonlar;

    private final java.io.File dosya = new java.io.File(System.getProperty("user.home"), "skyway.dat");
    private List<Kullanici> kullanicilar = new ArrayList<>();
    private Kullanici aktif;

    public Kullanici getAktif() { return aktif; }
    public void cikisYap() { aktif = null; }

    public boolean girisYap(String ad, String sifre) {
        for (Kullanici k : kullanicilar) {
            if (k.getKullaniciAdi().equals(ad) && k.sifreDogruMu(sifre)) { aktif = k; return true; }
        }
        return false;
    }

    public void kayitOl(String ad, String sifre, String adSoyad, String eposta, String telefon) {
        if (!eposta.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Geçerli bir e-posta girin.");
        if (!telefon.matches("\\d{11}"))
            throw new IllegalArgumentException("Telefon 11 rakam olmalı (05XXXXXXXXX).");
        if (ad.isEmpty() || adSoyad.isEmpty() || sifre.length() < 4)
            throw new IllegalArgumentException("Tüm alanları doldurun (şifre en az 4 karakter).");
        for (Kullanici k : kullanicilar) {
            if (k.getKullaniciAdi().equals(ad)) throw new IllegalArgumentException("Bu kullanıcı adı alınmış.");
        }
        Kullanici yeni = new Kullanici(ad, sifre, adSoyad);
        yeni.iletisimAyarla(eposta, telefon);
        kullanicilar.add(yeni);
        kaydet();
    }

    public List<Ucus> getUcuslar() { return mevcutUcuslar; }

    public void ucusEkle(String no, String kalkis, String varis, String tarih, String fiyat) {
        for (Ucus u : mevcutUcuslar) {
            if (u.getUcusNo().equals(no) && u.getTarihSaat().equals(tarih))
                throw new IllegalArgumentException("Bu uçuş zaten var.");
        }
        Ucus u = new Ucus(no, kalkis, varis, tarih, new java.math.BigDecimal(fiyat));
        VeriOrnekleri.koltuklariDoldur(u);
        mevcutUcuslar.add(u);
        kaydet();
    }

    public void ucusGuncelle(Ucus secili, String tarihSaat, String fiyat) {
        for (Ucus u : mevcutUcuslar) {
            if (u != secili && u.getUcusNo().equals(secili.getUcusNo()) && u.getTarihSaat().equals(tarihSaat))
                throw new IllegalArgumentException("Bu uçuş numarasıyla o saatte başka uçuş var.");
        }
        secili.guncelle(tarihSaat, new java.math.BigDecimal(fiyat));
        kaydet();
    }

    public void ucusSil(Ucus u) {
        for (Rezervasyon r : tumRezervasyonlar) {
            if (r.getUcus() == u && r.getDurum().equals("ONAYLANDI"))
                throw new IllegalStateException("Bu uçuşta aktif rezervasyon var, silinemez.");
        }
        mevcutUcuslar.remove(u);
        kaydet();
    }

    public List<Rezervasyon> getBenimRezervasyonlarim() {
        List<Rezervasyon> liste = new ArrayList<>();
        for (Rezervasyon r : tumRezervasyonlar) {
            if (aktif != null && (aktif.isAdmin() || aktif.getKullaniciAdi().equals(r.getSahip()))) liste.add(r);
        }
        return liste;
    }

    private void kaydet() {
        try (java.io.ObjectOutputStream o = new java.io.ObjectOutputStream(new java.io.FileOutputStream(dosya))) {
            o.writeObject(new Object[]{mevcutUcuslar, tumRezervasyonlar, kullanicilar});
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private boolean yukle() {
        if (!dosya.exists()) return false;
        try (java.io.ObjectInputStream i = new java.io.ObjectInputStream(new java.io.FileInputStream(dosya))) {
            Object[] v = (Object[]) i.readObject();
            mevcutUcuslar = (List<Ucus>) v[0];
            tumRezervasyonlar = (List<Rezervasyon>) v[1];
            kullanicilar = (List<Kullanici>) v[2];
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private RezervasyonYonetici() {
        if (yukle()) {
            tarifeEkle();
            return;
        }
        this.mevcutUcuslar = VeriOrnekleri.ornekUcuslariYukle();
        this.tumRezervasyonlar = new ArrayList<>();
        kullanicilar.add(new Kullanici("admin", "admin123", "Yönetici"));
        tarifeEkle();
        kaydet();
    }

    // Popüler rotaların 7 günlük hazır tarifesi (bir kez eklenir)
    private void tarifeEkle() {
        for (Ucus u : mevcutUcuslar) {
            if (u.getUcusNo().startsWith("SW")) return;
        }
        String[][] rotalar = {
                {"İstanbul", "Ankara"}, {"İstanbul", "İzmir"}, {"İstanbul", "Antalya"},
                {"İstanbul", "Trabzon"}, {"İstanbul", "Diyarbakır"}, {"İstanbul", "Bingöl"},
                {"Ankara", "İzmir"}, {"Ankara", "Antalya"}, {"Ankara", "Van"}, {"İzmir", "Gaziantep"}
        };
        String[] saatler = {"08:30", "10:00", "12:00", "14:30", "16:00", "18:30", "20:00"};
        java.time.format.DateTimeFormatter bicim = java.time.format.DateTimeFormatter.ofPattern(
                "dd MMMM yyyy", java.util.Locale.forLanguageTag("tr"));
        for (int gun = 1; gun <= 7; gun++) {
            String tarih = java.time.LocalDate.now().plusDays(gun).format(bicim);
            for (int i = 0; i < rotalar.length; i++) {
                for (int yon = 0; yon < 2; yon++) {
                    String saat = saatler[(i + yon * 3) % saatler.length];
                    Ucus u = new Ucus("SW" + (100 + i * 2 + yon), rotalar[i][yon], rotalar[i][1 - yon],
                            tarih + " " + saat, java.math.BigDecimal.valueOf(1100 + i * 120));
                    VeriOrnekleri.koltuklariDoldur(u);
                    mevcutUcuslar.add(u);
                }
            }
        }
        kaydet();
    }

    // Hiç uçuşu olmayan rotaya 3 haftalık rastgele sefer ekler (sunumda boş kalmasın)
    public void rotayiDoldur(String kalkis, String varis) {
        for (Ucus u : mevcutUcuslar) {
            if (u.getKalkisSehri().equalsIgnoreCase(kalkis) && u.getVarisSehri().equalsIgnoreCase(varis)) return;
        }
        java.util.Random r = new java.util.Random();
        String[] saatler = {"06:00", "08:30", "10:00", "12:00", "14:30", "16:00", "18:30", "20:00", "22:30"};
        java.time.format.DateTimeFormatter bicim = java.time.format.DateTimeFormatter.ofPattern(
                "dd MMMM yyyy", java.util.Locale.forLanguageTag("tr"));
        String no = "RS" + (1000 + r.nextInt(9000));
        for (int gun = 1 + r.nextInt(2); gun <= 21; gun += 2 + r.nextInt(3)) {
            String zaman = java.time.LocalDate.now().plusDays(gun).format(bicim)
                    + " " + saatler[r.nextInt(saatler.length)];
            Ucus u = new Ucus(no, kalkis, varis, zaman, java.math.BigDecimal.valueOf(900 + r.nextInt(17) * 100));
            VeriOrnekleri.koltuklariDoldur(u);
            mevcutUcuslar.add(u);
        }
        kaydet();
    }

    public List<Ucus> ucusAra(String kalkis, String varis, String tarihStr) {
        List<Ucus> bulunanlar = new ArrayList<>();
        if (kalkis == null || kalkis.trim().isEmpty() || varis == null || varis.trim().isEmpty()) {
            return mevcutUcuslar;
        }

        for (Ucus u : mevcutUcuslar) {
            if (u.getKalkisSehri().equalsIgnoreCase(kalkis.trim()) && u.getVarisSehri().equalsIgnoreCase(varis.trim())) {
                if (tarihStr.equals("Tarih Belirtilmedi") || u.getTarihSaat().contains(tarihStr)) {
                    bulunanlar.add(u);
                }
            }
        }

        return bulunanlar;
    }

    public Rezervasyon rezervasyonOlustur(Yolcu yolcu, Ucus ucus, Koltuk koltuk, String bagajTuru, double bagajFiyati, String cinsiyet) {
        if (!koltuk.isMusaitMi()) {
            throw new IllegalStateException("Seçtiğiniz koltuk ne yazık ki dolu!");
        }

        koltuk.rezerveEt(cinsiyet);
        String rzvNo = "PNR" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Rezervasyon yeniRezervasyon = new Rezervasyon(rzvNo, yolcu, ucus, koltuk, bagajTuru, bagajFiyati);
        yeniRezervasyon.setSahip(aktif.getKullaniciAdi());
        tumRezervasyonlar.add(yeniRezervasyon);
        kaydet();

        return yeniRezervasyon;
    }

    public void rezervasyonIptalEt(String rzvNo) {
        Rezervasyon rzv = rezervasyonBul(rzvNo);
        if (rzv != null) { rzv.iptalEt(); kaydet(); }
        else { throw new IllegalArgumentException("Rezervasyon bulunamadı."); }
    }

    public Rezervasyon rezervasyonBul(String rzvNo) {
        for (Rezervasyon r : tumRezervasyonlar) {
            if (r.getRezervasyonNo().equals(rzvNo)) return r;
        }
        return null;
    }

    public List<Rezervasyon> getTumRezervasyonlar() {
        return tumRezervasyonlar;
    }
}