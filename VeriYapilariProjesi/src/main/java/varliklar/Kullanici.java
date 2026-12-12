package varliklar;

public class Kullanici {

    private String kullaniciAdi;
    private String sifre;
    private String rol;
    // Kullanıcının mevcut alışveriş bütçesi; negatif değer girmesini engellemek için setter üzerinden kontrol ediyorum
    private double butce;

    // Eski 3 parametreli çağrılar kırılmasın diye varsayılan 0.0 bütçeyle bu kurucuyu korudum
    public Kullanici(String kullaniciAdi, String sifre, String rol) {
        this(kullaniciAdi, sifre, rol, 0.0);
    }

    // 3. aşama formatına uygun bütçe alanını da alan kurucu metot
    public Kullanici(String kullaniciAdi, String sifre, String rol, double butce) {
        setKullaniciAdi(kullaniciAdi);
        setSifre(sifre);
        setRol(rol);
        setButce(butce);
    }

    private String guvenliMetin(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.replace(",", "").trim();
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = guvenliMetin(kullaniciAdi);
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = guvenliMetin(sifre);
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        String temizRol = guvenliMetin(rol).toUpperCase();
        if (temizRol.equals("ADMIN") || temizRol.equals("MUSTERI")) {
            this.rol = temizRol;
        } else {
            this.rol = "MUSTERI";
        }
    }

    public double getButce() {
        return butce;
    }

    // Bütçe eksiye düşmesin diye 0.0 altına inerse sıfıra sabitliyorum
    public void setButce(double butce) {
        if (Double.isNaN(butce) || Double.isInfinite(butce) || butce < 0.0) {
            this.butce = 0.0;
        } else {
            this.butce = butce;
        }
    }

    // Satın alma onayında düşülecek tutar geçerli ve bütçe yeterliyse bakiyeyi azaltıp true döndürür
    public boolean butceDus(double tutar) {
        if (tutar < 0.0 || tutar > this.butce) {
            return false;
        }
        this.butce -= tutar;
        return true;
    }

    public boolean sifreDogrula(String girilenSifre) {
        return this.sifre != null && this.sifre.equals(girilenSifre);
    }

    // kullanicilar.txt dosyası için 4 sütunlu format: kullaniciAdi; sifre; rol; butce
    public String toDosyaFormati() {
        return kullaniciAdi + "; " + sifre + "; " + rol + "; " + butce;
    }

    @Override
    public String toString() {
        return "Kullanıcı: " + kullaniciAdi + " [" + rol + "] - Bütçe: " + String.format("%.2f TL", butce);
    }
}