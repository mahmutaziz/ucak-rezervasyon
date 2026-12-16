package com.example.ucakrezervasyon;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class AnaEkranController {

    @FXML private ComboBox<String> cmbKalkis;
    @FXML private ComboBox<String> cmbVaris;
    @FXML private DatePicker dpTarih;

    @FXML
    public void initialize() {
        String[] sehirler = {
                "Adana", "Adıyaman", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin", "Balıkesir",
                "Batman", "Bingöl", "Bursa", "Çanakkale", "Denizli", "Diyarbakır", "Elazığ",
                "Erzincan", "Erzurum", "Eskişehir", "Gaziantep", "Hakkari", "Hatay", "Iğdır",
                "Isparta", "İstanbul", "İzmir", "Kahramanmaraş", "Kars", "Kastamonu", "Kayseri",
                "Kocaeli", "Konya", "Kütahya", "Malatya", "Mardin", "Muğla", "Muş", "Nevşehir",
                "Ordu", "Rize", "Samsun", "Siirt", "Sinop", "Sivas", "Şanlıurfa", "Şırnak",
                "Tekirdağ", "Tokat", "Trabzon", "Uşak", "Van", "Zonguldak"
        };

        cmbKalkis.getItems().addAll(sehirler);
        cmbVaris.getItems().addAll(sehirler);

        // Kullanıcı şehir değiştirdiği an takvimi yeniden hesapla
        cmbKalkis.setOnAction(e -> takvimiGuncelle());
        cmbVaris.setOnAction(e -> takvimiGuncelle());

        takvimiGuncelle();
    }

    private void takvimiGuncelle() {
        String kalkis = cmbKalkis.getValue();
        String varis = cmbVaris.getValue();

        if (kalkis != null && varis != null && !kalkis.equals(varis)) {
            RezervasyonYonetici.getInstance().rotayiDoldur(kalkis, varis);
        }

        dpTarih.setDayCellFactory(new Callback<DatePicker, DateCell>() {
            @Override
            public DateCell call(DatePicker param) {
                return new DateCell() {
                    @Override
                    public void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);
                        if (!empty && item != null) {
                            LocalDate bugun = LocalDate.now();

                            if (item.isBefore(bugun)) {
                                setDisable(true);
                                setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #A0AEC0;");
                            } else if (kalkis != null && varis != null) {
                                String gun = item.format(DateTimeFormatter.ofPattern(
                                        "dd MMMM yyyy", Locale.forLanguageTag("tr")));
                                boolean ucusVar = RezervasyonYonetici.getInstance().getUcuslar().stream()
                                        .anyMatch(u -> u.getKalkisSehri().equalsIgnoreCase(kalkis)
                                                && u.getVarisSehri().equalsIgnoreCase(varis)
                                                && u.getTarihSaat().startsWith(gun));
                                if (ucusVar) {
                                    setStyle("-fx-background-color: #248A60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                                    setTooltip(new Tooltip(kalkis + " - " + varis + " uçuşu var!"));
                                }
                            }
                        }
                    }
                };
            }
        });
    }

    @FXML
    public void ucusAraTiklandi(ActionEvent event) {
        String kalkis = cmbKalkis.getValue();
        String varis = cmbVaris.getValue();
        LocalDate secilenTarih = dpTarih.getValue();

        if (kalkis == null || varis == null) {
            hataGoster("Eksik Bilgi", "Lütfen kalkış ve varış şehirlerini seçin.");
            return;
        }
        if (kalkis.equalsIgnoreCase(varis)) {
            hataGoster("Hatalı Rota", "Kalkış ve varış şehri aynı olamaz.");
            return;
        }

        String tarihStr = "Tarih Belirtilmedi";
        if (secilenTarih != null) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("tr"));
            tarihStr = secilenTarih.format(dtf);
        }

        RezervasyonYonetici yonetici = RezervasyonYonetici.getInstance();
        List<Ucus> bulunanUcuslar = yonetici.ucusAra(kalkis, varis, tarihStr);
        if (bulunanUcuslar.isEmpty()) {
            hataGoster("Uçuş Yok", "Bu rota ve tarihte uçuş bulunamadı. Takvimdeki yeşil günleri deneyin.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ucus-ekran.fxml"));
            Parent root = loader.load();
            UcusController ucusController = loader.getController();
            ucusController.aramaSonuclariniYukle(bulunanUcuslar);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            hataGoster("Hata", "Uçuş ekranı yüklenirken bir sorun oluştu.");
        }
    }

    // YENİ HESABIM EKRANINA GEÇİŞ METODU
    @FXML
    public void rezervasyonlarimaGit(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/hesabim-ekran.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            hataGoster("Hata", "Hesabım ekranı yüklenemedi. Lütfen fxml dosyasını kontrol edin.");
        }
    }

    private void hataGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(baslik); alert.setHeaderText(null); alert.setContentText(mesaj); alert.showAndWait();
    }
}