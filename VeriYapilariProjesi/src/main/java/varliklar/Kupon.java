package varliklar;

public class Kupon{
    private String kod;
    private double indirimOrani;
    private double minimumTutar;
    private boolean aktif;

    public Kupon(String kod,double indirimOrani,double minimumTutar){
        setKod(kod);
        setIndirimOrani(indirimOrani);
        this.minimumTutar=Math.max(0.0,minimumTutar);
        this.aktif=true;
    }
    public Kupon(String kod,double indirimOrani,double minimumTutar,boolean aktif){
        setKod(kod);
        setIndirimOrani(indirimOrani);
        this.minimumTutar=Math.max(0.0,minimumTutar);
        this.aktif=aktif;
    }
    public String getKod(){
        return kod;
    }
    public void setKod(String kod){
        if(kod==null){
            this.kod="";
        }
        else{
            this.kod=kod.replace(";","").trim().toUpperCase();
        }
    }
    public double getIndirimOrani(){
        return indirimOrani;
    }
    public void setIndirimOrani(double indirimOrani){
        if(indirimOrani<0){
            this.indirimOrani=0.0;
        }
        else if(indirimOrani>1.0){
            this.indirimOrani=Math.min(100.0,indirimOrani)/100.0;
        }
        else{
            this.indirimOrani=indirimOrani;
        }
    }
    public double getMinimumTutar(){
        return minimumTutar;
    }
    public void setMinimumTutar(double minimumTutar){
        this.minimumTutar=Math.max(0.0,minimumTutar);
    }
    public boolean isAktif(){
        return aktif;
    }
    public void setAktif(boolean aktif){
        this.aktif=aktif;
    }
    public double indirimTutariHesapla(double sepetTutari){
        if(!aktif || sepetTutari<minimumTutar || sepetTutari<=0){
            return 0.0;
        }
        return sepetTutari*indirimOrani;
    }
    public double indirimliTutariHesapla(double sepetTutari){
        double indirim=indirimTutariHesapla(sepetTutari);
        return Math.max(0.0,sepetTutari - indirim);
    }
    public String toDosyaFormati(){
        return kod+";"+indirimOrani+ ";" +minimumTutar+ ";" +aktif;
    }
    @Override
    public String toString(){
        int yuzde=(int)Math.round(indirimOrani*100);
        return "Kupon: "+kod+ "| İndirim:%"+yuzde+"| Minimum Tutar: "+minimumTutar+ "TL | Durum: "+(aktif?"Aktif":"Pasif");
        
    }
}