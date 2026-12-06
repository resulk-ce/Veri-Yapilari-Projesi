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

import kuyruk.SiparisKuyrugu;
import varliklar.Kullanici;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.BagliListe.Dugum;
//!dosya oluşturma
public class DosyaYoneticisi {

    //* */ klasorAdi + File.separator metodu mevcut dosyayı klasore ekler
    private final String klasorAdi = "veriler";
    private final String urunler = klasorAdi + File.separator + "urunler.txt";
    private final String kullanicilar = klasorAdi + File.separator + "kullanicilar.txt";
    private final String siparisler = klasorAdi + File.separator + "siparisler.txt";

    public DosyaYoneticisi() {
        dosyalariHazirla();
    }

    // *dosya hazirla diye bir metod tanımladım ve dosya oluşturma işlemlerini yapacak
    public void dosyalariHazirla() {
        File klasorFile = new File(klasorAdi);          // *klasor tanımla
        if (!klasorFile.exists()) {                     // *klasor degilse mevcut
            klasorFile.mkdirs();                        // *klasoru oluştur
            System.out.println("klasör oluşturuldu");
        }
        File urunlerFile = new File(urunler);            // *urunleri tanımla
        File kullanicilarFile = new File(kullanicilar);  // *kullanicilari tanımla
        File siparislerFile = new File(siparisler);      // *siparişleri tanımla

        try {                                           // *try blogu aç hata yakalamak için
            if (!urunlerFile.exists()) {                // *degilse urunler mevcut
                urunlerFile.createNewFile();            // *yeni bir urun dosyası yap
                System.out.println("ürünler dosyası oluşturuldu");
            }
            if (!kullanicilarFile.exists()) {           // *degilse kullaniciler mevcut
                kullanicilarFile.createNewFile();       // *yeni bir kullanici dosyası yap
                System.out.println("kullanicilar dosyası oluşturuldu");
            }
            if (!siparislerFile.exists()) {             // *degilse siparisler mevcut
                siparislerFile.createNewFile();         // *yeni bir siparis dosyası yap
                System.out.println("siparisler dosyası oluşturuldu");
            }
        } catch (IOException e) {                       // *eger hata yakalarsan
            System.err.println("Dosya oluşturulurken hata: " + e.getMessage()); // *hatanın kaynagını yaz
        }
    }
//!urun yazdırma
    //* */ Bağlı listedeki tüm ürünleri yazdırmaya hazırlayalım
    public void urunleriKaydet(BagliListe liste) {  //*liste parametresi liste nesnesini tanımladım
        dosyalariHazirla();                         //*sonra dosyaları hazırla metodunu çağır artık dosya hazır

        if (liste == null) {                                                //*eger liste boş ise
            System.err.println("Kaydedilecek bağlı liste null olamaz.");  //*ekrana liste boş olamaz yaz ve geri dön
            return;
        }
        //*dosya yazdırma işlemi
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(urunler, false))) { //* burda tüm ürünleri tekrar baştan yazar
            Dugum gecici = liste.getBas();
            while (gecici != null) {
                Urun u = gecici.veri;  //*u ya gecici verilerini ata
                if (u != null) {        //* eger u boş degil ise
                    writer.write(u.toDosyaFormati()); //*u yu dosya formatına çevir ve alt satıra geç
                    writer.newLine();
                }
                gecici = gecici.sonraki; //*geçici nesneyi sonraki nesne yap
            }
            System.out.println("Ürünler başarıyla kaydedildi."); //*ve döngü bitiğinde ekrana bunu yazdır
        } catch (IOException e) {
            System.err.println("Ürünler kaydedilirken hata: " + e.getMessage());//*eger bir hata tespit edersen getir
        }
    }
//!urun okuma 
    //* */ urunler.txt dosyasını satır satır okuyup ";" ile parçalar ve Urun nesnesi olarak bağlı listeye ekleyelim
    public void urunleriYukle(BagliListe liste) {   //*kulanicidan liste nesnesini parametre olarak al
        dosyalariHazirla();

        if (liste == null) {
            System.err.println("Yüklenecek bağlı liste null olamaz.");
            return;
        }
        //*dosyayı okkumaya başlayalım
        try (BufferedReader reader = new BufferedReader(new FileReader(urunler))) {
            String satir;                                     //*satir diye bir string tanımla
            while ((satir = reader.readLine()) != null) {  //*reader.readLine() satiri tek metin şeklinde yapar
                satir = satir.trim();                    //*satirin başindaki ve sonundaki boşluklari temizler
                if (satir.isEmpty()) {                 //*dolumu boşmu kontrol et boşsa atla
                    continue;
                }

                String[] parcalar = satir.split(";"); //*parcalar dizisini satiri ; ile parçalayarak ata
                if (parcalar.length >= 5) {   //*eger 5 e eşit ya da büyükse dizi srasına göre bunları ata
                    int id = Integer.parseInt(parcalar[0].trim());
                    String ad = parcalar[1].trim();
                    String kategori = parcalar[2].trim();
                    double fiyat = Double.parseDouble(parcalar[3].trim());
                    int stok = Integer.parseInt(parcalar[4].trim());

                    Urun urun = new Urun(id, ad, kategori, fiyat, stok); //*urun nesnesini oluştur ve degerleri ata
                    liste.ekle(urun); //*urunu bagilistedeki ekleme fonksiyonuna gönder
                }
            }
            System.out.println("Ürünler başarıyla yüklendi.");
        } catch (IOException e) {
            System.err.println("Ürünler yüklenirken hata: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Dosyadaki sayısal alan okunurken hata: " + e.getMessage());
        }
    }
//!kulanici ekleme
    //* */ Yeni kullanıcıyı kullanicilar.txt dosyasının sonuna ekleme (append = true) modunda yazar
    public void kullaniciKaydet(Kullanici k) {   //*kulanicileri kaydet fonksiyonu yap ve parametre al
        dosyalariHazirla();

        if (k == null) {
            System.err.println("Kaydedilecek kullanıcı null olamaz.");
            return;
        }
         //*kulanicileri yazdirma
        //* append = true ile mevcut kullanıcıların altına yeni satır eklenir
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(kullanicilar, true))) {
            writer.write(k.getKullaniciAdi() + ";" + k.getSifre());
            writer.newLine();
            System.out.println("Kullanıcı başarıyla kaydedildi.");
        } catch (IOException e) {
            System.err.println("Kullanıcı kaydedilirken hata: " + e.getMessage());
        }
    }

    //* */ kullanicilar.txt dosyasını okuyup kullanıcı adı ve şifre eşleşirse Kullanici nesnesi döndürür
    public Kullanici girisKontrol(String kullaniciAdi, String sifre) {
        dosyalariHazirla();

        if (kullaniciAdi == null || sifre == null) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(kullanicilar))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                String[] parcalar = satir.split(";");
                if (parcalar.length >= 2) {
                    String kayitliKullaniciAdi = parcalar[0].trim();
                    String kayitliSifre = parcalar[1].trim();

                    if (kayitliKullaniciAdi.equals(kullaniciAdi.trim()) && kayitliSifre.equals(sifre)) {
                        return new Kullanici(kayitliKullaniciAdi, kayitliSifre);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Kullanıcı girişi kontrol edilirken hata: " + e.getMessage());
        }

        return null; // Eşleşme bulunamazsa
    }
//!sipariş kaydetme
    //* */ Bekleyen siparişleri sırası bozulmadan siparisler.txt dosyasına yazar
    public void siparisleriKaydet(SiparisKuyrugu kuyruk) { //!kuyruk parametresi al 
        dosyalariHazirla();

        if (kuyruk == null) {
            System.err.println("Kaydedilecek sipariş kuyruğu null olamaz.");
            return;
        }

        //* */ Kuyruktaki sırayı bozmamak için elemanları geçici kuyruğa alıp geri ekliyoruz
        SiparisKuyrugu geciciKuyruk = new SiparisKuyrugu();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(siparisler, false))) {
            while (!kuyruk.bosMu()) {
                Siparis s = kuyruk.cikar(); //* */ Kuyruk çıkarma metoduna göre ayarla
                if (s != null) {
                    writer.write(s.toDosyaFormati()); // Veya s.getSiparisId() + ";" + ...
                    writer.newLine();
                    geciciKuyruk.ekle(s);
                }
            }

            while (!geciciKuyruk.bosMu()) {
                kuyruk.ekle(geciciKuyruk.cikar());
            }

            System.out.println("Siparişler başarıyla kaydedildi.");
        } catch (IOException e) {
            System.err.println("Siparişler kaydedilirken hata: " + e.getMessage());
        }
    }

    //* */ siparisler.txt dosyasını okuyup sırası bozulmadan kuyruğa geri yükler
    public void siparisleriYukle(SiparisKuyrugu kuyruk) {
        dosyalariHazirla();

        if (kuyruk == null) {
            System.err.println("Yüklenecek sipariş kuyruğu null olamaz.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(siparisler))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                String[] parcalar = satir.split(";");
                if (parcalar.length >= 4) {
                    int siparisId = Integer.parseInt(parcalar[0].trim());
                    String kullaniciAdi = parcalar[1].trim();
                    String urunlerDetay = parcalar[2].trim();
                    double toplamTutar = Double.parseDouble(parcalar[3].trim());

                    Siparis siparis = new Siparis(siparisId, kullaniciAdi, urunlerDetay, toplamTutar);
                    kuyruk.ekle(siparis);
                }
            }
            System.out.println("Siparişler başarıyla yüklendi.");
        } catch (IOException e) {
            System.err.println("Siparişler yüklenirken hata: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Sipariş dosyasındaki sayısal alan okunurken hata: " + e.getMessage());
        }
    }
}
