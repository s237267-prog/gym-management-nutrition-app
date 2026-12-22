package dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JOptionPane;
import model.DangKyGoiTap;
import util.DBConnection;

public class DiemDanhDAO {

    public static class KetQuaCheckIn {
        public boolean hopLe;
        public boolean sapHetHan;
        public String thongBaoNgan;
        public String chiTietPopup;

        public KetQuaCheckIn(boolean hopLe, boolean sapHetHan, String thongBaoNgan, String chiTietPopup) {
            this.hopLe = hopLe;
            this.sapHetHan = sapHetHan;
            this.thongBaoNgan = thongBaoNgan;
            this.chiTietPopup = chiTietPopup;
        }
    }

    public KetQuaCheckIn xuLyCheckInTheoSDT(String sdt) {
        DangKyGoiTapDAO dkDao = new DangKyGoiTapDAO();
        dkDao.capNhatTrangThaiTuDong();

        String sqlTimHV = "SELECT MaHV, HoTen FROM HoiVien WHERE SoDienThoai = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlTimHV)) {

            pstmt.setString(1, sdt.trim());
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                return new KetQuaCheckIn(
                    false, false,
                    "KHÔNG TÌM THẤY SĐT: " + sdt,
                    "Không tìm thấy hội viên nào đăng ký với số điện thoại: " + sdt
                );
            }

            int maHV = rs.getInt("MaHV");
            String hoTen = rs.getString("HoTen");
            LocalDateTime bayGio = LocalDateTime.now();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String thoiGianHienTai = bayGio.format(fmt);
            LocalDate homNay = LocalDate.now();

            // 1. Kiểm tra Anti-Passback (Chống quẹt trùng dưới 60 phút)
            String lanCheckInGanNhat = layLanCheckInThanhCongGanNhat(conn, maHV);
            if (lanCheckInGanNhat != null) {
                LocalDateTime thoiDiemCu = LocalDateTime.parse(lanCheckInGanNhat, fmt);
                long phutCachNhau = ChronoUnit.MINUTES.between(thoiDiemCu, bayGio);
                if (phutCachNhau >= 0 && phutCachNhau < 60) {
                    int xacNhan = JOptionPane.showConfirmDialog(null,
                        "CẢNH BÁO CHECK-IN KÉP (ANTI-PASSBACK)!\n\n" +
                        "Hội viên " + hoTen + " vừa check-in cách đây " + phutCachNhau + " phút (lúc " + lanCheckInGanNhat.substring(11, 16) + ").\n" +
                        "Bạn có chắc chắn muốn cho phép check-in thêm lượt nữa không?",
                        "Kiểm soát ra vào phòng tập", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (xacNhan != JOptionPane.YES_OPTION) {
                        return new KetQuaCheckIn(false, true,
                            "TỪ CHỐI CHECK-IN KÉP: " + hoTen + " (Đã vào lúc " + lanCheckInGanNhat.substring(11, 16) + ")",
                            "Đã hủy thao tác check-in trùng trong vòng 60 phút.");
                    }
                }
            }

            // 2. Lấy danh sách các gói đang hiệu lực
            List<DangKyGoiTap> dsGoiHieuLuc = dkDao.layGoiDangHieuLuc(maHV);
            if (dsGoiHieuLuc.isEmpty()) {
                luuLichSuDiemDanh(conn, maHV, thoiGianHienTai, "Từ chối (Không có gói hiệu lực)");
                return new KetQuaCheckIn(
                    false, false,
                    "TỪ CHỐI: " + hoTen + " (Không có gói tập nào đang hiệu lực)",
                    "CẢNH BÁO: HỘI VIÊN KHÔNG CÓ GÓI TẬP HIỆU LỰC!\n\n" +
                    "• Hội viên : " + hoTen + " (Mã HV: " + maHV + ")\n" +
                    "• Tình trạng: Tất cả các gói đã hết hạn, hết buổi PT hoặc đang bảo lưu.\n\n" +
                    "Vui lòng mời hội viên đăng ký/gia hạn gói tập trước khi vào phòng!"
                );
            }

            // 3. Xử lý chọn gói sử dụng hôm nay nếu có gói THEO_BUOI (PT / Lớp nhóm)
            DangKyGoiTap goiPTDuocChon = null;
            boolean coGoiTheoBuoi = dsGoiHieuLuc.stream().anyMatch(g -> "THEO_BUOI".equals(g.getLoaiGoi()));

            if (coGoiTheoBuoi) {
                String[] luaChon = new String[dsGoiHieuLuc.size()];
                for (int i = 0; i < dsGoiHieuLuc.size(); i++) {
                    DangKyGoiTap g = dsGoiHieuLuc.get(i);
                    if ("THEO_BUOI".equals(g.getLoaiGoi())) {
                        luaChon[i] = g.getTenGoi() + " [Trừ 1 buổi - Còn " + g.getSoBuoiConLai() + " buổi]";
                    } else {
                        luaChon[i] = g.getTenGoi() + " [Tập tự do theo tháng - Không trừ buổi]";
                    }
                }
                Object chon = JOptionPane.showInputDialog(null,
                    "Hội viên " + hoTen + " có gói tính theo buổi (PT/Lớp).\nChọn gói sử dụng cho buổi tập hôm nay:",
                    "Chọn gói Check-in", JOptionPane.QUESTION_MESSAGE, null, luaChon, luaChon[0]);

                if (chon == null) {
                    return new KetQuaCheckIn(false, true, "Đã hủy Check-in cho " + hoTen, "Thao tác Check-in đã được hủy.");
                }
                for (int i = 0; i < luaChon.length; i++) {
                    if (luaChon[i].equals(chon) && "THEO_BUOI".equals(dsGoiHieuLuc.get(i).getLoaiGoi())) {
                        goiPTDuocChon = dsGoiHieuLuc.get(i);
                        break;
                    }
                }
            }

            String thongTinTruBuoi = "";
            if (goiPTDuocChon != null) {
                int buoiCon = dkDao.truMotBuoiTap(conn, goiPTDuocChon.getMaDK());
                goiPTDuocChon.setSoBuoiConLai(buoiCon);
                thongTinTruBuoi = " | Đã trừ 1 buổi [" + goiPTDuocChon.getTenGoi() + "], còn " + buoiCon + " buổi";
            }

            luuLichSuDiemDanh(conn, maHV, thoiGianHienTai, "Thành công" + thongTinTruBuoi);
            int soBuoiThangNay = demSoBuoiTrongThang(conn, maHV, homNay.format(DateTimeFormatter.ofPattern("yyyy-MM")));

            StringBuilder chiTietGoi = new StringBuilder();
            boolean coGoiSapHet = false;

            for (DangKyGoiTap dk : dsGoiHieuLuc) {
                long ngayCon = ChronoUnit.DAYS.between(homNay, LocalDate.parse(dk.getNgayHetHan()));
                boolean isBuoi = "THEO_BUOI".equals(dk.getLoaiGoi());
                boolean sapHet = (ngayCon <= 5) || (isBuoi && dk.getSoBuoiConLai() <= 2);
                if (sapHet) coGoiSapHet = true;

                chiTietGoi.append("   + ").append(dk.getTenGoi());
                if (isBuoi) {
                    chiTietGoi.append(" -> Còn ").append(dk.getSoBuoiConLai()).append(" buổi (Hạn: ").append(dk.getNgayHetHan()).append(")");
                } else {
                    chiTietGoi.append(" -> Hạn: ").append(dk.getNgayHetHan()).append(" (Còn ").append(ngayCon).append(" ngày)");
                }
                if (sapHet) chiTietGoi.append(" [SẮP HẾT]");
                chiTietGoi.append("\n");
            }

            String canhBaoGiaHan = coGoiSapHet ? "\n[LƯU Ý]: Hội viên có gói sắp hết hạn hoặc sắp hết buổi, hãy nhắc gia hạn!" : "";

            return new KetQuaCheckIn(
                true, coGoiSapHet,
                "HỢP LỆ: " + hoTen + thongTinTruBuoi + " | Buổi thứ " + soBuoiThangNay + " trong tháng",
                "CHECK-IN THÀNH CÔNG - CHÀO MỪNG HỘI VIÊN!\n\n" +
                "• Hội viên  : " + hoTen + " (Mã HV: " + maHV + ")\n" +
                (thongTinTruBuoi.isEmpty() ? "" : "• Khấu trừ  : Đã trừ 1 buổi gói " + goiPTDuocChon.getTenGoi() + " (Còn lại: " + goiPTDuocChon.getSoBuoiConLai() + " buổi)\n") +
                "• Danh sách gói đang sở hữu:\n" +
                chiTietGoi.toString() +
                "• Tần suất  : Đây là buổi tập thứ " + soBuoiThangNay + " trong tháng này." +
                canhBaoGiaHan
            );

        } catch (Exception e) {
            e.printStackTrace();
            return new KetQuaCheckIn(false, false, "Lỗi hệ thống khi kiểm tra!", "Lỗi: " + e.getMessage());
        }
    }

    private String layLanCheckInThanhCongGanNhat(Connection conn, int maHV) throws SQLException {
        String sql = "SELECT ThoiGianCheckIn FROM DiemDanh WHERE MaHV = ? AND TrangThai LIKE 'Thành công%' ORDER BY MaDD DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHV);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        }
        return null;
    }

    private void luuLichSuDiemDanh(Connection conn, int maHV, String thoiGian, String trangThai) throws SQLException {
        String sqlInsert = "INSERT INTO DiemDanh (MaHV, ThoiGianCheckIn, TrangThai) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setInt(1, maHV);
            ps.setString(2, thoiGian);
            ps.setString(3, trangThai);
            ps.executeUpdate();
        }
    }

    private int demSoBuoiTrongThang(Connection conn, int maHV, String namThang) throws SQLException {
        String sqlCount = "SELECT COUNT(*) FROM DiemDanh WHERE MaHV = ? AND TrangThai LIKE 'Thành công%' AND ThoiGianCheckIn LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCount)) {
            ps.setInt(1, maHV);
            ps.setString(2, namThang + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 1;
    }
}