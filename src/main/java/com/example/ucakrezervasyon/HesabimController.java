package com.example.ucakrezervasyon;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;

public class HesabimController {

    // Profil Bilgileri
    @FXML private Label lblAdSoyad;
    @FXML private Label lblEposta;
    @FXML private Label lblTelefon;

    // Seyahat Tablosu
    @FXML private TableView<Rezervasyon> tableSeyahatler;
    @FXML private TableColumn<Rezervasyon, String> colPnr;
    @FXML private TableColumn<Rezervasyon, String> colRota;
    @FXML private TableColumn<Rezervasyon, String> colTarih;
    @FXML private TableColumn<Rezervasyon, String> colDurum;

    @FXML
    public void initialize() {
        // Tablo Sütunlarını Bağlama
        colPnr.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRezervasyonNo()));
        colRota.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUcus().getKalkisSehri() + " ➔ " + cellData.getValue().getUcus().getVarisSehri()));
        colTarih.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUcus().getTarihSaat()));
        colDurum.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDurum()));

        verileriYukle();

        // Bilete çift tıklayınca detayları göster
        tableSeyahatler.setRowFactory(tv -> {
            javafx.scene.control.TableRow<Rezervasyon> satir = new javafx.scene.control.TableRow<>();
            satir.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !satir.isEmpty()) detayGoster(satir.getItem());
            });
            return satir;
        });

        javafx.scene.control.Button cikis = new javafx.scene.control.Button("Çıkış Yap");
        cikis.setOnAction(e -> {
            RezervasyonYonetici.getInstance().cikisYap();
            Ekranlar.giris((Stage) cikis.getScene().getWindow());
        });
        javafx.scene.layout.HBox kutu = new javafx.scene.layout.HBox(10, cikis);
        if (RezervasyonYonetici.getInstance().getAktif().isAdmin()) {
            javafx.scene.control.Button panel = new javafx.scene.control.Button("Admin Paneli");
            panel.setOnAction(e -> Ekranlar.admin((Stage) panel.getScene().getWindow()));
            kutu.getChildren().add(panel);
        }
        ((javafx.scene.layout.Pane) tableSeyahatler.getParent()).getChildren().add(kutu);
    }

    private void verileriYukle() {
        RezervasyonYonetici yonetici = RezervasyonYonetici.getInstance();
        List<Rezervasyon> tumRzv = yonetici.getBenimRezervasyonlarim();

        Kullanici k = yonetici.getAktif();
        lblAdSoyad.setText(k.getAdSoyad());
        lblEposta.setText(k.getEposta());
        lblTelefon.setText(k.getTelefon());

        ObservableList<Rezervasyon> liste = FXCollections.observableArrayList(tumRzv);
        tableSeyahatler.setItems(liste);
    }

    private void detayGoster(Rezervasyon r) {
        Yolcu y = r.getYolcu();
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Bilet Detayı");
        a.setHeaderText("PNR: " + r.getRezervasyonNo() + " (" + r.getDurum() + ")");
        a.setContentText(
                "Yolcu: " + y.getTamAd()
                        + "\nT.C. No: " + y.getKimlikNo()
                        + "\nTelefon: " + y.getTelefon()
                        + "\nE-posta: " + y.getEposta()
                        + "\nUçuş: " + r.getUcus()
                        + "\nKoltuk: " + r.getKoltuk().getKoltukNo()
                        + "\nBagaj: " + r.getBagaj()
                        + "\nTutar: " + String.format("%.2f TL", r.getToplamFiyat()));
        a.showAndWait();
    }

    @FXML
    public void biletIptalEt(ActionEvent event) {
        Rezervasyon secilen = tableSeyahatler.getSelectionModel().getSelectedItem();

        if (secilen == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setHeaderText(null); alert.setContentText("Lütfen iptal edilecek seyahati seçin."); alert.showAndWait();
            return;
        }

        if (secilen.getDurum().equals("IPTAL_EDILDI")) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(null); alert.setContentText("Bu bilet zaten iptal edilmiş."); alert.showAndWait();
            return;
        }

        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("İptal Onayı");
        onay.setHeaderText(secilen.getRezervasyonNo() + " PNR numaralı bilet iptal edilecek.");
        onay.setContentText("Emin misiniz?");

        Optional<ButtonType> sonuc = onay.showAndWait();
        if (sonuc.isPresent() && sonuc.get() == ButtonType.OK) {
            RezervasyonYonetici.getInstance().rezervasyonIptalEt(secilen.getRezervasyonNo());
            tableSeyahatler.refresh();
        }
    }

    @FXML
    public void anaSayfayaDon(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/ana-ekran.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}