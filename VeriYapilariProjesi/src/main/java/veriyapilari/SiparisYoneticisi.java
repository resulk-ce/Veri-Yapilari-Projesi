package veriyapilari;

import varliklar.Kullanici;
import varliklar.Siparis;

public class SiparisYoneticisi{
    private SiparisKuyrugu siparisKuyrugu;
    private IslemYigini islemYigini;
    private int sonrakiSiparisId;

    public SiparisYoneticisi(SiparisKuyrugu siparisKuyrugu,IslemYigini islemYigini){
        this.siparisKuyrugu=( siparisKuyrugu !=null) ? siparisKuyrugu:new SiparisKuyrugu();
        this.islemYigini=(islemYigini != null) ? islemYigini:new IslemYigini();
        this.sonrakiSiparisId=1001;
    }

    public Siparis siparisOlustur(Kullanici musteri,Sepet sepet){
        String musteriAdi =(musteri != null)?musteri.getKullaniciAdi(): "Misafir";
    return siparisOlustur(musteriAdi,sepet);
    }
    
    public Siparis siparisOlustur(String musteriAdi,Sepet sepet){
        if(sepet == null || sepet.bosMu()){
            System.out.println("Hata: Sepet boş oldugu için sipariş oluşturulamadı.");
            return null;
        }
    
        if(!sepet.tumStoklarYeterliMi()){
            System.out.println("Hata: Sepetteki bazı ürünlerin stoğu yetersiz .Sipariş iptal edildi.");
            return null;
        }

        String urunOzeti=sepet.sepetOzetMetni();
        double odenecekTutar=sepet.indirimliToplamTutar();

        sepet.sepetStoklariniDus();

        Siparis yeniSiparis=new Siparis(sonrakiSiparisId++,musteriAdi,urunOzeti,odenecekTutar);
        siparisKuyrugu.enqueue(yeniSiparis);

        islemYigini.push("Sipariş #"+yeniSiparis.getSiparisId()+" oluşturuldu ("+ musteriAdi+" - "+ odenecekTutar+" TL)");
        sepet.sepetiTemizle();

        System.out.println("Sipariş başarıyla oluşturuldu: "+yeniSiparis.toString());
        return yeniSiparis;
    }

    public Siparis siradakiSiparisiIslemeAl(){
        Siparis siradaki = siparisKuyrugu.dequeue();
        if(siradaki==null){
            System.out.println("İşleme alınacak bekleyen sipariş yok.");
            return null;
        }
        siparisDurumuIlerlet(siradaki);
        return siradaki;
    }

    public boolean siparisDurumuIlerlet(Siparis siparis){
        if(siparis ==null){
            return false;
        }
        
        String mevcutDurum=siparis.getDurum();
        if("Bekliyor".equalsIgnoreCase(mevcutDurum)){
            siparis.setDurum("Hazırlanıyor");
        }else if("Hazırlanıyor".equalsIgnoreCase(mevcutDurum)){
            siparis.setDurum("Tamamlandı");
        }else if("Tamamlandı".equalsIgnoreCase(mevcutDurum)){
            System.out.println("Sipariş #"+ siparis.getSiparisId()+" zaten tamamlanmış.");
            return false;
        }else{
            siparis.setDurum("Bekliyor");
        }

        islemYigini.push("Sipariş #"+siparis.getSiparisId()+" durumu '"+siparis.getDurum()+"' olarak güncellendi.");
        System.out.println("Sipariş #"+siparis.getSiparisId()+" yeni durumu: "+siparis.getDurum());
        return true;
    }
    
    public SiparisKuyrugu getSiparisKuyrugu(){
        return siparisKuyrugu;
    }

    public void setSonrakiSiparisId(int sonrakiSiparisId){
        this.sonrakiSiparisId=sonrakiSiparisId;
    }

}