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
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.Optional;

public class RezervasyonController {

    @FXML private TableView<Rezervasyon> tableRezervasyonlar;
    @FXML private TableColumn<Rezervasyon, String> colYolcu;
    @FXML private TableColumn<Rezervasyon, String> colUcus;
    @FXML private TableColumn<Rezervasyon, String> colTarih;
    @FXML private TableColumn<Rezervasyon, String> colFiyat;
    @FXML private TableColumn<Rezervasyon, String> colDurum;

    @FXML
    public void initialize() {
        // Tablo Sütunlarını Özelleştiriyoruz (Nesnelerin içindeki nesnelere erişim - Composition)
        colYolcu.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getYolcu().getTamAd()));
        colUcus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUcus().getKalkisSehri() + " -> " + cellData.getValue().getUcus().getVarisSehri()));
        colTarih.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUcus().getTarihSaat()));
        colFiyat.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getToplamFiyat()) + " TL"));
        colDurum.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDurum()));

        verileriYukle();
    }

    private void verileriYukle() {
        RezervasyonYonetici yonetici = RezervasyonYonetici.getInstance();
        ObservableList<Rezervasyon> liste = FXCollections.observableArrayList(yonetici.getTumRezervasyonlar());
        tableRezervasyonlar.setItems(liste);
    }

    @FXML
    public void iptalEtTiklandi(ActionEvent event) {
        Rezervasyon secilen = tableRezervasyonlar.getSelectionModel().getSelectedItem();

        if (secilen == null) {
            hataGoster("Seçim Yapılmadı", "Lütfen iptal etmek istediğiniz rezervasyonu listeden seçin.");
            return;
        }

        if (secilen.getDurum().equals("IPTAL_EDILDI")) {
            hataGoster("Zaten İptal Edilmiş", "Bu rezervasyon daha önce iptal edilmiştir.");
            return;
        }

        // Kullanıcıya onay sorusu
        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("İptal Onayı");
        onay.setHeaderText(secilen.getRezervasyonNo() + " PNR numaralı rezervasyonu iptal etmek üzeresiniz.");
        onay.setContentText("Bu işlem geri alınamaz. Emin misiniz?");

        Optional<ButtonType> sonuc = onay.showAndWait();
        if (sonuc.isPresent() && sonuc.get() == ButtonType.OK) {
            try {
                // OOP Yönetici Sınıfımıza iptal talebini gönderiyoruz (Bu metot içeride koltuğu da boşa çıkarır!)
                RezervasyonYonetici.getInstance().rezervasyonIptalEt(secilen.getRezervasyonNo());

                // Tabloyu güncelle
                tableRezervasyonlar.refresh();

                Alert basari = new Alert(Alert.AlertType.INFORMATION);
                basari.setHeaderText(null);
                basari.setContentText("Rezervasyon başarıyla iptal edildi ve koltuk tekrar müsait hale getirildi.");
                basari.showAndWait();
            } catch (Exception e) {
                hataGoster("Hata", e.getMessage());
            }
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

    private void hataGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(baslik); alert.setHeaderText(null); alert.setContentText(mesaj); alert.showAndWait();
    }
}