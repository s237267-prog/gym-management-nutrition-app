package bus;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import dao.DangKyGoiTapDAO;
import dao.ThuChiDAO;
import model.DangKyGoiTap;
import model.GoiTap;
import model.HoiVien;
import model.ThuChi;

public class DangKyGoiTapBUS {
    private final DangKyGoiTapDAO dkDao = new DangKyGoiTapDAO();
    private final ThuChiDAO tcDao = new ThuChiDAO();

    public List<DangKyGoiTap> layDanhSachGoiCuaHoiVien(int maHV) {
        return dkDao.layGoiTheoHoiVien(maHV);
    }

    public double kiemTraCongNoCu(int maHV) {
        return dkDao.tinhTongNoHoiVien(maHV);
    }

    public LocalDate tinhNgayBatDauDeXuat(int maHV, int maGoi) {
        String hanCu = dkDao.layNgayHetHanCuoiCungCuaGoi(maHV, maGoi);
        LocalDate homNay = LocalDate.now();
        if (hanCu != null && !hanCu.isEmpty()) {
            LocalDate dateHanCu = LocalDate.parse(hanCu);
            if (!dateHanCu.isBefore(homNay)) {
                return dateHanCu.plusDays(1);
            }
        }
        return homNay;
    }

    public String dangKyGoiMoi(HoiVien hv, GoiTap goi, LocalDate ngayBatDau, double daThanhToan, String nguoiThucHien, String ghiChu) {
        if (hv == null || hv.getMaHV() <= 0) return "Vui lòng chọn hội viên hợp lệ!";
        if (goi == null) return "Vui lòng chọn gói tập!";
        if (daThanhToan < 0 || daThanhToan > goi.getGiaTien()) {
            return "Số tiền thanh toán phải từ 0 đến " + String.format("%,.0f", goi.getGiaTien()) + "đ!";
        }

        LocalDate homNay = LocalDate.now();
        LocalDate ngayHetHan = ngayBatDau.plusMonths(goi.getThoiHanThang());
        double giaApDung = goi.getGiaTien();
        double conNo = giaApDung - daThanhToan;
        int soBuoiKhoiTao = "THEO_BUOI".equals(goi.getLoaiGoi()) ? goi.getSoBuoi() : 0;

        String trangThai = ngayBatDau.isAfter(homNay) ? "Chờ kích hoạt" : "Đang hiệu lực";

        DangKyGoiTap dk = new DangKyGoiTap(
            0, hv.getMaHV(), goi.getMaGoi(),
            homNay.toString(), ngayBatDau.toString(), ngayHetHan.toString(),
            soBuoiKhoiTao, giaApDung, daThanhToan, conNo, trangThai, ghiChu
        );

        int maDKMoi = dkDao.themDangKyGoiTraVeID(dk);
        if (maDKMoi <= 0) {
            return "Lỗi cơ sở dữ liệu khi lưu đăng ký gói tập!";
        }

        String noiDungTC = "Đăng ký gói [" + goi.getTenGoi() + "] (Mã ĐK #" + maDKMoi + ")" +
                           (ghiChu != null && !ghiChu.isEmpty() ? " - " + ghiChu : "");
        ThuChi tc = new ThuChi(
            0, "THU", "Đăng ký / Gia hạn gói tập",
            hv.getHoTen() + " (SĐT: " + hv.getSoDienThoai() + ")",
            giaApDung, daThanhToan, conNo,
            homNay.toString(), nguoiThucHien, noiDungTC, maDKMoi
        );
        tcDao.themGiaoDich(tc);

        return "OK";
    }

    public String chuyenTrangThaiBaoLuu(DangKyGoiTap dk) {
        if (dk == null) return "Chưa chọn gói đăng ký!";
        LocalDate homNay = LocalDate.now();

        if ("Đang hiệu lực".equals(dk.getTrangThai())) {
            String ghiChuMoi = "[Bảo lưu từ " + homNay + "] " + (dk.getGhiChu() != null ? dk.getGhiChu() : "");
            boolean ok = dkDao.capNhatTrangThaiGoi(dk.getMaDK(), "Bảo lưu", dk.getNgayHetHan(), ghiChuMoi);
            return ok ? "Đã chuyển gói sang trạng thái BẢO LƯU!" : "Lỗi cập nhật trạng thái!";
        } else if ("Bảo lưu".equals(dk.getTrangThai())) {
            long soNgayCongBu = 0;
            String gc = dk.getGhiChu() != null ? dk.getGhiChu() : "";
            if (gc.startsWith("[Bảo lưu từ ") && gc.length() >= 22) {
                try {
                    LocalDate ngayTamDung = LocalDate.parse(gc.substring(12, 22));
                    soNgayCongBu = Math.max(0, ChronoUnit.DAYS.between(ngayTamDung, homNay));
                } catch (Exception ignored) {}
            }
            LocalDate hanMoi = LocalDate.parse(dk.getNgayHetHan()).plusDays(soNgayCongBu);
            String ghiChuMoi = "Đã mở lại ngày " + homNay + " (+" + soNgayCongBu + " ngày bù)";
            boolean ok = dkDao.capNhatTrangThaiGoi(dk.getMaDK(), "Đang hiệu lực", hanMoi.toString(), ghiChuMoi);
            return ok ? "Đã KÍCH HOẠT LẠI gói tập (Cộng bù " + soNgayCongBu + " ngày, hạn mới: " + hanMoi + ")!" : "Lỗi cập nhật!";
        }
        return "Chỉ hỗ trợ bảo lưu / mở lại các gói đang hiệu lực hoặc đang bảo lưu!";
    }

    public boolean xoaGoiDaDangKy(int maDK) {
        return dkDao.xoaDangKyGoi(maDK);
    }
}