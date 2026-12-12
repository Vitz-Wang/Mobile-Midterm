package vn.edu.studentmanager.utils;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class Validation {
    public static final String[] STUDENT_FIELDS = {"studentId", "fullName", "birthDate", "gender", "email", "phone", "address", "className", "major", "enrollmentDate", "status"};
    public static final String[] CERTIFICATE_FIELDS = {"certificateId", "name", "issuer", "issueDate", "expirationDate", "description"};
    private Validation() {}
    public static String normalized(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }
    /** Per-field rule for inline form errors. Returns a message, or null when valid (empty optional values are valid). */
    public static String fieldError(String key, String raw) {
        String v = raw == null ? "" : raw.trim();
        if (v.isEmpty()) return null;
        switch (key) {
            case "studentId": case "certificateId":
                return v.matches("[A-Za-z0-9_-]{1,40}") ? null : "Mã chỉ gồm chữ không dấu, số, gạch ngang hoặc gạch dưới (tối đa 40 ký tự).";
            case "fullName":
                if (v.length() < 2) return "Họ tên cần ít nhất 2 ký tự.";
                if (v.length() > 120) return "Họ tên tối đa 120 ký tự.";
                return v.matches("\\p{L}[\\p{L} .'-]*") ? null : "Họ tên chỉ gồm chữ cái và khoảng trắng.";
            case "email":
                if (v.length() > 160) return "Email tối đa 160 ký tự.";
                return v.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}") ? null : "Email không hợp lệ (ví dụ: ten@truong.edu.vn).";
            case "phone": {
                if (!v.matches("\\+?[0-9 ()-]{7,20}")) return "Số điện thoại chỉ gồm số, khoảng trắng, + ( ) -.";
                int digits = v.replaceAll("\\D", "").length();
                return digits >= 9 && digits <= 15 ? null : "Số điện thoại cần từ 9 đến 15 chữ số.";
            }
            case "age":
                try { int age = Integer.parseInt(v); return age >= 16 && age <= 100 ? null : "Tuổi phải từ 16 đến 100."; }
                catch (NumberFormatException e) { return "Tuổi phải là số nguyên."; }
            case "password":
                if (raw.length() < 12) return "Mật khẩu cần ít nhất 12 ký tự.";
                if (raw.length() > 128) return "Mật khẩu tối đa 128 ký tự.";
                if (raw.chars().anyMatch(Character::isWhitespace)) return "Mật khẩu không chứa khoảng trắng.";
                if (!raw.matches(".*\\p{L}.*") || !raw.matches(".*\\d.*")) return "Mật khẩu cần có cả chữ và số.";
                return null;
            case "className": return v.length() <= 60 ? null : "Lớp tối đa 60 ký tự.";
            case "major": return v.length() <= 120 ? null : "Ngành học tối đa 120 ký tự.";
            case "name": case "issuer": return v.length() <= 160 ? null : "Nội dung tối đa 160 ký tự.";
            case "address": return v.length() <= 300 ? null : "Địa chỉ tối đa 300 ký tự.";
            case "description": return v.length() <= 1000 ? null : "Mô tả tối đa 1000 ký tự.";
            case "birthDate": case "enrollmentDate": case "issueDate": case "expirationDate": {
                LocalDate d;
                try {
                    if (!v.matches("\\d{4}-\\d{2}-\\d{2}")) throw new DateTimeParseException("", v, 0);
                    d = LocalDate.parse(v);
                } catch (DateTimeParseException e) { return "Ngày phải hợp lệ, dạng yyyy-MM-dd."; }
                if (d.getYear() < 1900 || d.getYear() > 2200) return "Năm phải trong khoảng 1900–2200.";
                if (key.equals("birthDate") && d.isAfter(LocalDate.now())) return "Ngày sinh không được ở tương lai.";
                return null;
            }
            default: return null;
        }
    }
    public static String validate(Map<String, ?> row, boolean certificates) {
        try {
            if (certificates) {
                id(row, "certificateId"); required(row, "name", 160); required(row, "issuer", 160);
                LocalDate issue = date(row, "issueDate", false), expiry = date(row, "expirationDate", true);
                if (expiry != null && expiry.isBefore(issue)) return "Ngày hết hạn phải từ ngày cấp trở đi.";
                optional(row, "description", 1000);
            } else {
                id(row, "studentId"); required(row, "fullName", 120); required(row, "className", 60); required(row, "major", 120);
                String email = required(row, "email", 160);
                if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) return "Email không hợp lệ.";
                String phone = optional(row, "phone", 20);
                if (!phone.isEmpty() && !phone.matches("\\+?[0-9 ()-]{7,20}")) return "Số điện thoại không hợp lệ.";
                optional(row, "address", 300);
                LocalDate birth = date(row, "birthDate", false), enrollment = date(row, "enrollmentDate", false);
                if (birth.isAfter(LocalDate.now())) return "Ngày sinh không được ở tương lai.";
                if (enrollment.isBefore(birth)) return "Ngày nhập học phải sau ngày sinh.";
                if (!List.of("male", "female", "other").contains(row.get("gender"))) return "Giới tính phải là male, female hoặc other.";
                if (!List.of("studying", "graduated", "paused").contains(row.get("status"))) return "Trạng thái phải là studying, graduated hoặc paused.";
            }
            return null;
        } catch (IllegalArgumentException ex) { return ex.getMessage(); }
    }
    private static void id(Map<String, ?> row, String key) {
        if (!required(row, key, 40).matches("[A-Za-z0-9_-]{1,40}")) throw new IllegalArgumentException("Mã chỉ gồm chữ, số, gạch ngang hoặc gạch dưới.");
    }
    private static String required(Map<String, ?> row, String key, int max) {
        String s = optional(row, key, max);
        if (s.isBlank()) throw new IllegalArgumentException("Thiếu trường " + key + ".");
        return s;
    }
    private static String optional(Map<String, ?> row, String key, int max) {
        Object raw = row.get(key);
        String s = raw == null ? "" : raw.toString().trim();
        if (s.length() > max) throw new IllegalArgumentException(key + " vượt quá " + max + " ký tự.");
        return s;
    }
    private static LocalDate date(Map<String, ?> row, String key, boolean optional) {
        String s = optional(row, key, 10);
        if (s.isEmpty() && optional) return null;
        try {
            if (!s.matches("\\d{4}-\\d{2}-\\d{2}")) throw new DateTimeParseException("", s, 0);
            LocalDate d = LocalDate.parse(s);
            if (d.getYear() < 1900 || d.getYear() > 2200) throw new DateTimeParseException("", s, 0);
            return d;
        } catch (DateTimeParseException e) { throw new IllegalArgumentException(key + " phải là ngày hợp lệ dạng yyyy-MM-dd."); }
    }
}
