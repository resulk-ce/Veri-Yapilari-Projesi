package com.mycompany.veriyapilariprojesi;

import arayuz.GirisEkrani;
import arayuz.Tema;
import javax.swing.SwingUtilities;
import varliklar.Urun;
import veriyapilari.SiparisYoneticisi;

public class VeriYapilariProjesi {

    public static void main(String[] args) {
        Tema.temaYukle();
        SwingUtilities.invokeLater(() -> {
            SistemYoneticisi sistem = new SistemYoneticisi();
            sistem.sistemiBaslat();

            // Sistem ilk kez çalıştırılıyorsa ve urunler.txt boşsa başlangıç ürünlerini ekle
            if (sistem.getUrunListesi().getBas() == null) {
                sistem.urunEkle(new Urun(101, "Mekanik Klavye", "Elektronik", 850.0, 15));
                sistem.urunEkle(new Urun(102, "Kablosuz Mouse", "Elektronik", 450.0, 25));
                sistem.urunEkle(new Urun(103, "Oyuncu Kulaklığı", "Aksesuar", 1200.0, 10));
                sistem.urunEkle(new Urun(104, "Klavye Bilek Desteği", "Aksesuar", 250.0, 30));
                sistem.urunEkle(new Urun(105, "Kablosuz Kulaklık", "Elektronik", 2000.0, 50));
            }

            SiparisYoneticisi siparisYoneticisi = new SiparisYoneticisi(
                    sistem.getSiparisKuyrugu(),
                    sistem.getIslemYigini()
            );

            new GirisEkrani(sistem, siparisYoneticisi).setVisible(true);
        });
    }
}