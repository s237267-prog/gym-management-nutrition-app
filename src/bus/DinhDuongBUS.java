package bus;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DinhDuongBUS {

    public enum TangNguoi {
        ECTOMORPH, // Tạng gầy (Khó tăng cân)
        MESOMORPH, // Tạng trung bình (Cân đối)
        ENDOMORPH  // Tạng dễ béo (Dễ tích mỡ)
    }

    public static class KetQuaDinhDuong {
        public double bmi;
        public String danhGiaBMI;
        public String canhBaoAnToan;
        public long bmr;
        public long tdee;
        public long caloMucTieu;
        public long carb;
        public long protein;
        public long fat;

        public KetQuaDinhDuong(double bmi, String danhGiaBMI, String canhBaoAnToan, long bmr, long tdee, long caloMucTieu, long carb, long protein, long fat) {
            this.bmi = bmi;
            this.danhGiaBMI = danhGiaBMI;
            this.canhBaoAnToan = canhBaoAnToan;
            this.bmr = bmr;
            this.tdee = tdee;
            this.caloMucTieu = caloMucTieu;
            this.carb = carb;
            this.protein = protein;
            this.fat = fat;
        }
    }

    public static class MonAnGoiY {
        public String buaAn;
        public String tenMon;
        public long khoiLuongGram;
        public String quyDoiDanDa;

        public MonAnGoiY(String buaAn, String tenMon, long khoiLuongGram, String quyDoiDanDa) {
            this.buaAn = buaAn;
            this.tenMon = tenMon;
            this.khoiLuongGram = khoiLuongGram;
            this.quyDoiDanDa = quyDoiDanDa;
        }
    }

    public static class BuoiTapGoiY {
        public String ngayTap;
        public String nhomCo;
        public String baiTapChiTiet;
        public String hiepVaCardio;

        public BuoiTapGoiY(String ngayTap, String nhomCo, String baiTapChiTiet, String hiepVaCardio) {
            this.ngayTap = ngayTap;
            this.nhomCo = nhomCo;
            this.baiTapChiTiet = baiTapChiTiet;
            this.hiepVaCardio = hiepVaCardio;
        }
    }

    private static class NguyenLieuVN {
        String ten;
        double dinhDuongTren100g;
        double donViChuan;
        String tenDonVi;
        String ghiChu;
        boolean phuHopEndo;
        boolean phuHopEcto;

        NguyenLieuVN(String ten, double dd100g, double dvChuan, String tenDv, String ghiChu, boolean endo, boolean ecto) {
            this.ten = ten;
            this.dinhDuongTren100g = dd100g;
            this.donViChuan = dvChuan;
            this.tenDonVi = tenDv;
            this.ghiChu = ghiChu;
            this.phuHopEndo = endo;
            this.phuHopEcto = ecto;
        }
    }

    private final Random random = new Random();

    // Tự động xác định tạng người dựa trên chỉ số BMI chuẩn châu Á (IDI & WPRO)
    public TangNguoi deXuatTangNguoi(double canNang, double chieuCao) {
        double chieuCaoMet = chieuCao / 100.0;
        double bmi = canNang / (chieuCaoMet * chieuCaoMet);
        if (bmi < 18.5) {
            return TangNguoi.ECTOMORPH;
        } else if (bmi < 23.0) {
            return TangNguoi.MESOMORPH;
        } else {
            return TangNguoi.ENDOMORPH;
        }
    }

    public KetQuaDinhDuong tinhToanDinhDuong(String gioiTinh, double canNang, double chieuCao, int tuoi, double heSoVanDong, TangNguoi tangNguoi) {
        // 1. Tính BMI & Đánh giá thể trạng (chuẩn IDI & WPRO cho người châu Á)
        double chieuCaoMet = chieuCao / 100.0;
        double bmi = canNang / (chieuCaoMet * chieuCaoMet);
        String danhGiaBMI;
        if (bmi < 18.5) danhGiaBMI = "Thiếu cân (Gầy)";
        else if (bmi < 23.0) danhGiaBMI = "Cân đối (Bình thường)";
        else if (bmi < 25.0) danhGiaBMI = "Thừa cân";
        else danhGiaBMI = "Béo phì";

        // 2. Kiểm tra cảnh báo an toàn chéo giữa BMI thực tế và Tạng người được chọn
        String canhBao = "";
        if (bmi >= 25.0 && tangNguoi == TangNguoi.ECTOMORPH) {
            canhBao = "Cảnh báo: Chỉ số BMI hiện tại ở mức Béo phì (" + String.format("%.1f", bmi) + "). Không nên nạp thặng dư +450 kcal của tạng Ectomorph, hãy cân nhắc chuyển sang chế độ giảm mỡ (Endomorph)!";
        } else if (bmi < 18.5 && tangNguoi == TangNguoi.ENDOMORPH) {
            canhBao = "Cảnh báo: Chỉ số BMI hiện tại đang Thiếu cân (" + String.format("%.1f", bmi) + "). Không nên cắt giảm -450 kcal của tạng Endomorph để tránh suy nhược cơ thể!";
        }

        // 3. Tính BMR, TDEE & Macro
        double bmr = (10 * canNang) + (6.25 * chieuCao) - (5 * tuoi);
        bmr += gioiTinh.equalsIgnoreCase("Nam") ? 5 : -161;

        double tdee = bmr * heSoVanDong;
        double caloMucTieu = tdee;
        double tyLeCarb = 0, tyLePro = 0, tyLeFat = 0;

        switch (tangNguoi) {
            case ECTOMORPH:
                caloMucTieu = tdee + 450;
                tyLeCarb = 0.50;
                tyLePro = 0.25;
                tyLeFat = 0.25;
                break;
            case MESOMORPH:
                caloMucTieu = tdee;
                tyLeCarb = 0.40;
                tyLePro = 0.30;
                tyLeFat = 0.30;
                break;
            case ENDOMORPH:
                caloMucTieu = Math.max(1200, tdee - 450);
                tyLeCarb = 0.25;
                tyLePro = 0.40;
                tyLeFat = 0.35;
                break;
        }

        long gramCarb = Math.round((caloMucTieu * tyLeCarb) / 4.0);
        long gramPro = Math.round((caloMucTieu * tyLePro) / 4.0);
        long gramFat = Math.round((caloMucTieu * tyLeFat) / 9.0);

        return new KetQuaDinhDuong(bmi, danhGiaBMI, canhBao, Math.round(bmr), Math.round(tdee), Math.round(caloMucTieu), gramCarb, gramPro, gramFat);
    }

    private long tinhGram(double luongChatCan, double chatTren100g) {
        return Math.max(15, Math.round((luongChatCan / chatTren100g) * 100));
    }

    private String dinhDangQuyDoi(long gram, NguyenLieuVN nl) {
        if (nl.donViChuan <= 0) return nl.ghiChu;
        double soLuong = gram / nl.donViChuan;
        if (soLuong < 0.7) {
            return "Khoảng 1/2 " + nl.tenDonVi + " (" + nl.ghiChu + ")";
        }
        return String.format("Khoảng %.1f %s (%s)", soLuong, nl.tenDonVi, nl.ghiChu).replace(".0 ", " ");
    }

    private List<NguyenLieuVN> locTheoTangNguoi(List<NguyenLieuVN> nguon, TangNguoi tang) {
        List<NguyenLieuVN> ketQua = new ArrayList<>();
        for (NguyenLieuVN nl : nguon) {
            if (tang == TangNguoi.ENDOMORPH && nl.phuHopEndo) ketQua.add(nl);
            else if (tang == TangNguoi.ECTOMORPH && nl.phuHopEcto) ketQua.add(nl);
            else if (tang == TangNguoi.MESOMORPH) ketQua.add(nl);
        }
        return ketQua.isEmpty() ? nguon : ketQua;
    }

    // Sinh thực đơn Việt Nam thông minh
    public List<MonAnGoiY> taoThucDonThongMinh(KetQuaDinhDuong macro, TangNguoi tangNguoi) {
        List<MonAnGoiY> thucDon = new ArrayList<>();

        List<NguyenLieuVN> dsCarbSang = List.of(
            new NguyenLieuVN("Bánh mì trắng Việt Nam", 49.0, 80.0, "ổ vừa", "giòn nóng", false, true),
            new NguyenLieuVN("Bánh mì đen / Nguyên cám", 45.0, 35.0, "lát", "tinh bột chậm", true, true),
            new NguyenLieuVN("Bánh phở tươi", 26.0, 180.0, "tô vừa", "trụng nước sôi, ít béo", true, true),
            new NguyenLieuVN("Bún tươi / Bún gạo lứt", 25.0, 180.0, "tô vừa", "ăn kèm rau sống", true, true),
            new NguyenLieuVN("Yến mạch cán dẹt nấu cháo", 66.0, 50.0, "chén khô", "no lâu, ổn định đường huyết", true, false),
            new NguyenLieuVN("Xôi trắng / Xôi đậu xanh", 42.0, 120.0, "gói nhỏ", "năng lượng cao cho người gầy", false, true)
        );

        List<NguyenLieuVN> dsProSang = List.of(
            new NguyenLieuVN("Trứng gà ta ốp la / luộc", 13.0, 55.0, "quả", "tối đa 2-3 quả", true, true),
            new NguyenLieuVN("Thịt bò thăn thái mỏng (tái)", 26.0, 100.0, "lạng", "giàu sắt & creatine", true, true),
            new NguyenLieuVN("Ức gà xé phay / Áp chảo", 31.0, 100.0, "lạng", "nạc hoàn toàn", true, true),
            new NguyenLieuVN("Chả lụa ức gà / Giò lụa nạc", 22.0, 50.0, "khoanh", "tiện lợi buổi sáng", true, true)
        );

        List<NguyenLieuVN> dsCarbChinh = List.of(
            new NguyenLieuVN("Cơm trắng nấu chín", 28.0, 150.0, "chén", "dễ tiêu hóa", false, true),
            new NguyenLieuVN("Cơm gạo lứt đỏ nấu chín", 24.0, 150.0, "chén", "giàu chất xơ, no lâu", true, false),
            new NguyenLieuVN("Khoai lang mật / Khoai tím luộc", 20.0, 120.0, "củ vừa", "tinh bột sạch", true, true),
            new NguyenLieuVN("Bún gạo lứt luộc", 25.0, 160.0, "tô", "đổi vị thay cơm", true, true),
            new NguyenLieuVN("Nui / Mì Ý luộc", 30.0, 150.0, "đĩa vừa", "nạp carb nhanh", false, true)
        );

        List<NguyenLieuVN> dsProChinh = List.of(
            new NguyenLieuVN("Ức gà phi lê áp chảo / luộc", 31.0, 100.0, "lạng", "cân sau chế biến", true, true),
            new NguyenLieuVN("Cá lóc hấp bầu / Kho lạt", 26.0, 100.0, "lạng", "đạm trắng dễ hấp thu", true, true),
            new NguyenLieuVN("Cá diêu hồng hấp gừng hành", 25.0, 100.0, "lạng", "ít béo, thanh đạm", true, true),
            new NguyenLieuVN("Thịt nạc thăn heo luộc / rim", 27.0, 100.0, "lạng", "bỏ phần mỡ bì", true, true),
            new NguyenLieuVN("Tôm sú hấp sả / Rim tiêu", 24.0, 100.0, "lạng", "đã bóc vỏ", true, true),
            new NguyenLieuVN("Thịt bò thăn xào bông cải", 26.0, 100.0, "lạng", "giàu đạm & kẽm", true, true),
            new NguyenLieuVN("Cá hồi / Cá thu áp chảo", 22.0, 100.0, "lạng", "giàu Omega-3 tăng cân", false, true)
        );

        String[] dsRau = {
            "Rau muống luộc / Xào tỏi ít dầu",
            "Bông cải xanh / Cải thìa luộc",
            "Canh bí đao nấu tôm / thịt bằm",
            "Canh rau ngót / Mồng tơi thanh mát",
            "Đậu bắp luộc + Cà chua bi",
            "Bắp cải luộc / Su su luộc"
        };

        List<NguyenLieuVN> dsBuaPhu = List.of(
            new NguyenLieuVN("Khoai lang luộc", 20.0, 120.0, "củ vừa", "nạp năng lượng bền trước tập", true, true),
            new NguyenLieuVN("Chuối sứ / Chuối già chín", 23.0, 100.0, "quả", "chống chuột rút khi tập", true, true),
            new NguyenLieuVN("Bánh mì nguyên cám + Bơ đậu phộng", 45.0, 35.0, "lát", "bổ sung năng lượng nhanh", false, true),
            new NguyenLieuVN("Ngô (Bắp) nếp / Bắp Mỹ luộc", 21.0, 150.0, "trái", "giàu chất xơ & vitamin B", true, true)
        );

        List<NguyenLieuVN> carbSangLoc = locTheoTangNguoi(dsCarbSang, tangNguoi);
        List<NguyenLieuVN> proSangLoc = locTheoTangNguoi(dsProSang, tangNguoi);
        List<NguyenLieuVN> carbChinhLoc = locTheoTangNguoi(dsCarbChinh, tangNguoi);
        List<NguyenLieuVN> proChinhLoc = locTheoTangNguoi(dsProChinh, tangNguoi);
        List<NguyenLieuVN> buaPhuLoc = locTheoTangNguoi(dsBuaPhu, tangNguoi);

        // BỮA SÁNG
        NguyenLieuVN chonCarbSang = carbSangLoc.get(random.nextInt(carbSangLoc.size()));
        NguyenLieuVN chonProSang = proSangLoc.get(random.nextInt(proSangLoc.size()));

        long gCarbSang = tinhGram(macro.carb * 0.25, chonCarbSang.dinhDuongTren100g);
        thucDon.add(new MonAnGoiY("Bữa Sáng", chonCarbSang.ten, gCarbSang, dinhDangQuyDoi(gCarbSang, chonCarbSang)));

        if (chonProSang.ten.contains("Trứng")) {
            long gTrung = Math.min(110, tinhGram(macro.protein * 0.25, chonProSang.dinhDuongTren100g));
            double damTrung = (gTrung / 100.0) * 13.0;
            thucDon.add(new MonAnGoiY("Bữa Sáng", chonProSang.ten, gTrung, dinhDangQuyDoi(gTrung, chonProSang)));

            double damThieu = (macro.protein * 0.25) - damTrung;
            if (damThieu > 4) {
                long mlSua = tinhGram(damThieu, 3.2);
                thucDon.add(new MonAnGoiY("Bữa Sáng", "Sữa tươi không đường", mlSua,
                        String.format("Khoảng %.1f hộp 220ml (bù đạm sáng)", mlSua / 220.0).replace(".0 ", " ")));
            }
        } else {
            long gProSang = tinhGram(macro.protein * 0.25, chonProSang.dinhDuongTren100g);
            thucDon.add(new MonAnGoiY("Bữa Sáng", chonProSang.ten, gProSang, dinhDangQuyDoi(gProSang, chonProSang)));
        }

        // BỮA TRƯA
        NguyenLieuVN chonCarbTrua = carbChinhLoc.get(random.nextInt(carbChinhLoc.size()));
        int idxProTrua = random.nextInt(proChinhLoc.size());
        NguyenLieuVN chonProTrua = proChinhLoc.get(idxProTrua);
        int idxRauTrua = random.nextInt(dsRau.length);

        long gCarbTrua = tinhGram(macro.carb * 0.35, chonCarbTrua.dinhDuongTren100g);
        long gProTrua = tinhGram(macro.protein * 0.35, chonProTrua.dinhDuongTren100g);
        long gDauAn = tinhGram(macro.fat * 0.35, 100.0);

        thucDon.add(new MonAnGoiY("Bữa Trưa", chonCarbTrua.ten, gCarbTrua, dinhDangQuyDoi(gCarbTrua, chonCarbTrua)));
        thucDon.add(new MonAnGoiY("Bữa Trưa", chonProTrua.ten, gProTrua, dinhDangQuyDoi(gProTrua, chonProTrua)));
        thucDon.add(new MonAnGoiY("Bữa Trưa", dsRau[idxRauTrua], 150, "1 đĩa vừa (bổ sung vitamin & chất xơ)"));
        thucDon.add(new MonAnGoiY("Bữa Trưa", "Dầu ô liu / Dầu thực vật chế biến", gDauAn,
                "Khoảng " + Math.max(1, Math.round(gDauAn / 5.0)) + " thìa cà phê (chất béo tốt)"));

        // BỮA PHỤ TRƯỚC TẬP
        NguyenLieuVN chonPhu = buaPhuLoc.get(random.nextInt(buaPhuLoc.size()));
        long gPhu = tinhGram(macro.carb * 0.15, chonPhu.dinhDuongTren100g);
        thucDon.add(new MonAnGoiY("Bữa Phụ (Trước tập 1h)", chonPhu.ten, gPhu, dinhDangQuyDoi(gPhu, chonPhu)));

        if (tangNguoi == TangNguoi.ENDOMORPH) {
            thucDon.add(new MonAnGoiY("Bữa Phụ (Trước tập 1h)", "Sữa chua không đường / Cà phê đen", 100, "1 hũ nhỏ (hỗ trợ đốt mỡ khi tập)"));
        } else {
            long gHat = tinhGram(macro.fat * 0.25, 49.0);
            thucDon.add(new MonAnGoiY("Bữa Phụ (Trước tập 1h)", "Hạt điều / Hạnh nhân / Đậu phộng", gHat, "Khoảng 1 nắm tay nhỏ"));
        }

        // BỮA TỐI SAU TẬP
        int idxProToi = (idxProTrua + 1 + random.nextInt(Math.max(1, proChinhLoc.size() - 1))) % proChinhLoc.size();
        NguyenLieuVN chonProToi = proChinhLoc.get(idxProToi);
        NguyenLieuVN chonCarbToi = carbChinhLoc.get(random.nextInt(carbChinhLoc.size()));
        int idxRauToi = (idxRauTrua + 1) % dsRau.length;

        long gCarbToi = tinhGram(macro.carb * 0.25, chonCarbToi.dinhDuongTren100g);
        long gProToi = tinhGram(macro.protein * 0.40, chonProToi.dinhDuongTren100g);

        thucDon.add(new MonAnGoiY("Bữa Tối (Sau tập)", chonCarbToi.ten, gCarbToi, dinhDangQuyDoi(gCarbToi, chonCarbToi)));
        thucDon.add(new MonAnGoiY("Bữa Tối (Sau tập)", chonProToi.ten, gProToi, dinhDangQuyDoi(gProToi, chonProToi)));
        thucDon.add(new MonAnGoiY("Bữa Tối (Sau tập)", dsRau[idxRauToi], 150, "1 tô canh / đĩa rau luộc"));

        return thucDon;
    }

    // 4. Sinh Lộ trình tập luyện (Workout Plan) chuyên biệt cho từng tạng người
    public List<BuoiTapGoiY> taoLichTapLuyen(TangNguoi tangNguoi) {
        List<BuoiTapGoiY> lichTap = new ArrayList<>();
        if (tangNguoi == TangNguoi.ECTOMORPH) {
            lichTap.add(new BuoiTapGoiY("Buổi 1 (Thứ 2)", "Thân Trên (Đẩy - Push)", "Bench Press (Đẩy ngực ngang), Overhead Press, Dips, Đẩy vai tạ đơn", "4 hiệp x 6-10 lần (Nghỉ 90-120s). Không Cardio."));
            lichTap.add(new BuoiTapGoiY("Buổi 2 (Thứ 4)", "Thân Dưới (Chân - Legs)", "Barbell Squat (Gánh tạ), Romanian Deadlift, Đạp đùi (Leg Press), Nhón bắp chân", "4 hiệp x 6-10 lần (Tập nặng tăng tiết Testosterone)."));
            lichTap.add(new BuoiTapGoiY("Buổi 3 (Thứ 6)", "Thân Trên (Kéo - Pull)", "Deadlift, Pull-up (Xà đơn), Barbell Row (Chèo tạ), Cuốn tạ tay trước", "4 hiệp x 8-10 lần (Nghỉ 90s)."));
            lichTap.add(new BuoiTapGoiY("Buổi 4 (Thứ 7)", "Toàn Thân & Cơ Lõi", "Incline Dumbbell Press, Lat Pulldown, Plank, Gập bụng cơ bản", "3 hiệp x 10-12 lần + 10 phút đi bộ giãn cơ."));
        } else if (tangNguoi == TangNguoi.ENDOMORPH) {
            lichTap.add(new BuoiTapGoiY("Buổi 1 (Thứ 2)", "Ngực + Tay Sau + HIIT", "Đẩy ngực tạ đơn, Ép ngực cáp, Đẩy cáp tay sau (Superset liên tục)", "4 hiệp x 12-15 lần (Nghỉ ngắn 45s) + 20 phút chạy bộ HIIT."));
            lichTap.add(new BuoiTapGoiY("Buổi 2 (Thứ 3)", "Lưng Xô + Tay Trước + Cardio", "Kéo xô rộng tay, Chèo cáp ngồi, Cuốn tạ đơn (Cường độ nhanh)", "4 hiệp x 12-15 lần + 25 phút đạp xe kháng lực."));
            lichTap.add(new BuoiTapGoiY("Buổi 3 (Thứ 5)", "Chân + Mông + Bụng", "Goblet Squat, Walking Lunge (Chùng chân), Đá đùi trước, Gập bụng", "4 hiệp x 15 lần (Đốt calo tối đa nhóm cơ lớn)."));
            lichTap.add(new BuoiTapGoiY("Buổi 4 (Thứ 6)", "Vai + Toàn Thân (Circuit)", "Đẩy vai máy, Nâng vai ngang, Burpees, Mountain Climber", "4 vòng liên hoàn + 20 phút đi bộ dốc trên máy."));
            lichTap.add(new BuoiTapGoiY("Buổi 5 (Thứ 7)", "Cardio Đốt Mỡ Chuyên Sâu", "Nhảy dây, Chạy bộ biến tốc hoặc Đạp xe cường độ trung bình - cao", "40-45 phút duy trì nhịp tim vùng đốt mỡ (130-150 bpm)."));
        } else {
            lichTap.add(new BuoiTapGoiY("Buổi 1 (Thứ 2)", "Ngực & Vai Trước (Push)", "Bench Press, Incline Dumbbell Press, Đẩy vai tạ đơn, Bay vai ngang", "4 hiệp x 8-12 lần (Nghỉ 60-75s)."));
            lichTap.add(new BuoiTapGoiY("Buổi 2 (Thứ 3)", "Lưng Xô & Tay Sau (Pull)", "Pull-up / Lat Pulldown, Seated Cable Row, Face Pull, Kéo cáp tay sau", "4 hiệp x 8-12 lần + 15 phút Cardio nhẹ."));
            lichTap.add(new BuoiTapGoiY("Buổi 3 (Thứ 5)", "Chân & Cơ Bụng (Legs)", "Barbell Squat, Leg Press, Móc đùi sau (Leg Curl), Plank & Treo xà nâng chân", "4 hiệp x 10-12 lần."));
            lichTap.add(new BuoiTapGoiY("Buổi 4 (Thứ 7)", "Thân Trên Hoàn Thiện (Upper)", "Đẩy ngực dốc lên, Chèo tạ đơn 1 tay, Cuốn tạ tay trước, Nhún cầu vai", "3-4 hiệp x 10-12 lần + 15 phút chạy bộ."));
        }
        return lichTap;
    }
}