package model;

public class ThuChi {
    private int maGD;
    private String loaiGD;
    private String danhMuc;
    private String doiTuong;
    private double tongTien;
    private double daThanhToan;
    private double conNo;
    private String ngayGD;
    private String nguoiThucHien;
    private String ghiChu;
    private int maDK; // Liên kết tới mã đăng ký gói tập (0 nếu giao dịch ngoài)

    public ThuChi() {}

    public ThuChi(int maGD, String loaiGD, String danhMuc, String doiTuong, double tongTien,
                  double daThanhToan, double conNo, String ngayGD, String nguoiThucHien, String ghiChu) {
        this(maGD, loaiGD, danhMuc, doiTuong, tongTien, daThanhToan, conNo, ngayGD, nguoiThucHien, ghiChu, 0);
    }

    public ThuChi(int maGD, String loaiGD, String danhMuc, String doiTuong, double tongTien,
                  double daThanhToan, double conNo, String ngayGD, String nguoiThucHien, String ghiChu, int maDK) {
        this.maGD = maGD;
        this.loaiGD = loaiGD;
        this.danhMuc = danhMuc;
        this.doiTuong = doiTuong;
        this.tongTien = tongTien;
        this.daThanhToan = daThanhToan;
        this.conNo = conNo;
        this.ngayGD = ngayGD;
        this.nguoiThucHien = nguoiThucHien;
        this.ghiChu = ghiChu;
        this.maDK = maDK;
    }

    public int getMaGD() { return maGD; }
    public void setMaGD(int maGD) { this.maGD = maGD; }
    public String getLoaiGD() { return loaiGD; }
    public void setLoaiGD(String loaiGD) { this.loaiGD = loaiGD; }
    public String getDanhMuc() { return danhMuc; }
    public void setDanhMuc(String danhMuc) { this.danhMuc = danhMuc; }
    public String getDoiTuong() { return doiTuong; }
    public void setDoiTuong(String doiTuong) { this.doiTuong = doiTuong; }
    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }
    public double getDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(double daThanhToan) { this.daThanhToan = daThanhToan; }
    public double getConNo() { return conNo; }
    public void setConNo(double conNo) { this.conNo = conNo; }
    public String getNgayGD() { return ngayGD; }
    public void setNgayGD(String ngayGD) { this.ngayGD = ngayGD; }
    public String getNguoiThucHien() { return nguoiThucHien; }
    public void setNguoiThucHien(String nguoiThucHien) { this.nguoiThucHien = nguoiThucHien; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public int getMaDK() { return maDK; }
    public void setMaDK(int maDK) { this.maDK = maDK; }
}