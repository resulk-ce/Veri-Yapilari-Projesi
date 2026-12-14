/*
- Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
- Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import kuyruk.SiparisKuyrugu;
import varliklar.Kullanici;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.BagliListe.Dugum;

public class DosyaYoneticisi {

	private final String klasorAdi = "veriler";
	private final String yedekKlasoru = klasorAdi + File.separator + "yedekler";
	private final String urunler = klasorAdi + File.separator + "urunler.txt";
	private final String kullanicilar = klasorAdi + File.separator + "kullanicilar.txt";
	private final String siparisler = klasorAdi + File.separator + "siparisler.txt";
	private final String islemGecmisi = klasorAdi + File.separator + "islem_gecmisi.txt";

	private static final DateTimeFormatter DOSYA_ZAMAN_FORMATI =
			DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
	private static final DateTimeFormatter LOG_ZAMAN_FORMATI =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public DosyaYoneticisi() {
		dosyalariHazirla();
	}

	// Klasör ve temel dosyaları otomatik oluşturur
	public void dosyalariHazirla() {
		File klasorFile = new File(klasorAdi);
		if (!klasorFile.exists()) {
			klasorFile.mkdirs();
			System.out.println("klasör oluşturuldu");
		}

		File yedekFile = new File(yedekKlasoru);
		if (!yedekFile.exists()) {
			yedekFile.mkdirs();
		}

		File urunlerFile = new File(urunler);
		File kullanicilarFile = new File(kullanicilar);
		File siparislerFile = new File(siparisler);
		File logFile = new File(islemGecmisi);

		try {
			if (!urunlerFile.exists()) {
				urunlerFile.createNewFile();
				System.out.println("ürünler dosyası oluşturuldu");
			}
			if (!kullanicilarFile.exists()) {
				kullanicilarFile.createNewFile();
				System.out.println("kullanicilar dosyası oluşturuldu");
			}
			if (!siparislerFile.exists()) {
				siparislerFile.createNewFile();
				System.out.println("siparisler dosyası oluşturuldu");
			}
			if (!logFile.exists()) {
				logFile.createNewFile();
			}
		} catch (IOException e) {
			System.err.println("Dosya oluşturulurken hata: " + e.getMessage());
		}
	}

	// 2. Aşama: Üzerine yazmadan önce dosyayı tarih-saat ile veriler/yedekler/ altına kopyalar
	public void yedekAl(String kaynakDosyaYolu) {
		dosyalariHazirla();
		if (kaynakDosyaYolu == null || kaynakDosyaYolu.trim().isEmpty()) {
			return;
		}

		File kaynak = new File(kaynakDosyaYolu);
		if (!kaynak.exists() || kaynak.length() == 0) {
			return;
		}

		String zamanDamgasi = LocalDateTime.now().format(DOSYA_ZAMAN_FORMATI);
		String temelAd = kaynak.getName().replace(".txt", "");
		File hedef = new File(yedekKlasoru + File.separator + temelAd + "_" + zamanDamgasi + ".txt");

		try {
			Files.copy(kaynak.toPath(), hedef.toPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			System.err.println("Yedek alınırken hata (" + kaynak.getName() + "): " + e.getMessage());
		}
	}

	// 2. Aşama: İşlem logunu zaman damgasıyla islem_gecmisi.txt sonuna ekler
	public void logKaydet(String kullanici, String islem) {
		dosyalariHazirla();
		String aktifKullanici = (kullanici == null || kullanici.trim().isEmpty()) ? "Bilinmeyen" : kullanici.trim();
		String islemMetni = (islem == null) ? "" : islem.trim();
		String zaman = LocalDateTime.now().format(LOG_ZAMAN_FORMATI);

		try (BufferedWriter writer = new BufferedWriter(new FileWriter(islemGecmisi, true))) {
			writer.write("[" + zaman + "] [" + aktifKullanici + "] " + islemMetni);
			writer.newLine();
		} catch (IOException e) {
			System.err.println("İşlem logu kaydedilirken hata: " + e.getMessage());
		}
	}

	// Bağlı listedeki tüm ürünleri satır satır urunler.txt dosyasına yazar
	public void urunleriKaydet(BagliListe liste) {
		dosyalariHazirla();

		if (liste == null) {
			System.err.println("Kaydedilecek bağlı liste null olamaz.");
			return;
		}

		yedekAl(urunler);

		try (BufferedWriter writer = new BufferedWriter(new FileWriter(urunler, false))) {
			Dugum gecici = liste.getBas();
			while (gecici != null) {
				Urun u = gecici.veri;
				if (u != null) {
					writer.write(u.toDosyaFormati());
					writer.newLine();
				}
				gecici = gecici.sonraki;
			}
			System.out.println("Ürünler başarıyla kaydedildi.");
		} catch (IOException e) {
			System.err.println("Ürünler kaydedilirken hata: " + e.getMessage());
		}
	}

	// urunler.txt dosyasını satır satır okuyup ";" ile parçalar ve bağlı listeye ekler
	public void urunleriYukle(BagliListe liste) {
		dosyalariHazirla();

		if (liste == null) {
			System.err.println("Yüklenecek bağlı liste null olamaz.");
			return;
		}

		try (BufferedReader reader = new BufferedReader(new FileReader(urunler))) {
			String satir;
			int satirNo = 0;
			while ((satir = reader.readLine()) != null) {
				satirNo++;
				satir = satir.trim();
				if (satir.isEmpty()) {
					continue;
				}

				String[] parcalar = satir.split(";");
				if (parcalar.length < 5) {
					System.err.println("Uyarı [urunler.txt:" + satirNo + "] eksik sütunlu satır atlandı: " + satir);
					continue;
				}

				try {
					int id = Integer.parseInt(parcalar[0].trim());
					String ad = parcalar[1].trim();
					String kategori = parcalar[2].trim();
					double fiyat = Double.parseDouble(parcalar[3].trim());
					int stok = Integer.parseInt(parcalar[4].trim());

					Urun urun = new Urun(id, ad, kategori, fiyat, stok);
					liste.ekle(urun);
				} catch (NumberFormatException e) {
					System.err.println("Uyarı [urunler.txt:" + satirNo + "] bozuk sayı formatı, satır atlandı: " + satir);
				}
			}
			System.out.println("Ürünler başarıyla yüklendi.");
		} catch (IOException e) {
			System.err.println("Ürünler yüklenirken hata: " + e.getMessage());
		}
	}

	// Yeni kullanıcıyı kullanicilar.txt sonuna (append = true) yazar (kullaniciAdi;sifre;rol;butce)
	public void kullaniciKaydet(Kullanici k) {
		dosyalariHazirla();

		if (k == null) {
			System.err.println("Kaydedilecek kullanıcı null olamaz.");
			return;
		}

		try (BufferedWriter writer = new BufferedWriter(new FileWriter(kullanicilar, true))) {
			writer.write(k.toDosyaFormati());
			writer.newLine();
			System.out.println("Kullanıcı başarıyla kaydedildi.");
		} catch (IOException e) {
			System.err.println("Kullanıcı kaydedilirken hata: " + e.getMessage());
		}
	}

	// 3. Aşama: kullanicilar.txt içindeki mevcut kullanıcının bilgisini/bütçesini günceller
	public boolean kullaniciGuncelle(Kullanici guncelKullanici) {
		dosyalariHazirla();
		if (guncelKullanici == null || guncelKullanici.getKullaniciAdi() == null) {
			return false;
		}

		yedekAl(kullanicilar);
		boolean guncellendi = false;
		StringBuilder yeniIcerik = new StringBuilder();

		try (BufferedReader reader = new BufferedReader(new FileReader(kullanicilar))) {
			String satir;
			int satirNo = 0;
			while ((satir = reader.readLine()) != null) {
				satirNo++;
				String temiz = satir.trim();
				if (temiz.isEmpty()) {
					continue;
				}

				Kullanici okunan = satirToKullanici(temiz, satirNo);
				if (okunan == null) {
					continue;
				}

				if (okunan.getKullaniciAdi().equals(guncelKullanici.getKullaniciAdi().trim())) {
					yeniIcerik.append(guncelKullanici.toDosyaFormati()).append(System.lineSeparator());
					guncellendi = true;
				} else {
					yeniIcerik.append(okunan.toDosyaFormati()).append(System.lineSeparator());
				}
			}
		} catch (IOException e) {
			System.err.println("Kullanıcı güncellenirken okuma hatası: " + e.getMessage());
			return false;
		}

		if (!guncellendi) {
			return false;
		}

		try (BufferedWriter writer = new BufferedWriter(new FileWriter(kullanicilar, false))) {
			writer.write(yeniIcerik.toString());
			return true;
		} catch (IOException e) {
			System.err.println("Kullanıcı güncellenirken yazma hatası: " + e.getMessage());
			return false;
		}
	}

	// kullanicilar.txt dosyasını okuyup kullanıcı adı ve şifre eşleşirse Kullanici nesnesi döndürür
	public Kullanici girisKontrol(String kullaniciAdi, String sifre) {
		dosyalariHazirla();

		if (kullaniciAdi == null || sifre == null) {
			return null;
		}

		try (BufferedReader reader = new BufferedReader(new FileReader(kullanicilar))) {
			String satir;
			int satirNo = 0;
			while ((satir = reader.readLine()) != null) {
				satirNo++;
				satir = satir.trim();
				if (satir.isEmpty()) {
					continue;
				}

				Kullanici k = satirToKullanici(satir, satirNo);
				if (k != null
						&& k.getKullaniciAdi().equals(kullaniciAdi.trim())
						&& k.getSifre().equals(sifre)) {
					return k;
				}
			}
		} catch (IOException e) {
			System.err.println("Kullanıcı girişi kontrol edilirken hata: " + e.getMessage());
		}

		return null;
	}

	// 3. Aşama: 3 sütunlu eski satırlarda bütçeyi 0.0 kabul ederek Kullanici nesnesi üretir
	private Kullanici satirToKullanici(String satir, int satirNo) {
		String[] parcalar = satir.split(";");
		if (parcalar.length < 2) {
			System.err.println("Uyarı [kullanicilar.txt:" + satirNo + "] eksik sütunlu satır atlandı: " + satir);
			return null;
		}

		String kAdi = parcalar[0].trim();
		String sifre = parcalar[1].trim();
		String rol = (parcalar.length >= 3 && !parcalar[2].trim().isEmpty())
				? parcalar[2].trim()
				: "MUSTERI";
		double butce = 0.0;

		if (parcalar.length >= 4 && !parcalar[3].trim().isEmpty()) {
			try {
				butce = Double.parseDouble(parcalar[3].trim());
			} catch (NumberFormatException e) {
				System.err.println("Uyarı [kullanicilar.txt:" + satirNo + "] hatalı bütçe formatı, 0.0 atandı: " + satir);
				butce = 0.0;
			}
		}

		return new Kullanici(kAdi, sifre, rol, butce);
	}

	// Bekleyen siparişleri sırası bozulmadan siparisler.txt dosyasına yazar
	public void siparisleriKaydet(SiparisKuyrugu kuyruk) {
		dosyalariHazirla();

		if (kuyruk == null) {
			System.err.println("Kaydedilecek sipariş kuyruğu null olamaz.");
			return;
		}

		yedekAl(siparisler);
		SiparisKuyrugu geciciKuyruk = new SiparisKuyrugu();

		try (BufferedWriter writer = new BufferedWriter(new FileWriter(siparisler, false))) {
			while (!kuyruk.bosMu()) {
				Siparis s = kuyruk.dequeue();
				if (s != null) {
					writer.write(s.toDosyaFormati());
					writer.newLine();
					geciciKuyruk.enqueue(s);
				}
			}

			while (!geciciKuyruk.bosMu()) {
				kuyruk.enqueue(geciciKuyruk.dequeue());
			}

			System.out.println("Siparişler başarıyla kaydedildi.");
		} catch (IOException e) {
			System.err.println("Siparişler kaydedilirken hata: " + e.getMessage());
		}
	}

	// siparisler.txt dosyasını okuyup sırası bozulmadan kuyruğa geri yükler
	public void siparisleriYukle(SiparisKuyrugu kuyruk) {
		dosyalariHazirla();

		if (kuyruk == null) {
			System.err.println("Yüklenecek sipariş kuyruğu null olamaz.");
			return;
		}

		try (BufferedReader reader = new BufferedReader(new FileReader(siparisler))) {
			String satir;
			int satirNo = 0;
			while ((satir = reader.readLine()) != null) {
				satirNo++;
				satir = satir.trim();
				if (satir.isEmpty()) {
					continue;
				}

				Siparis siparis = satirToSiparis(satir, satirNo);
				if (siparis != null) {
					kuyruk.enqueue(siparis);
				}
			}
			System.out.println("Siparişler başarıyla yüklendi.");
		} catch (IOException e) {
			System.err.println("Siparişler yüklenirken hata: " + e.getMessage());
		}
	}

	// 3. Aşama: Hem kuyrukta hem siparisler.txt dosyasında satış ID'sine göre arama yapar
	public Siparis gecmisSatisAraById(int siparisId, SiparisKuyrugu aktifKuyruk) {
		if (aktifKuyruk != null) {
			Siparis kuyrukSonuc = aktifKuyruk.siparisAraById(siparisId);
			if (kuyrukSonuc != null) {
				return kuyrukSonuc;
			}
		}

		dosyalariHazirla();
		try (BufferedReader reader = new BufferedReader(new FileReader(siparisler))) {
			String satir;
			int satirNo = 0;
			while ((satir = reader.readLine()) != null) {
				satirNo++;
				satir = satir.trim();
				if (satir.isEmpty()) {
					continue;
				}

				Siparis s = satirToSiparis(satir, satirNo);
				if (s != null && s.getSiparisId() == siparisId) {
					return s;
				}
			}
		} catch (IOException e) {
			System.err.println("Geçmiş satış aranırken hata: " + e.getMessage());
		}

		return null;
	}

	// 3. Aşama: Bir ürünün (ID veya ürün adı ile) aktif kuyrukta veya siparisler.txt içinde geçip geçmediğini kontrol eder
	public boolean urunSatisGecmisindeKullanildiMi(int urunId, String urunAdi, SiparisKuyrugu aktifKuyruk) {
		String arananAd = (urunAdi == null) ? "" : urunAdi.trim().toLowerCase();
		String arananIdStr = String.valueOf(urunId);

		if (aktifKuyruk != null && !aktifKuyruk.bosMu()) {
			SiparisKuyrugu gecici = new SiparisKuyrugu();
			boolean bulundu = false;

			while (!aktifKuyruk.bosMu()) {
				Siparis s = aktifKuyruk.dequeue();
				if (s != null) {
					String ozet = (s.getUrunOzeti() == null) ? "" : s.getUrunOzeti().toLowerCase();
					if ((!arananAd.isEmpty() && ozet.contains(arananAd)) || ozet.contains(arananIdStr)) {
						bulundu = true;
					}
					gecici.enqueue(s);
				}
			}

			while (!gecici.bosMu()) {
				aktifKuyruk.enqueue(gecici.dequeue());
			}

			if (bulundu) {
				return true;
			}
		}

		dosyalariHazirla();
		try (BufferedReader reader = new BufferedReader(new FileReader(siparisler))) {
			String satir;
			int satirNo = 0;
			while ((satir = reader.readLine()) != null) {
				satirNo++;
				satir = satir.trim();
				if (satir.isEmpty()) {
					continue;
				}

				Siparis s = satirToSiparis(satir, satirNo);
				if (s != null) {
					String ozet = (s.getUrunOzeti() == null) ? "" : s.getUrunOzeti().toLowerCase();
					if ((!arananAd.isEmpty() && ozet.contains(arananAd)) || ozet.contains(arananIdStr)) {
						return true;
					}
				}
			}
		} catch (IOException e) {
			System.err.println("Satış geçmişi kontrol edilirken hata: " + e.getMessage());
		}

		return false;
	}

	private Siparis satirToSiparis(String satir, int satirNo) {
		String[] parcalar = satir.split(";");
		if (parcalar.length < 4) {
			System.err.println("Uyarı [siparisler.txt:" + satirNo + "] eksik sütunlu satır atlandı: " + satir);
			return null;
		}

		try {
			int siparisId = Integer.parseInt(parcalar[0].trim());
			String musteriAdi = parcalar[1].trim();
			String urunOzeti = parcalar[2].trim();
			double toplamTutar = Double.parseDouble(parcalar[3].trim());
			String durum = (parcalar.length >= 5 && !parcalar[4].trim().isEmpty())
					? parcalar[4].trim()
					: "Bekliyor";

			return new Siparis(siparisId, musteriAdi, urunOzeti, toplamTutar, durum);
		} catch (NumberFormatException e) {
			System.err.println("Uyarı [siparisler.txt:" + satirNo + "] bozuk sayı formatı, satır atlandı: " + satir);
			return null;
		}
	}
}