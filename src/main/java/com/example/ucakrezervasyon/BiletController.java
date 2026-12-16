package com.example.ucakrezervasyon;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class BiletController {

    @FXML private Label lblBiletNo;
    @FXML private Label lblYolcuAd;
    @FXML private Label lblRota;
    @FXML private Label lblTarih;
    @FXML private Label lblUcusNo;
    @FXML private Label lblKoltuk;
    @FXML private Label lblPnr;
    @FXML private Label lblBagaj;
    @FXML private Label lblTutar;

    public void biletBilgileriniYukle(Bilet bilet) {
        if (bilet != null && bilet.getRezervasyon() != null) {
            Rezervasyon rzv = bilet.getRezervasyon();
            lblBiletNo.setText(bilet.getBiletNo());
            lblYolcuAd.setText(rzv.getYolcu().getTamAd() + " (" + rzv.getYolcu().getKimlikNo() + ")");
            lblRota.setText(rzv.getUcus().getKalkisSehri() + " ➔ " + rzv.getUcus().getVarisSehri());
            lblTarih.setText(rzv.getUcus().getTarihSaat());
            lblUcusNo.setText(rzv.getUcus().getUcusNo() + " - " + rzv.getKoltuk().getKoltukSinifi().getTurAdi());
            lblKoltuk.setText(rzv.getKoltuk().getKoltukNo());
            lblPnr.setText(rzv.getRezervasyonNo());

            lblBagaj.setText(rzv.getBagaj());
            lblTutar.setText(rzv.getToplamFiyat() + " TL");
        }
    }

    @FXML
    public void anaSayfayaDon(ActionEvent event) {
        ekranDegistir(event, "/fxml/ana-ekran.fxml");
    }

    @FXML
    public void rezervasyonlaraGit(ActionEvent event) {
        ekranDegistir(event, "/fxml/hesabim-ekran.fxml");
    }

    private void ekranDegistir(ActionEvent event, String fxmlYolu) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlYolu));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}