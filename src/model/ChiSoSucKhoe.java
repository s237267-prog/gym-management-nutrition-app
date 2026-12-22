package model;

public class ChiSoSucKhoe {
    private int maChiSo;
    private int maHV;
    private String ngayDo;
    private double chieuCao;
    private double canNang;
    private String tangNguoi;
    private double caloMucTieu;
    private double carb;
    private double protein;
    private double fat;

    public ChiSoSucKhoe() {}

    public ChiSoSucKhoe(int maChiSo, int maHV, String ngayDo, double chieuCao, double canNang, String tangNguoi, double caloMucTieu, double carb, double protein, double fat) {
        this.maChiSo = maChiSo;
        this.maHV = maHV;
        this.ngayDo = ngayDo;
        this.chieuCao = chieuCao;
        this.canNang = canNang;
        this.tangNguoi = tangNguoi;
        this.caloMucTieu = caloMucTieu;
        this.carb = carb;
        this.protein = protein;
        this.fat = fat;
    }

    public int getMaChiSo() { return maChiSo; }
    public void setMaChiSo(int maChiSo) { this.maChiSo = maChiSo; }
    public int getMaHV() { return maHV; }
    public void setMaHV(int maHV) { this.maHV = maHV; }
    public String getNgayDo() { return ngayDo; }
    public void setNgayDo(String ngayDo) { this.ngayDo = ngayDo; }
    public double getChieuCao() { return chieuCao; }
    public void setChieuCao(double chieuCao) { this.chieuCao = chieuCao; }
    public double getCanNang() { return canNang; }
    public void setCanNang(double canNang) { this.canNang = canNang; }
    public String getTangNguoi() { return tangNguoi; }
    public void setTangNguoi(String tangNguoi) { this.tangNguoi = tangNguoi; }
    public double getCaloMucTieu() { return caloMucTieu; }
    public void setCaloMucTieu(double caloMucTieu) { this.caloMucTieu = caloMucTieu; }
    public double getCarb() { return carb; }
    public void setCarb(double carb) { this.carb = carb; }
    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }
    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }
}