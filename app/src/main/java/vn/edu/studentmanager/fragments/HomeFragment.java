package vn.edu.studentmanager.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.google.firebase.firestore.ListenerRegistration;
import vn.edu.studentmanager.R;
import vn.edu.studentmanager.activities.*;
import vn.edu.studentmanager.adapters.RecordAdapter;
import vn.edu.studentmanager.databinding.*;
import vn.edu.studentmanager.models.*;
import vn.edu.studentmanager.repositories.*;
import vn.edu.studentmanager.utils.Ui;
import java.util.*;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private ListenerRegistration students, users;
    @Override public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle state) {
        binding = FragmentHomeBinding.inflate(inflater, parent, false);
        UserProfile p = SessionRepository.profile;
        binding.greeting.setText(p == null ? "Xin chào" : "Xin chào, " + p.fullName);
        binding.role.setText(p == null ? "" : p.roleLabel());
        Ui.avatar(binding.avatar, p == null ? "" : p.avatarBase64);

        boolean canManage = SessionRepository.canManage();
        boolean isAdmin = SessionRepository.isAdmin();
        binding.addStudent.setVisibility(canManage ? View.VISIBLE : View.GONE);
        binding.transfer.setVisibility(canManage ? View.VISIBLE : View.GONE);
        binding.openStudents.setOnClickListener(v -> ((MainActivity) requireActivity()).showStudents());
        binding.addStudent.setOnClickListener(v -> startActivity(new Intent(requireContext(), StudentEditorActivity.class)));
        binding.transfer.setOnClickListener(v -> startActivity(new Intent(requireContext(), TransferActivity.class)));
        binding.quickSecondaryLabel.setText(isAdmin ? "Tài khoản" : "Cá nhân");
        binding.quickSecondary.setOnClickListener(v -> ((MainActivity) requireActivity()).showTab(isAdmin ? R.id.nav_users : R.id.nav_profile));
        binding.refresh.setOnClickListener(v -> load());
        return binding.getRoot();
    }
    @Override public void onStart() { super.onStart(); load(); }
    private void load() {
        if (students != null) students.remove(); if (users != null) users.remove();
        Repository repo = new Repository();
        boolean isAdmin = SessionRepository.isAdmin();
        binding.secondLabel.setText(isAdmin ? "Tổng tài khoản" : "Tốt nghiệp");
        students = repo.students((rows, e) -> {
            if (binding == null) return;
            if (e != null) { binding.state.setText(Ui.error(e)); binding.state.setVisibility(View.VISIBLE); return; }
            long studying = rows.stream().filter(s -> "studying".equals(s.status)).count();
            long graduated = rows.stream().filter(s -> "graduated".equals(s.status)).count();
            binding.studentCount.setText(String.valueOf(rows.size()));
            binding.studyingCount.setText(String.valueOf(studying));
            if (!isAdmin) binding.userCount.setText(String.valueOf(graduated));

            binding.recent.removeAllViews();
            List<Student> recent = new ArrayList<>(rows);
            recent.sort(Comparator.comparingLong((Student s) -> s.createdAt == null ? 0 : s.createdAt.getSeconds()).reversed());
            for (Student s : recent.subList(0, Math.min(3, recent.size()))) {
                ItemRecordBinding row = ItemRecordBinding.inflate(getLayoutInflater(), binding.recent, false);
                row.initial.setText(RecordAdapter.initials(s.fullName)); row.title.setText(s.fullName);
                row.subtitle.setText("MSSV: " + s.studentId + " · Lớp " + s.className + "\nChuyên ngành: " + s.major);
                row.status.setText(s.statusLabel());
                row.status.setTextColor(requireContext().getColor("paused".equals(s.status) ? R.color.warning_ink : "studying".equals(s.status) ? R.color.success : R.color.purple));
                row.getRoot().setOnClickListener(v -> startActivity(new Intent(requireContext(), StudentDetailActivity.class).putExtra("studentId", s.studentId)));
                binding.recent.addView(row.getRoot());
            }
            if (rows.isEmpty()) {
                binding.state.setText("Chưa có hồ sơ sinh viên.");
                binding.state.setVisibility(View.VISIBLE);
            } else {
                binding.state.setVisibility(View.GONE);
            }
        });
        repo.certificateCount().addOnSuccessListener(count -> {
            if (binding != null) binding.certificateCount.setText(String.valueOf(count));
        }).addOnFailureListener(e -> {
            if (binding != null) binding.certificateCount.setText("—");
        });
        if (isAdmin) {
            users = repo.users((rows, e) -> {
                if (binding != null) binding.userCount.setText(e == null ? String.valueOf(rows.size()) : "—");
            });
        }
    }
    @Override public void onStop() { if (students != null) students.remove(); if (users != null) users.remove(); students = users = null; super.onStop(); }
    @Override public void onDestroyView() { binding = null; super.onDestroyView(); }
}
