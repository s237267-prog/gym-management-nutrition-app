package model;

public class DangKyGoiTap {
    private int maDK;
    private int maHV;
    private String tenHV;
    private int maGoi;
    private String tenGoi;
    private String loaiGoi;     // "THEO_THANG" hoặc "THEO_BUOI"
    private int soBuoiConLai;
    private String ngayDangKy;
    private String ngayBatDau;
    private String ngayHetHan;
    private double giaApDung;
    private double daThanhToan;
    private double conNo;
    private String trangThai;
    private String ghiChu;

    public DangKyGoiTap() {}

    public DangKyGoiTap(int maDK, int maHV, int maGoi, String ngayDangKy, String ngayBatDau,
                        String ngayHetHan, int soBuoiConLai, double giaApDung, double daThanhToan,
                        double conNo, String trangThai, String ghiChu) {
        this.maDK = maDK;
        this.maHV = maHV;
        this.maGoi = maGoi;
        this.ngayDangKy = ngayDangKy;
        this.ngayBatDau = ngayBatDau;
        this.ngayHetHan = ngayHetHan;
        this.soBuoiConLai = soBuoiConLai;
        this.giaApDung = giaApDung;
        this.daThanhToan = daThanhToan;
        this.conNo = conNo;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public int getMaDK() { return maDK; }
    public void setMaDK(int maDK) { this.maDK = maDK; }

    public int getMaHV() { return maHV; }
    public void setMaHV(int maHV) { this.maHV = maHV; }

    public String getTenHV() { return tenHV; }
    public void setTenHV(String tenHV) { this.tenHV = tenHV; }

    public int getMaGoi() { return maGoi; }
    public void setMaGoi(int maGoi) { this.maGoi = maGoi; }

    public String getTenGoi() { return tenGoi; }
    public void setTenGoi(String tenGoi) { this.tenGoi = tenGoi; }

    public String getLoaiGoi() { return loaiGoi; }
    public void setLoaiGoi(String loaiGoi) { this.loaiGoi = loaiGoi; }

    public int getSoBuoiConLai() { return soBuoiConLai; }
    public void setSoBuoiConLai(int soBuoiConLai) { this.soBuoiConLai = soBuoiConLai; }

    public String getNgayDangKy() { return ngayDangKy; }
    public void setNgayDangKy(String ngayDangKy) { this.ngayDangKy = ngayDangKy; }

    public String getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(String ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public String getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(String ngayHetHan) { this.ngayHetHan = ngayHetHan; }

    public double getGiaApDung() { return giaApDung; }
    public void setGiaApDung(double giaApDung) { this.giaApDung = giaApDung; }

    public double getDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(double daThanhToan) { this.daThanhToan = daThanhToan; }

    public double getConNo() { return conNo; }
    public void setConNo(double conNo) { this.conNo = conNo; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}