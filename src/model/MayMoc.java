package model;

public class MayMoc {
    private int maMay;
    private String tenMay;
    private String loaiMay;
    private double giaMua;
    private int soLuong;
    private String tinhTrang;
    private String hinhAnh;

    public MayMoc() {}

    public MayMoc(int maMay, String tenMay, String loaiMay, double giaMua, int soLuong, String tinhTrang, String hinhAnh) {
        this.maMay = maMay;
        this.tenMay = tenMay;
        this.loaiMay = loaiMay;
        this.giaMua = giaMua;
        this.soLuong = soLuong;
        this.tinhTrang = tinhTrang;
        this.hinhAnh = hinhAnh;
    }

    public int getMaMay() { return maMay; }
    public void setMaMay(int maMay) { this.maMay = maMay; }
    public String getTenMay() { return tenMay; }
    public void setTenMay(String tenMay) { this.tenMay = tenMay; }
    public String getLoaiMay() { return loaiMay; }
    public void setLoaiMay(String loaiMay) { this.loaiMay = loaiMay; }
    public double getGiaMua() { return giaMua; }
    public void setGiaMua(double giaMua) { this.giaMua = giaMua; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }
    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }
}