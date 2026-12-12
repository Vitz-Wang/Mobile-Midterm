package vn.edu.studentmanager.models;

import org.junit.Test;
import static org.junit.Assert.*;

public class StudentTest {
    private Student student() {
        Student s = new Student(); s.studentId = "SV001"; s.fullName = "Nguyễn Văn Đạt"; s.className = "CNTT01";
        s.major = "Công nghệ thông tin"; s.gender = "male"; s.status = "studying"; return s;
    }
    @Test public void emptyCriteriaMatchEveryone() { assertTrue(student().matches("", "", "", "", "")); }
    @Test public void keywordsAreAccentInsensitiveAndAllRequired() {
        assertTrue(student().matches("  dat cntt01 ", "", "", "", ""));
        assertFalse(student().matches("dat kinh", "", "", "", ""));
    }
    @Test public void everyFilterMustMatchExactly() {
        assertTrue(student().matches("", "studying", "CNTT01", "Công nghệ thông tin", "male"));
        assertFalse(student().matches("", "", "CNTT0", "", ""));
        assertFalse(student().matches("", "", "", "", "female"));
        assertFalse(student().matches("", "graduated", "", "", ""));
    }
}
