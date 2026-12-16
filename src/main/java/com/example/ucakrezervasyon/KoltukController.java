package com.example.ucakrezervasyon;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class KoltukController {

    @FXML private Label lblUcusBilgi;
    @FXML private Label lblSecilenKoltuk;
    @FXML private GridPane gridKoltuklar;

    @FXML private RadioButton rbErkek;
    @FXML private RadioButton rbKadin;

    private Ucus secilenUcus;
    private Koltuk secilenKoltuk;
    private Button secilenKoltukButonu;

    public void ucusBilgisiniAl(Ucus ucus) {
        this.secilenUcus = ucus;
        lblUcusBilgi.setText(ucus.getUcusNo() + " | " + ucus.getKalkisSehri() + " ➔ " + ucus.getVarisSehri());
        koltuklariCiz();
    }

    private void koltuklariCiz() {
        gridKoltuklar.getChildren().clear();

        // En üstte A, B, C (Sol) ve D, E, F (Sağ) harfleri
        String[] harfler = {"A", "B", "C", "", "D", "E", "F"};
        for (int i = 0; i < harfler.length; i++) {
            if (harfler[i].isEmpty()) continue;
            Label lblHarf = new Label(harfler[i]);
            lblHarf.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155; -fx-font-size: 15px;");
            lblHarf.setPrefWidth(45);
            lblHarf.setAlignment(Pos.CENTER);
            gridKoltuklar.add(lblHarf, i, 0);
        }

        // Orta koridordaki yürüme yolu (Sıra numaraları)
        for (int i = 1; i <= 10; i++) {
            Label lblSira = new Label(String.valueOf(i));
            lblSira.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-font-size: 14px;");
            lblSira.setPrefWidth(35);
            lblSira.setAlignment(Pos.CENTER);
            gridKoltuklar.add(lblSira, 3, i);
        }

        for (Koltuk k : secilenUcus.getKoltuklar()) {
            Button btn = new Button(k.getKoltukNo());
            btn.setPrefSize(45, 52);

            // Koltuklara derinlik ve başlık (headrest) hissi veren detaylı stil
            String baseStyle = "-fx-background-radius: 12 12 4 4; -fx-border-radius: 12 12 4 4; -fx-border-color: rgba(0,0,0,0.15); -fx-border-width: 2; -fx-font-weight: bold; -fx-font-size: 12px; ";

            if (!k.isMusaitMi()) {
                if ("ERKEK".equals(k.getCinsiyet())) {
                    btn.setStyle(baseStyle + "-fx-background-color: #3B82F6; -fx-text-fill: white;");
                } else if ("KADIN".equals(k.getCinsiyet())) {
                    btn.setStyle(baseStyle + "-fx-background-color: #EC4899; -fx-text-fill: white;");
                } else {
                    btn.setStyle(baseStyle + "-fx-background-color: #94A3B8; -fx-text-fill: white;");
                }
                btn.setDisable(true);
            } else {
                // Boş koltuklar için beyaz deri hissi
                btn.setStyle(baseStyle + "-fx-background-color: #FFFFFF; -fx-text-fill: #475569; -fx-cursor: hand;");
                btn.setOnAction(e -> koltukSecildi(btn, k));
            }

            String no = k.getKoltukNo();
            int satir = Integer.parseInt(no.substring(0, no.length() - 1));
            char harf = no.charAt(no.length() - 1);
            int sutun = harf - 'A';

            if (sutun >= 3) sutun++;

            gridKoltuklar.add(btn, sutun, satir);
        }
    }

    private void koltukSecildi(Button tiklananButon, Koltuk k) {
        if (secilenKoltukButonu != null) {
            secilenKoltukButonu.setStyle("-fx-background-radius: 12 12 4 4; -fx-border-radius: 12 12 4 4; -fx-border-color: rgba(0,0,0,0.15); -fx-border-width: 2; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-color: #FFFFFF; -fx-text-fill: #475569; -fx-cursor: hand;");
        }

        // Seçili koltuğun turkuaz yanması
        tiklananButon.setStyle("-fx-background-radius: 12 12 4 4; -fx-border-radius: 12 12 4 4; -fx-border-color: rgba(0,0,0,0.3); -fx-border-width: 2; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-color: #19B8C7; -fx-text-fill: white;");
        secilenKoltukButonu = tiklananButon;
        secilenKoltuk = k;




        lblSecilenKoltuk.setText(k.getKoltukNo() + " Sınıfı: " + k.getKoltukSinifi().getTurAdi() +
                " | Fiyat: " + k.getKoltukSinifi().fiyatHesapla(secilenUcus.getTemelFiyat()) + " TL");
    }

    @FXML
    public void anaSayfayaDon(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ana-ekran.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void yolcuFormunaGit(ActionEvent event) {
        if (secilenKoltuk == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setHeaderText(null);
            alert.setContentText("Lütfen ilerlemeden önce bir koltuk seçiniz.");
            alert.showAndWait();
            return;
        }

        String cinsiyet = rbErkek.isSelected() ? "ERKEK" : "KADIN";
        String no = secilenKoltuk.getKoltukNo();
        String sira = no.substring(0, no.length() - 1);
        char harf = no.charAt(no.length() - 1);
        for (char yan : new char[]{(char) (harf - 1), (char) (harf + 1)}) {
            boolean koridor = (harf == 'C' && yan == 'D') || (harf == 'D' && yan == 'C');
            Koltuk k = secilenUcus.koltukBul(sira + yan);
            if (!koridor && k != null && !k.isMusaitMi() && !cinsiyet.equals(k.getCinsiyet())) {
                new Alert(Alert.AlertType.WARNING, "Yan koltukta farklı cinsiyette yolcu var, başka koltuk seçin.").showAndWait();
                return;
            }
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/yolcu-ekran.fxml"));
            Parent root = loader.load();
            YolcuController yolcuController = loader.getController();

            if (yolcuController != null) {
                yolcuController.bilgileriAl(secilenUcus, secilenKoltuk);
                yolcuController.setCinsiyet(cinsiyet);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}