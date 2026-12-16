package com.example.ucakrezervasyon;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

public class Ekranlar {

    private static final String[] SEHIRLER = {
            "Adana", "Adıyaman", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin", "Balıkesir",
            "Batman", "Bingöl", "Bursa", "Çanakkale", "Denizli", "Diyarbakır", "Elazığ",
            "Erzincan", "Erzurum", "Eskişehir", "Gaziantep", "Hakkari", "Hatay", "Iğdır",
            "Isparta", "İstanbul", "İzmir", "Kahramanmaraş", "Kars", "Kastamonu", "Kayseri",
            "Kocaeli", "Konya", "Kütahya", "Malatya", "Mardin", "Muğla", "Muş", "Nevşehir",
            "Ordu", "Rize", "Samsun", "Siirt", "Sinop", "Sivas", "Şanlıurfa", "Şırnak",
            "Tekirdağ", "Tokat", "Trabzon", "Uşak", "Van", "Zonguldak"
    };

    private static final String ANA_BUTON = "-fx-background-color: #19B8C7; -fx-text-fill: white;"
            + "-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 11 22; -fx-cursor: hand;";
    private static final String IKINCI_BUTON = "-fx-background-color: transparent; -fx-text-fill: #19B8C7;"
            + "-fx-font-size: 13px; -fx-cursor: hand;";
    private static final String SIL_BUTON = ANA_BUTON + "-fx-background-color: #D64545;";
    private static final String KUTU = "-fx-font-size: 14px; -fx-background-color: #F4F7FB;"
            + "-fx-border-color: #D5DEEA; -fx-border-radius: 8; -fx-background-radius: 8; -fx-pref-height: 40;";
    private static final String KART = "-fx-background-color: white; -fx-background-radius: 16;"
            + "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.20), 25, 0, 0, 8);";

    public static void giris(Stage stage) {
        RezervasyonYonetici y = RezervasyonYonetici.getInstance();
        TextField kullanici = alan("Kullanıcı adı");
        PasswordField sifre = sifreAlani();

        Button girisBtn = buton("Giriş Yap", ANA_BUTON);
        girisBtn.setDefaultButton(true);
        girisBtn.setOnAction(e -> {
            if (!y.girisYap(kullanici.getText().trim(), sifre.getText())) {
                mesaj("Kullanıcı adı veya şifre yanlış. Hesabınız yoksa önce kayıt olun.");
            } else if (y.getAktif().isAdmin()) {
                admin(stage);
            } else {
                anaEkran(stage);
            }
        });

        Button kayitBtn = buton("Hesabın yok mu? Kayıt ol", IKINCI_BUTON);
        kayitBtn.setOnAction(e -> kayit(stage));

        kartGoster(stage, "Hoş geldin, uçuşuna devam et", kullanici, sifre, girisBtn, kayitBtn);
    }

    public static void kayit(Stage stage) {
        TextField adSoyad = alan("Ad soyad");
        TextField kullanici = alan("Kullanıcı adı");
        PasswordField sifre = sifreAlani();
        TextField eposta = alan("E-posta");
        TextField telefon = alan("Telefon (05XXXXXXXXX)");

        Button kaydet = buton("Kaydı Tamamla", ANA_BUTON);
        kaydet.setDefaultButton(true);
        kaydet.setOnAction(e -> {
            try {
                RezervasyonYonetici.getInstance().kayitOl(kullanici.getText().trim(), sifre.getText(),
                        adSoyad.getText().trim(), eposta.getText().trim(), telefon.getText().trim());
                mesaj("Kayıt başarılı, şimdi giriş yapabilirsiniz.");
                giris(stage);
            } catch (IllegalArgumentException ex) {
                mesaj(ex.getMessage());
            }
        });

        Button geri = buton("Girişe Dön", IKINCI_BUTON);
        geri.setOnAction(e -> giris(stage));

        kartGoster(stage, "Yeni hesap oluştur", adSoyad, kullanici, sifre, eposta, telefon, kaydet, geri);
    }

    public static void admin(Stage stage) {
        RezervasyonYonetici y = RezervasyonYonetici.getInstance();

        TableView<Ucus> tablo = new TableView<>(FXCollections.observableArrayList(y.getUcuslar()));
        tablo.getColumns().add(sutun("Uçuş No", Ucus::getUcusNo));
        tablo.getColumns().add(sutun("Kalkış", Ucus::getKalkisSehri));
        tablo.getColumns().add(sutun("Varış", Ucus::getVarisSehri));
        tablo.getColumns().add(sutun("Tarih / Saat", Ucus::getTarihSaat));
        tablo.getColumns().add(sutun("Fiyat", u -> u.getTemelFiyat() + " TL"));
        tablo.getColumns().add(sutun("Boş Koltuk", u -> String.valueOf(u.getBosKoltukSayisi())));
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablo.setPlaceholder(new Label("Henüz uçuş yok"));
        VBox.setVgrow(tablo, Priority.ALWAYS);

        TextField filtre = alan("🔍 Uçuş no veya şehir ara");
        Runnable yenile = () -> {
            Locale tr = Locale.forLanguageTag("tr");
            String aranan = filtre.getText().trim().toLowerCase(tr);
            tablo.getItems().setAll(y.getUcuslar().stream()
                    .filter(u -> (u.getUcusNo() + " " + u.getKalkisSehri() + " " + u.getVarisSehri())
                            .toLowerCase(tr).contains(aranan))
                    .collect(java.util.stream.Collectors.toList()));
        };
        filtre.textProperty().addListener((o, eski, yeni) -> yenile.run());

        TextField no = alan("TK500");
        ComboBox<String> kalkis = secim("Şehir seç", SEHIRLER);
        ComboBox<String> varis = secim("Şehir seç", SEHIRLER);
        DatePicker tarih = new DatePicker();
        tarih.setPromptText("Gün seç");
        tarih.setEditable(false);
        tarih.setStyle(KUTU);
        tarih.setDayCellFactory(d -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                setDisable(bos || gun.isBefore(LocalDate.now()));
            }
        });
        ComboBox<String> saat = secim("Saat seç", "06:00", "08:30", "10:00", "12:00",
                "14:30", "16:00", "18:30", "20:00", "22:30");
        TextField fiyat = alan("1500");

        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(6);
        String[] basliklar = {"Uçuş No", "Kalkış", "Varış", "Tarih", "Saat", "Fiyat (TL)"};
        Control[] alanlar = {no, kalkis, varis, tarih, saat, fiyat};
        for (int i = 0; i < alanlar.length; i++) {
            Label l = new Label(basliklar[i]);
            l.setStyle("-fx-text-fill: #68758A; -fx-font-weight: bold;");
            alanlar[i].setMaxWidth(Double.MAX_VALUE);
            form.add(l, i % 3, (i / 3) * 2);
            form.add(alanlar[i], i % 3, (i / 3) * 2 + 1);
        }
        for (int i = 0; i < 3; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(100.0 / 3);
            form.getColumnConstraints().add(c);
        }

        Button ekle = buton("+ Uçuş Ekle", ANA_BUTON);
        ekle.setOnAction(e -> {
            if (no.getText().isBlank() || kalkis.getValue() == null || varis.getValue() == null
                    || tarih.getValue() == null || saat.getValue() == null) {
                mesaj("Lütfen tüm alanları doldurun.");
                return;
            }
            if (kalkis.getValue().equals(varis.getValue())) {
                mesaj("Kalkış ve varış şehri aynı olamaz.");
                return;
            }
            if (!fiyat.getText().trim().matches("[1-9]\\d{0,6}")) {
                mesaj("Fiyat sıfırdan büyük tam sayı olmalı.");
                return;
            }
            String zaman = tarih.getValue().format(DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy", Locale.forLanguageTag("tr"))) + " " + saat.getValue();
            try {
                y.ucusEkle(no.getText().trim(), kalkis.getValue(), varis.getValue(), zaman, fiyat.getText().trim());
                yenile.run();
                mesaj("Uçuş eklendi.");
            } catch (IllegalArgumentException ex) {
                mesaj(ex.getMessage());
            }
        });

        Button sil = buton("Seçili Uçuşu Sil", SIL_BUTON);
        sil.setOnAction(e -> {
            Ucus u = tablo.getSelectionModel().getSelectedItem();
            if (u == null) {
                mesaj("Önce tablodan bir uçuş seçin.");
                return;
            }
            try {
                y.ucusSil(u);
                yenile.run();
            } catch (IllegalStateException ex) {
                mesaj(ex.getMessage());
            }
        });

        // Tablodan uçuş seçince bilgileri forma doldur
        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, u) -> {
            if (u == null) return;
            no.setText(u.getUcusNo());
            kalkis.setValue(u.getKalkisSehri());
            varis.setValue(u.getVarisSehri());
            fiyat.setText(String.valueOf(u.getTemelFiyat().intValue()));
            int son = u.getTarihSaat().lastIndexOf(' ');
            saat.setValue(u.getTarihSaat().substring(son + 1));
            try {
                tarih.setValue(LocalDate.parse(u.getTarihSaat().substring(0, son),
                        DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("tr"))));
            } catch (java.time.format.DateTimeParseException ex) {
                tarih.setValue(null);
            }
        });

        Button guncelle = buton("Saat / Fiyat Güncelle", ANA_BUTON + "-fx-background-color: #101D35;");
        guncelle.setOnAction(e -> {
            Ucus u = tablo.getSelectionModel().getSelectedItem();
            if (u == null) {
                mesaj("Önce tablodan bir uçuş seçin.");
                return;
            }
            if (!u.getUcusNo().equals(no.getText().trim()) || !u.getKalkisSehri().equals(kalkis.getValue())
                    || !u.getVarisSehri().equals(varis.getValue())) {
                mesaj("Uçuş no ve şehirler güncellenemez. Sadece tarih, saat ve fiyatı değiştirin.");
                return;
            }
            if (tarih.getValue() == null || tarih.getValue().isBefore(LocalDate.now())
                    || saat.getValue() == null || !fiyat.getText().trim().matches("[1-9]\\d{0,6}")) {
                mesaj("Geçerli bir tarih, saat ve fiyat girin.");
                return;
            }
            String zaman = tarih.getValue().format(DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy", Locale.forLanguageTag("tr"))) + " " + saat.getValue();
            try {
                y.ucusGuncelle(u, zaman, fiyat.getText().trim());
                yenile.run();
                tablo.refresh();
                mesaj("Uçuş güncellendi.");
            } catch (IllegalArgumentException ex) {
                mesaj(ex.getMessage());
            }
        });

        Button ara = buton("Uçuş Ara Ekranı", IKINCI_BUTON);
        ara.setOnAction(e -> anaEkran(stage));
        Button cikis = buton("Çıkış Yap", IKINCI_BUTON);
        cikis.setOnAction(e -> {
            y.cikisYap();
            giris(stage);
        });

        Label logo = new Label("SkyWay  |  Admin Paneli");
        logo.setStyle("-fx-text-fill: #19B8C7; -fx-font-size: 24px; -fx-font-weight: bold;");
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox ust = new HBox(10, logo, bosluk, ara, cikis);
        ust.setAlignment(Pos.CENTER_LEFT);
        ust.setStyle("-fx-background-color: #101D35; -fx-padding: 14 28;");

        VBox ekleKarti = new VBox(14, form, new HBox(12, ekle, guncelle, sil));
        ekleKarti.setStyle(KART + "-fx-padding: 20;");

        VBox orta = new VBox(14, ekleKarti, filtre, tablo);
        orta.setPadding(new Insets(22));
        VBox.setVgrow(orta, Priority.ALWAYS);

        VBox kok = new VBox(ust, orta);
        kok.setStyle("-fx-background-color: #F4F7FB;");
        stage.setScene(new Scene(kok, 1024, 768));
    }

    private static TableColumn<Ucus, String> sutun(String baslik, Function<Ucus, String> deger) {
        TableColumn<Ucus, String> s = new TableColumn<>(baslik);
        s.setCellValueFactory(h -> new SimpleStringProperty(deger.apply(h.getValue())));
        return s;
    }

    private static ComboBox<String> secim(String ipucu, String... degerler) {
        ComboBox<String> c = new ComboBox<>(FXCollections.observableArrayList(degerler));
        c.setPromptText(ipucu);
        c.setVisibleRowCount(10);
        c.setStyle(KUTU);
        return c;
    }

    private static Button buton(String yazi, String stil) {
        Button b = new Button(yazi);
        b.setStyle(stil);
        return b;
    }

    private static PasswordField sifreAlani() {
        PasswordField p = new PasswordField();
        p.setPromptText("Şifre (en az 4 karakter)");
        p.setStyle(KUTU);
        return p;
    }

    private static TextField alan(String ipucu) {
        TextField t = new TextField();
        t.setPromptText(ipucu);
        t.setStyle(KUTU);
        return t;
    }

    private static void kartGoster(Stage stage, String altBaslik, Node... parcalar) {
        Label logo = new Label("✈ SkyWay");
        logo.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #101D35;");
        Label alt = new Label(altBaslik);
        alt.setStyle("-fx-font-size: 14px; -fx-text-fill: #68758A;");

        VBox kart = new VBox(12, logo, alt);
        for (Node n : parcalar) {
            if (n instanceof Button) ((Button) n).setMaxWidth(Double.MAX_VALUE);
            kart.getChildren().add(n);
        }
        kart.setAlignment(Pos.CENTER);
        kart.setMaxSize(400, Region.USE_PREF_SIZE);
        kart.setPadding(new Insets(36));
        kart.setStyle(KART);

        StackPane zemin = new StackPane(kart);
        zemin.setStyle("-fx-background-color: linear-gradient(to bottom right, #101D35, #1C4E80, #19B8C7);");
        stage.setScene(new Scene(zemin, 1024, 768));
    }

    private static void anaEkran(Stage stage) {
        try {
            stage.setScene(new Scene(FXMLLoader.load(Ekranlar.class.getResource("/fxml/ana-ekran.fxml")), 1024, 768));
        } catch (java.io.IOException e) {
            e.printStackTrace();
            mesaj("Ana ekran açılamadı.");
        }
    }

    private static void mesaj(String m) {
        new Alert(Alert.AlertType.INFORMATION, m).showAndWait();
    }
}