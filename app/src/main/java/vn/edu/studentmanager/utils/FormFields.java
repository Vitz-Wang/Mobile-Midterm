package vn.edu.studentmanager.utils;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import android.text.Editable;
import android.text.TextWatcher;
import java.time.LocalDate;
import java.util.*;

public class FormFields {
    private final Context context;
    private final LinearLayout container;
    private final Map<String, EditText> inputs = new LinkedHashMap<>();
    private final Map<String, String[]> codes = new HashMap<>(), labels = new HashMap<>();
    public FormFields(Context context, LinearLayout container) { this.context = context; this.container = container; }
    public EditText text(String key, String label, String value, int type) {
        EditText input = Ui.field(context, container, label, value, type); input.setId(View.generateViewId()); inputs.put(key, input); watch(key, input); return input;
    }
    public void date(String key, String label, String value) {
        EditText input = text(key, label, value, InputType.TYPE_CLASS_DATETIME);
        input.setFocusable(false); input.setOnClickListener(view -> {
            LocalDate date; try { date = LocalDate.parse(Ui.value(input)); } catch (Exception e) { date = LocalDate.now(); }
            DatePickerDialog dialog = new DatePickerDialog(context, (picker, y, m, d) -> input.setText(LocalDate.of(y, m + 1, d).toString()), date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
            dialog.setButton(android.content.DialogInterface.BUTTON_NEUTRAL, "Xóa ngày", (d, w) -> input.setText("")); dialog.show();
        });
    }
    public void select(String key, String label, String value, String[] values, String[] display) {
        TextInputLayout box = (TextInputLayout) android.view.LayoutInflater.from(context).inflate(vn.edu.studentmanager.R.layout.item_input_select, container, false);
        box.setHint(label);
        MaterialAutoCompleteTextView input = (MaterialAutoCompleteTextView) box.getEditText();
        input.setSimpleItems(display);
        int index = Arrays.asList(values).indexOf(value); input.setText(display[Math.max(0, index)], false);
        container.addView(box); inputs.put(key, input); codes.put(key, values); labels.put(key, display);
    }
    private TextInputLayout layoutOf(EditText input) {
        android.view.ViewParent p = input.getParent();
        while (p != null && !(p instanceof TextInputLayout)) p = p.getParent();
        return (TextInputLayout) p;
    }
    private String check(String key, EditText input) {
        if (!input.isEnabled() || codes.containsKey(key)) return null;
        String raw = input.getText().toString(), value = raw.trim();
        TextInputLayout box = layoutOf(input);
        boolean required = box != null && box.getHint() != null && box.getHint().toString().contains("*");
        if (required && value.isEmpty()) return "Không được để trống.";
        return Validation.fieldError(key, "password".equals(key) ? raw : value);
    }
    private final Set<String> watched = new HashSet<>();
    private void watch(String key, EditText input) {
        if (!watched.add(key)) return;
        TextInputLayout box = layoutOf(input);
        if (box == null) return;
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { if (box.getError() != null || input.hasFocus()) box.setError(check(key, input)); }
        });
        input.setOnFocusChangeListener((v, focused) -> { if (!focused) box.setError(check(key, input)); });
    }
    /** Validates every field, shows inline errors, focuses the first invalid one. Returns true when all are valid. */
    public boolean validate() {
        EditText first = null;
        for (Map.Entry<String, EditText> e : inputs.entrySet()) {
            watch(e.getKey(), e.getValue());
            TextInputLayout box = layoutOf(e.getValue());
            String message = check(e.getKey(), e.getValue());
            if (box != null) box.setError(message);
            if (message != null && first == null) first = e.getValue();
        }
        if (first != null) { first.requestFocus(); return false; }
        return true;
    }
    public Map<String, Object> values() {
        Map<String, Object> result = new LinkedHashMap<>();
        inputs.forEach((key, input) -> {
            String value = Ui.value(input);
            if (codes.containsKey(key)) { int index = Arrays.asList(labels.get(key)).indexOf(value); value = index < 0 ? "" : codes.get(key)[index]; }
            result.put(key, value);
        }); return result;
    }
    public void save(Bundle bundle) { inputs.forEach((key, input) -> bundle.putString("field_" + key, input.getText().toString())); }
    public void restore(Bundle bundle) {
        if (bundle == null) return;
        inputs.forEach((key, input) -> { if (bundle.containsKey("field_" + key)) {
            if (input instanceof AutoCompleteTextView auto) auto.setText(bundle.getString("field_" + key), false);
            else input.setText(bundle.getString("field_" + key));
        }});
    }
    public void enabled(boolean enabled) { inputs.values().forEach(input -> input.setEnabled(enabled)); }
}
