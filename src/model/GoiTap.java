package model;

public class GoiTap {
    private int maGoi;
    private String tenGoi;
    private int thoiHanThang;
    private double giaTien;
    private String moTa;
    private String loaiGoi; // "THEO_THANG" hoặc "THEO_BUOI"
    private int soBuoi;     // Số buổi PT/lớp (nếu là gói theo buổi)

    public GoiTap() {}

    public GoiTap(int maGoi, String tenGoi, int thoiHanThang, double giaTien, String moTa) {
        this(maGoi, tenGoi, thoiHanThang, giaTien, moTa, "THEO_THANG", 0);
    }

    public GoiTap(int maGoi, String tenGoi, int thoiHanThang, double giaTien, String moTa, String loaiGoi, int soBuoi) {
        this.maGoi = maGoi;
        this.tenGoi = tenGoi;
        this.thoiHanThang = thoiHanThang;
        this.giaTien = giaTien;
        this.moTa = moTa;
        this.loaiGoi = loaiGoi != null ? loaiGoi : "THEO_THANG";
        this.soBuoi = soBuoi;
    }

    public int getMaGoi() { return maGoi; }
    public void setMaGoi(int maGoi) { this.maGoi = maGoi; }

    public String getTenGoi() { return tenGoi; }
    public void setTenGoi(String tenGoi) { this.tenGoi = tenGoi; }

    public int getThoiHanThang() { return thoiHanThang; }
    public void setThoiHanThang(int thoiHanThang) { this.thoiHanThang = thoiHanThang; }

    public double getGiaTien() { return giaTien; }
    public void setGiaTien(double giaTien) { this.giaTien = giaTien; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getLoaiGoi() { return loaiGoi; }
    public void setLoaiGoi(String loaiGoi) { this.loaiGoi = loaiGoi; }

    public int getSoBuoi() { return soBuoi; }
    public void setSoBuoi(int soBuoi) { this.soBuoi = soBuoi; }

    @Override
    public String toString() {
        String chiTiet = "THEO_BUOI".equals(loaiGoi)
                ? soBuoi + " buổi / hạn " + thoiHanThang + " tháng"
                : thoiHanThang + " tháng";
        return tenGoi + " (" + chiTiet + " - " + String.format("%,.0f", giaTien) + "đ)";
    }
}