package com.example.ucakrezervasyon;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class UcusController {

    @FXML
    private TableView<Ucus> tableUcuslar;

    public void aramaSonuclariniYukle(List<Ucus> ucuslar) {
        ObservableList<Ucus> gozlenebilirListe = FXCollections.observableArrayList(ucuslar);
        tableUcuslar.setItems(gozlenebilirListe);
    }

    @FXML
    public void geriDon(ActionEvent event) {
        ekranDegistir(event, "/fxml/ana-ekran.fxml");
    }

    @FXML
    public void koltukSecimineGit(ActionEvent event) {
        Ucus secilenUcus = tableUcuslar.getSelectionModel().getSelectedItem();

        if (secilenUcus == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Seçim Yapılmadı");
            alert.setHeaderText(null);
            alert.setContentText("Lütfen işleme devam etmek için listeden bir uçuş seçiniz.");
            alert.showAndWait();
            return;
        }

        try {
            // Ekrana geçişi başlatıyoruz
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/koltuk-ekran.fxml"));
            Parent root = loader.load();

            KoltukController koltukController = loader.getController();

            // Controller null dönüyorsa fxml ile class bağlantısı kopuktur
            if (koltukController == null) {
                throw new Exception("KoltukController sınıfı fxml dosyasına bağlanamamış! fx:controller özelliğini kontrol edin.");
            }

            koltukController.ucusBilgisiniAl(secilenUcus);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();

        } catch (Exception e) {
            System.err.println("--- KRİTİK HATA LOGU BAŞLANGICI ---");
            e.printStackTrace();
            System.err.println("--- KRİTİK HATA LOGU BİTİŞİ ---");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Ekran Geçiş Hatası");
            alert.setContentText("Koltuk ekranı yüklenemedi.\nHata Detayı: " + e.getMessage() + "\n\n(Lütfen konsol çıktısındaki kırmızı yazıları öğretmene/bana yolla)");
            alert.showAndWait();
        }
    }

    private void ekranDegistir(ActionEvent event, String fxmlYolu) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlYolu));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();
        } catch (IOException e) {
            System.err.println("Ekran değiştirilirken hata oluştu: " + fxmlYolu);
            e.printStackTrace();
        }
    }
}