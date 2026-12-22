package model;

public class HoiVien {
    private int maHV;
    private String hoTen;
    private String gioiTinh;
    private int namSinh;
    private String soDienThoai;
    private int maGoi;
    private String tenGoi; // Dùng để hiển thị tên gói lên bảng
    private String ngayBatDau;
    private String ngayHetHan;

    public HoiVien() {}

    public HoiVien(int maHV, String hoTen, String gioiTinh, int namSinh, String soDienThoai, int maGoi, String ngayBatDau, String ngayHetHan) {
        this.maHV = maHV;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.namSinh = namSinh;
        this.soDienThoai = soDienThoai;
        this.maGoi = maGoi;
        this.ngayBatDau = ngayBatDau;
        this.ngayHetHan = ngayHetHan;
    }

    public int getMaHV() { return maHV; }
    public void setMaHV(int maHV) { this.maHV = maHV; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public int getNamSinh() { return namSinh; }
    public void setNamSinh(int namSinh) { this.namSinh = namSinh; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public int getMaGoi() { return maGoi; }
    public void setMaGoi(int maGoi) { this.maGoi = maGoi; }

    public String getTenGoi() { return tenGoi; }
    public void setTenGoi(String tenGoi) { this.tenGoi = tenGoi; }

    public String getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(String ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public String getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(String ngayHetHan) { this.ngayHetHan = ngayHetHan; }

    @Override
    public String toString() {
        return maHV + " - " + hoTen + " (" + soDienThoai + ")";
    }
}