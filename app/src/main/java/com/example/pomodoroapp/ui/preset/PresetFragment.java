package com.example.pomodoroapp.ui.preset;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pomodoroapp.R;
import com.example.pomodoroapp.data.database.AppDatabase;
import com.example.pomodoroapp.data.database.entity.Preset;
import com.example.pomodoroapp.ui.main.MainActivity;
import com.example.pomodoroapp.utils.TimeUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PresetFragment extends Fragment {

    private RecyclerView rvPresets;
    private Button btnAddPreset;
    private AppDatabase database;
    private int currentUserId;
    private PresetListAdapter adapter;
    private List<Preset> presetList = new ArrayList<>();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_preset, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvPresets = view.findViewById(R.id.rv_presets);
        btnAddPreset = view.findViewById(R.id.btn_add_preset);

        rvPresets.setLayoutManager(new LinearLayoutManager(getContext()));

        SharedPreferences prefs = getActivity().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);
        database = AppDatabase.getInstance(getContext());

        loadPresets();

        btnAddPreset.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void loadPresets() {
        executorService.execute(() -> {
            try {
                List<Preset> presets = database.presetDao().getPresetsByUserId(currentUserId);
                mainHandler.post(() -> {
                    presetList.clear();
                    if (presets != null) {
                        presetList.addAll(presets);
                    }
                    if (adapter == null) {
                        adapter = new PresetListAdapter(presetList);
                        rvPresets.setAdapter(adapter);
                    } else {
                        adapter.notifyDataSetChanged();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void showAddEditDialog(Preset presetToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_preset, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.et_preset_name);
        EditText etStudyHour = dialogView.findViewById(R.id.et_study_hour);
        EditText etStudyMinute = dialogView.findViewById(R.id.et_study_minute);
        EditText etStudySecond = dialogView.findViewById(R.id.et_study_second);
        EditText etBreakHour = dialogView.findViewById(R.id.et_break_hour);
        EditText etBreakMinute = dialogView.findViewById(R.id.et_break_minute);
        EditText etBreakSecond = dialogView.findViewById(R.id.et_break_second);
        Spinner spCategory = dialogView.findViewById(R.id.sp_category);
        Switch swVibrate = dialogView.findViewById(R.id.sw_vibrate);
        Button btnSave = dialogView.findViewById(R.id.btn_save);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);

        TextView tvTitle = dialogView.findViewById(R.id.tv_dialog_title);

        if (presetToEdit != null) {
            tvTitle.setText("Edit Preset");
            etName.setText(presetToEdit.getName());

            long studySec = presetToEdit.getStudySeconds();
            etStudyHour.setText(String.format(Locale.getDefault(), "%02d", studySec / 3600));
            etStudyMinute.setText(String.format(Locale.getDefault(), "%02d", (studySec % 3600) / 60));
            etStudySecond.setText(String.format(Locale.getDefault(), "%02d", studySec % 60));

            long breakSec = presetToEdit.getBreakSeconds();
            etBreakHour.setText(String.format(Locale.getDefault(), "%02d", breakSec / 3600));
            etBreakMinute.setText(String.format(Locale.getDefault(), "%02d", (breakSec % 3600) / 60));
            etBreakSecond.setText(String.format(Locale.getDefault(), "%02d", breakSec % 60));

            String[] categories = {"Study", "Work", "Exam", "Custom"};
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(presetToEdit.getCategory())) {
                    spCategory.setSelection(i);
                    break;
                }
            }

            swVibrate.setChecked(presetToEdit.isVibrate());
        } else {
            tvTitle.setText("Tambah Preset Baru");
            etStudyHour.setText("00");
            etStudyMinute.setText("00");
            etStudySecond.setText("00");
            etBreakHour.setText("00");
            etBreakMinute.setText("00");
            etBreakSecond.setText("00");
            swVibrate.setChecked(true);
        }

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Nama preset tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            int studyHour = Integer.parseInt(etStudyHour.getText().toString());
            int studyMinute = Integer.parseInt(etStudyMinute.getText().toString());
            int studySecond = Integer.parseInt(etStudySecond.getText().toString());
            int studyTotalSeconds = studyHour * 3600 + studyMinute * 60 + studySecond;

            int breakHour = Integer.parseInt(etBreakHour.getText().toString());
            int breakMinute = Integer.parseInt(etBreakMinute.getText().toString());
            int breakSecond = Integer.parseInt(etBreakSecond.getText().toString());
            int breakTotalSeconds = breakHour * 3600 + breakMinute * 60 + breakSecond;

            if (studyTotalSeconds == 0) {
                Toast.makeText(getContext(), "Durasi belajar tidak boleh 0", Toast.LENGTH_SHORT).show();
                return;
            }

            String category = spCategory.getSelectedItem().toString();
            boolean vibrate = swVibrate.isChecked();

            dialog.dismiss();

            executorService.execute(() -> {
                try {
                    if (presetToEdit != null) {
                        presetToEdit.setName(name);
                        presetToEdit.setStudySeconds(studyTotalSeconds);
                        presetToEdit.setBreakSeconds(breakTotalSeconds);
                        presetToEdit.setCategory(category);
                        presetToEdit.setVibrate(vibrate);
                        database.presetDao().update(presetToEdit);
                        mainHandler.post(() -> {
                            Toast.makeText(getContext(), "Preset berhasil diupdate", Toast.LENGTH_SHORT).show();
                            loadPresets();
                        });
                    } else {
                        int maxOrder = database.presetDao().getMaxOrderIndex(currentUserId);
                        Preset newPreset = new Preset(
                                currentUserId, name, studyTotalSeconds, breakTotalSeconds,
                                category, "default", vibrate, maxOrder + 1
                        );
                        database.presetDao().insert(newPreset);
                        mainHandler.post(() -> {
                            Toast.makeText(getContext(), "Preset berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                            loadPresets();
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    mainHandler.post(() -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDeleteConfirmDialog(Preset preset) {
        new AlertDialog.Builder(getContext())
                .setTitle("Hapus Preset")
                .setMessage("Apakah Anda yakin ingin menghapus preset \"" + preset.getName() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    executorService.execute(() -> {
                        try {
                            database.presetDao().delete(preset);
                            mainHandler.post(() -> {
                                Toast.makeText(getContext(), "Preset dihapus", Toast.LENGTH_SHORT).show();
                                loadPresets();
                            });
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void applyPresetToTimer(Preset preset) {
        // Simpan preset ke SharedPreferences biar bisa dibaca di TimerFragment
        SharedPreferences prefs = getActivity().getSharedPreferences("timer_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong("study_duration", preset.getStudySeconds() * 1000L);
        editor.putLong("break_duration", preset.getBreakSeconds() * 1000L);
        editor.apply();

        // Pindah ke tab Timer (index 0)
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).switchToTimerTab();
        }

        Toast.makeText(getContext(), "Preset " + preset.getName() + " diterapkan ke timer", Toast.LENGTH_SHORT).show();
    }

    class PresetListAdapter extends RecyclerView.Adapter<PresetListAdapter.ViewHolder> {
        private List<Preset> presets;

        PresetListAdapter(List<Preset> presets) {
            this.presets = presets;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_preset, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Preset preset = presets.get(position);
            holder.tvName.setText(preset.getName());
            holder.tvDuration.setText(
                    "Belajar: " + TimeUtils.secondsToHms(preset.getStudySeconds()) +
                            " | Istirahat: " + TimeUtils.secondsToHms(preset.getBreakSeconds())
            );
            holder.tvCategory.setText(preset.getCategory());

            holder.btnSetTimer.setOnClickListener(v -> applyPresetToTimer(preset));
            holder.btnEdit.setOnClickListener(v -> showAddEditDialog(preset));
            holder.btnDelete.setOnClickListener(v -> showDeleteConfirmDialog(preset));
        }

        @Override
        public int getItemCount() {
            return presets.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvDuration, tvCategory;
            Button btnSetTimer, btnEdit, btnDelete;

            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_preset_name);
                tvDuration = itemView.findViewById(R.id.tv_preset_duration);
                tvCategory = itemView.findViewById(R.id.tv_preset_category);
                btnSetTimer = itemView.findViewById(R.id.btn_set_timer);
                btnEdit = itemView.findViewById(R.id.btn_edit);
                btnDelete = itemView.findViewById(R.id.btn_delete);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}