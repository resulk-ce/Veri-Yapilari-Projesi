/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dosyaislemleri;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.BagliListe.Dugum;
import veriyapilari.SiparisKuyrugu;

public class RaporYoneticisi {

    private final String veriKlasoru = "veriler";
    private final String raporKlasoru = veriKlasoru + File.separator + "raporlar";
    private final String siparislerDosyasi = veriKlasoru + File.separator + "siparisler.txt";
    private final String tamamlananSatislarDosyasi = veriKlasoru + File.separator + "tamamlanan_satislar.txt";
    private final String islemGecmisiDosyasi = veriKlasoru + File.separator + "islem_gecmisi.txt";

    private final String satisRaporuYolu = raporKlasoru + File.separator + "satis_raporu.txt";
    private final String kritikStokRaporuYolu = raporKlasoru + File.separator + "kritik_stok.txt";

    private final DateTimeFormatter tarihSaatFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public RaporYoneticisi() {
        raporKlasorunuHazirla();
    }

    private void raporKlasorunuHazirla() {
        File klasor = new File(raporKlasoru);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
    }

    /**
     * Bekleyen ve tamamlanan siparişleri okuyarak toplam ciroyu, sipariş sayısını
     * ve ürün bazlı satış adetlerini hesaplar; satis_raporu.txt dosyasına yazar.
     */
    public String satisRaporuOlustur(BagliListe urunListesi, SiparisKuyrugu aktifKuyruk) {
        raporKlasorunuHazirla();

        int toplamSiparisSayisi = 0;
        int bekleyenSiparisSayisi = 0;
        int tamamlananSiparisSayisi = 0;
        double toplamCiro = 0.0;

        // Hazır koleksiyon kullanmadan ürün adetlerini paralel dizilerde tutalım
        String[] urunAdlari = new String[256];
        int[] urunAdetleri = new int[256];
        int benzersizUrunSayisi = 0;

        // 1) Aktif kuyruktaki siparişleri sırayı bozmadan tara
        if (aktifKuyruk != null && !aktifKuyruk.bosMu()) {
            SiparisKuyrugu gecici = new SiparisKuyrugu();
            while (!aktifKuyruk.bosMu()) {
                Siparis s = aktifKuyruk.dequeue();
                if (s != null) {
                    toplamSiparisSayisi++;
                    bekleyenSiparisSayisi++;
                    toplamCiro += s.getToplamTutar();
                    urunSayimlariniGuncelle(s.getUrunOzeti(), urunListesi, urunAdlari, urunAdetleri, benzersizUrunSayisi);
                    benzersizUrunSayisi = hesaplananAdetSayisi(urunAdlari, benzersizUrunSayisi);
                    gecici.enqueue(s);
                }
            }
            while (!gecici.bosMu()) {
                aktifKuyruk.enqueue(gecici.dequeue());
            }
        }

        // 2) siparisler.txt ve tamamlanan_satislar.txt dosyalarını oku
        int[] dosyaSayaclari = new int[3]; // [0]=toplam, [1]=bekleyen, [2]=tamamlanan
        double[] ciroDizi = new double[1];
        ciroDizi[0] = toplamCiro;

        benzersizUrunSayisi = siparisDosyasindanRaporVerisiTopla(
                siparislerDosyasi, false, urunListesi, urunAdlari, urunAdetleri, benzersizUrunSayisi, dosyaSayaclari, ciroDizi);

        benzersizUrunSayisi = siparisDosyasindanRaporVerisiTopla(
                tamamlananSatislarDosyasi, true, urunListesi, urunAdlari, urunAdetleri, benzersizUrunSayisi, dosyaSayaclari, ciroDizi);

        toplamSiparisSayisi += dosyaSayaclari[0];
        bekleyenSiparisSayisi += dosyaSayaclari[1];
        tamamlananSiparisSayisi += dosyaSayaclari[2];
        toplamCiro = ciroDizi[0];

        // En çok satılan ürünleri azalan sıraya göre sıralayalım (basit seçim sıralaması)
        for (int i = 0; i < benzersizUrunSayisi - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < benzersizUrunSayisi; j++) {
                if (urunAdetleri[j] > urunAdetleri[maxIdx]) {
                    maxIdx = j;
                }
            }
            if (maxIdx != i) {
                int tmpAdet = urunAdetleri[i];
                urunAdetleri[i] = urunAdetleri[maxIdx];
                urunAdetleri[maxIdx] = tmpAdet;

                String tmpAd = urunAdlari[i];
                urunAdlari[i] = urunAdlari[maxIdx];
                urunAdlari[maxIdx] = tmpAd;
            }
        }

        String zaman = LocalDateTime.now().format(tarihSaatFormat);
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("           SATIŞ ÖZET RAPORU\n");
        sb.append("========================================\n");
        sb.append("Oluşturulma Zamanı : ").append(zaman).append("\n");
        sb.append("Toplam Sipariş     : ").append(toplamSiparisSayisi).append("\n");
        sb.append("Bekleyen/Aktif     : ").append(bekleyenSiparisSayisi).append("\n");
        sb.append("Tamamlanan Satış   : ").append(tamamlananSiparisSayisi).append("\n");
        sb.append(String.format("Toplam Ciro        : %.2f TL%n", toplamCiro));
        sb.append("----------------------------------------\n");
        sb.append("En Çok Satılan Ürünler:\n");

        if (benzersizUrunSayisi == 0) {
            sb.append("  Kayıtlı ürün satış detayı bulunamadı.\n");
        } else {
            int limit = Math.min(benzersizUrunSayisi, 10);
            for (int i = 0; i < limit; i++) {
                sb.append(String.format("  %d. %s - %d adet%n", (i + 1), urunAdlari[i], urunAdetleri[i]));
            }
        }
        sb.append("========================================\n");

        String raporMetni = sb.toString();
        metniDosyayaYaz(satisRaporuYolu, raporMetni);
        return raporMetni;
    }

    /**
     * Bağlı listedeki stoğu esikDeger altına (veya eşit/altına) düşen ürünleri bulur,
     * kritik_stok.txt dosyasına yazar ve özet metin döndürür.
     */
    public String kritikStokRaporuOlustur(BagliListe urunListesi, int kritikEsik) {
        raporKlasorunuHazirla();

        int sinir = Math.max(0, kritikEsik);
        String zaman = LocalDateTime.now().format(tarihSaatFormat);
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         KRİTİK STOK RAPORU\n");
        sb.append("========================================\n");
        sb.append("Oluşturulma Zamanı : ").append(zaman).append("\n");
        sb.append("Kritik Stok Eşiği  : < ").append(sinir).append(" adet\n");
        sb.append("----------------------------------------\n");

        int kritikUrunSayisi = 0;
        if (urunListesi != null) {
            Dugum gecici = urunListesi.getBas();
            while (gecici != null) {
                Urun u = gecici.veri;
                if (u != null && u.getStok() < sinir) {
                    kritikUrunSayisi++;
                    sb.append(String.format("  [ID: %d] %s (%s) -> Stok: %d adet | Fiyat: %.2f TL%n",
                            u.getId(), u.getAd(), u.getKategori(), u.getStok(), u.getFiyat()));
                }
                gecici = gecici.sonraki;
            }
        }

        if (kritikUrunSayisi == 0) {
            sb.append("  Kritik seviyenin altında ürün bulunmamaktadır.\n");
        }
        sb.append("----------------------------------------\n");
        sb.append("Toplam Kritik Ürün : ").append(kritikUrunSayisi).append("\n");
        sb.append("========================================\n");

        String raporMetni = sb.toString();
        metniDosyayaYaz(kritikStokRaporuYolu, raporMetni);
        return raporMetni;
    }

    /**
     * islem_gecmisi.txt içeriğini okur; yoksa bilgilendirici mesaj döndürür.
     */
    public String islemGecmisiOku() {
        File dosya = new File(islemGecmisiDosyasi);
        if (!dosya.exists() || dosya.length() == 0) {
            return "Henüz kaydedilmiş işlem geçmişi bulunmuyor.";
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (!satir.trim().isEmpty()) {
                    sb.append(satir).append("\n");
                }
            }
        } catch (IOException e) {
            return "İşlem geçmişi okunurken hata oluştu: " + e.getMessage();
        }
        return sb.toString();
    }

    private int siparisDosyasindanRaporVerisiTopla(
            String dosyaYolu,
            boolean tamamlananDosyaMi,
            BagliListe urunListesi,
            String[] urunAdlari,
            int[] urunAdetleri,
            int mevcutSayi,
            int[] sayaclar,
            double[] ciroDizi) {

        File f = new File(dosyaYolu);
        if (!f.exists() || f.length() == 0) {
            return mevcutSayi;
        }

        int sayac = mevcutSayi;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                if (parcalar.length < 4) {
                    continue;
                }
                try {
                    double tutar = Double.parseDouble(parcalar[3].trim().replace(",", "."));
                    String detay = parcalar[2].trim();

                    sayaclar[0]++; // toplam
                    if (tamamlananDosyaMi) {
                        sayaclar[2]++;
                    } else {
                        sayaclar[1]++;
                    }
                    ciroDizi[0] += tutar;

                    urunSayimlariniGuncelle(detay, urunListesi, urunAdlari, urunAdetleri, sayac);
                    sayac = hesaplananAdetSayisi(urunAdlari, sayac);
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (IOException e) {
            System.err.println("Rapor verisi okunurken hata (" + dosyaYolu + "): " + e.getMessage());
        }
        return sayac;
    }

    private void urunSayimlariniGuncelle(
            String detay,
            BagliListe urunListesi,
            String[] urunAdlari,
            int[] urunAdetleri,
            int mevcutSayi) {

        if (detay == null || detay.isEmpty() || urunListesi == null) {
            return;
        }

        String kucukDetay = detay.toLowerCase();
        Dugum gecici = urunListesi.getBas();
        while (gecici != null) {
            Urun u = gecici.veri;
            if (u != null && u.getAd() != null && !u.getAd().trim().isEmpty()) {
                String adKucuk = u.getAd().trim().toLowerCase();
                if (kucukDetay.contains(adKucuk)) {
                    int adet = detaydanAdetCikar(kucukDetay, adKucuk);
                    adetEkle(urunAdlari, urunAdetleri, mevcutSayi, u.getAd().trim(), adet);
                    mevcutSayi = hesaplananAdetSayisi(urunAdlari, mevcutSayi);
                }
            }
            gecici = gecici.sonraki;
        }
    }

    private int detaydanAdetCikar(String kucukDetay, String adKucuk) {
        int idx = kucukDetay.indexOf(adKucuk);
        if (idx < 0) {
            return 1;
        }
        // Örneğin "Laptop x2" veya "Laptop (2 adet)" gibi ifadelerde yakın sayıyı arar
        String sonraki = kucukDetay.substring(Math.min(kucukDetay.length(), idx + adKucuk.length()));
        for (int i = 0; i < sonraki.length(); i++) {
            char ch = sonraki.charAt(i);
            if (Character.isDigit(ch)) {
                int start = i;
                while (i < sonraki.length() && Character.isDigit(sonraki.charAt(i))) {
                    i++;
                }
                try {
                    int parsed = Integer.parseInt(sonraki.substring(start, i));
                    if (parsed > 0 && parsed < 10000) {
                        return parsed;
                    }
                } catch (NumberFormatException ignored) {
                }
                break;
            }
            if (ch == '|' || ch == ',') {
                break;
            }
        }
        return 1;
    }

    private void adetEkle(String[] adlar, int[] adetler, int mevcutSayi, String urunAdi, int eklenecekAdet) {
        for (int i = 0; i < mevcutSayi; i++) {
            if (adlar[i] != null && adlar[i].equalsIgnoreCase(urunAdi)) {
                adetler[i] += eklenecekAdet;
                return;
            }
        }
        if (mevcutSayi < adlar.length) {
            adlar[mevcutSayi] = urunAdi;
            adetler[mevcutSayi] = eklenecekAdet;
        }
    }

    private int hesaplananAdetSayisi(String[] adlar, int mevcutSayi) {
        int sayac = 0;
        for (int i = 0; i < adlar.length; i++) {
            if (adlar[i] != null) {
                sayac++;
            } else if (i >= mevcutSayi) {
                break;
            }
        }
        return sayac;
    }

    private void metniDosyayaYaz(String dosyaYolu, String icerik) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dosyaYolu, false))) {
            bw.write(icerik);
        } catch (IOException e) {
            System.err.println("Rapor dosyası yazılamadı (" + dosyaYolu + "): " + e.getMessage());
        }
    }
}