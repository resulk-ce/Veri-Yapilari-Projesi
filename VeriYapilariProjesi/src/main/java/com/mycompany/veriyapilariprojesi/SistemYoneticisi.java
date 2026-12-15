
package com.mycompany.veriyapilariprojesi;

import varliklar.*;
import veriyapilari.*;
import dosyaislemleri.*;

public class SistemYoneticisi {

    private BagliListe urunListesi;
    private UrunAgaci urunAgaci;
    private Sepet sepet;
    private SiparisKuyrugu siparisKuyrugu;
    private IslemYigini islemYigini;
    private DosyaYoneticisi dosyaYoneticisi;

    public SistemYoneticisi() {
        urunListesi = new BagliListe();
        urunAgaci = new UrunAgaci();
        sepet = new Sepet();
        siparisKuyrugu = new SiparisKuyrugu();
        islemYigini = new IslemYigini();
        dosyaYoneticisi = new DosyaYoneticisi();
    }

    public void urunEkle(Urun yeniUrun) {
        urunListesi.ekle(yeniUrun);
        urunAgaci.ekle(yeniUrun);
    }

    // 3. Aşama: Sepette veya satış geçmişinde kullanılan ürünün silinmesini engeller
    public boolean urunSil(int id) {
        Urun silinecek = urunAgaci.idIleAra(id);
        if (silinecek == null) {
            return false;
        }

        // 1. Aktif sepette kullanılıyor mu kontrolü (Sepet dizisi üzerinden kontrol)
        if (sepet != null) {
            SepetElemani[] sepetUrunleri = sepet.sepetElemanlariDizisi();
            for (int i = 0; i < sepetUrunleri.length; i++) {
                if (sepetUrunleri[i] != null && sepetUrunleri[i].getUrun().getId() == id) {
                    System.out.println("Uyarı: Bu ürün aktif sepette bulunduğu için silinemez!");
                    return false;
                }
            }
        }

        // 2. Bekleyen kuyrukta veya siparisler.txt geçmişinde kullanılıyor mu kontrolü
        boolean kuyruktaVar = false;
        // Fatih SiparisKuyrugu'na urunKullanildiMi eklerse alttaki satır açılacak:
        // kuyruktaVar = siparisKuyrugu.urunKullanildiMi(silinecek.getAd());

        boolean gecmisteVar = false;
        // Zeki DosyaYoneticisi'ne urunSatisGecmisindeVarMi eklerse alttaki satır açılacak:
        // gecmisteVar = dosyaYoneticisi.urunSatisGecmisindeVarMi(id, silinecek.getAd());

        if (kuyruktaVar || gecmisteVar) {
            System.out.println("Uyarı: Bu ürün sipariş geçmişinde yer aldığı için silinemez!");
            return false;
        }

        urunListesi.urunSil(id);
        urunAgaci.agactanSil(id);
        return true;
    }

    public Urun urunAra(int id) {
        return urunAgaci.idIleAra(id);
    }

    public void sistemiBaslat() {
        // Zeki DosyaYoneticisi'ni tamamlayınca alttaki 2 satır açılacak:
        // dosyaYoneticisi.urunleriYukle(urunListesi);
        // dosyaYoneticisi.siparisleriYukle(siparisKuyrugu);

        // Listedeki ürünleri getBas() ile okuyup UrunAgaci içine de aktarır
        BagliListe.Dugum gecici = urunListesi.getBas();
        while (gecici != null) {
            urunAgaci.ekle(gecici.veri);
            gecici = gecici.sonraki;
        }
        System.out.println("Sistem baslatildi.");
    }

    public void sistemiKaydetVeKapat() {
        // Zeki DosyaYoneticisi'ni tamamlayınca alttaki 2 satır açılacak:
        // dosyaYoneticisi.urunleriKaydet(urunListesi);
        // dosyaYoneticisi.siparisleriKaydet(siparisKuyrugu);
        System.out.println("Veriler kaydedildi, sistem kapatiliyor.");
    }

    // --- 3. AŞAMA MERKEZİ SERVİS KÖPRÜ METOTLARI ---

    public void butceGuncelle(Kullanici kullanici, double yeniButce) {
        if (kullanici != null && yeniButce >= 0) {
            kullanici.setButce(yeniButce);
            // Zeki DosyaYoneticisi'ni tamamlayınca açılacak:
            // dosyaYoneticisi.kullaniciGuncelle(kullanici);
        }
    }

    public boolean butceAsildiMi(double kullaniciButcesi) {
        return sepet.butceAsildiMi(kullaniciButcesi);
    }

    public Siparis siparisAraById(int id) {
        Siparis kuyruktaki = siparisKuyrugu.siparisAraById(id);
        if (kuyruktaki != null) {
            return kuyruktaki;
        }
        // Zeki DosyaYoneticisi'ni tamamlayınca açılacak:
        // return dosyaYoneticisi.siparisAraById(id);
        return null;
    }

    public void sepetiTutaraGoreSirala(boolean artan) {
        sepet.tutaraGoreSirala(artan);
    }

    // --- MEVCUT GETTER METOTLARIN ---

    public BagliListe getUrunListesi() {
        return urunListesi;
    }

    public UrunAgaci getUrunAgaci() {
        return urunAgaci;
    }

    public Sepet getSepet() {
        return sepet;
    }

    public SiparisKuyrugu getSiparisKuyrugu() {
        return siparisKuyrugu;
    }

    public IslemYigini getIslemYigini() {
        return islemYigini;
    }

    public DosyaYoneticisi getDosyaYoneticisi() {
        return dosyaYoneticisi;
    }
}