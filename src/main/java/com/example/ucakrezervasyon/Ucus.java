package com.example.ucakrezervasyon;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Ucus implements java.io.Serializable {
    private static final long serialVersionUID = 2593821736920549326L; // eski kayıtlar okunabilsin
    private String ucusNo;
    private String kalkisSehri;
    private String varisSehri;
    private String tarihSaat; // Basitlik adına String tutuyoruz, örn: "12 Kasım 2026, 14:30"
    private BigDecimal temelFiyat;

    // Composition - Bir uçuşun birden çok koltuğu vardır
    private List<Koltuk> koltuklar;

    public Ucus(String ucusNo, String kalkisSehri, String varisSehri, String tarihSaat, BigDecimal temelFiyat) {
        // Kapsülleme ile hatalı veriyi engelleme
        if (kalkisSehri.equalsIgnoreCase(varisSehri)) {
            throw new IllegalArgumentException("Kalkış ve varış şehri aynı olamaz.");
        }
        if (temelFiyat.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fiyat sıfırdan küçük olamaz.");
        }

        this.ucusNo = ucusNo;
        this.kalkisSehri = kalkisSehri;
        this.varisSehri = varisSehri;
        this.tarihSaat = tarihSaat;
        this.temelFiyat = temelFiyat;
        this.koltuklar = new ArrayList<>();
    }

    // Uçuşa koltuk ekleme metodu
    public void koltukEkle(Koltuk koltuk) {
        this.koltuklar.add(koltuk);
    }

    // Uçuşun koltuk listesini döndürür
    public List<Koltuk> getKoltuklar() {
        return koltuklar;
    }

    // Belirli bir numaraya sahip koltuğu bulur
    public Koltuk koltukBul(String koltukNo) {
        for (Koltuk k : koltuklar) {
            if (k.getKoltukNo().equals(koltukNo)) {
                return k;
            }
        }
        return null; // Koltuk bulunamadıysa
    }

    // Boş koltuk sayısını hesaplar
    public int getBosKoltukSayisi() {
        int bos = 0;
        for (Koltuk k : koltuklar) {
            if (k.isMusaitMi()) {
                bos++;
            }
        }
        return bos;
    }

    // Temel Getter Metotları
    public String getUcusNo() { return ucusNo; }
    public String getKalkisSehri() { return kalkisSehri; }
    public String getVarisSehri() { return varisSehri; }
    public String getTarihSaat() { return tarihSaat; }
    public BigDecimal getTemelFiyat() { return temelFiyat; }

    // Admin uçuşun saatini ve fiyatını değiştirebilir (kesilmiş biletlerin tutarı değişmez)
    public void guncelle(String yeniTarihSaat, BigDecimal yeniFiyat) {
        this.tarihSaat = yeniTarihSaat;
        this.temelFiyat = yeniFiyat;
    }

    // Listelerde güzel görünmesi için
    @Override
    public String toString() {
        return ucusNo + " | " + kalkisSehri + " -> " + varisSehri + " (" + tarihSaat + ")";
    }
}