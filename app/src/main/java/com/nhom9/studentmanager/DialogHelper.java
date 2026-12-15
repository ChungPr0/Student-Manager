package com.nhom9.studentmanager;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import java.util.List;

public class DialogHelper {

    public interface OnIndexClickListener {
        void onClick(int index);
    }

    public static <T> ArrayAdapter<T> createSpinnerAdapter(Context context, List<T> items) {
        ArrayAdapter<T> adapter = new ArrayAdapter<>(context, R.layout.item_spinner_selected, items);
        adapter.setDropDownViewResource(R.layout.item_spinner_selected);
        return adapter;
    }

    public static ArrayAdapter<String> createSpinnerAdapter(Context context, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, R.layout.item_spinner_selected, items);
        adapter.setDropDownViewResource(R.layout.item_spinner_selected);
        return adapter;
    }

    public static AlertDialog showFormDialog(
            Context context,
            String title,
            View bodyView,
            String positiveText,
            Runnable onBack
    ) {
        return createAndShow(context, title, bodyView, positiveText, false, onBack);
    }

    public static AlertDialog showListDialog(
            Context context,
            String title,
            List<String> codes,
            List<String> titles,
            List<String> subtitles,
            String emptyMessage,
            String addText,
            Runnable onAdd,
            OnIndexClickListener onEdit,
            OnIndexClickListener onDelete
    ) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View listView = inflater.inflate(R.layout.dialog_category_list, null);
        LinearLayout container = listView.findViewById(R.id.layoutCategoryList);

        AlertDialog dialog = createAndShow(context, title, listView, addText, false, null);

        if (titles.isEmpty()) {
            TextView tvEmpty = new TextView(context);
            tvEmpty.setText(emptyMessage);
            tvEmpty.setTextColor(ContextCompat.getColor(context, R.color.text_gray));
            tvEmpty.setPadding(16, 36, 16, 36);
            tvEmpty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            container.addView(tvEmpty);
        } else {
            for (int i = 0; i < titles.size(); i++) {
                final int index = i;
                View card = inflater.inflate(R.layout.item_category_card, container, false);
                TextView tvCode = card.findViewById(R.id.tvCategoryCode);
                TextView tvTitle = card.findViewById(R.id.tvCategoryTitle);
                TextView tvSub = card.findViewById(R.id.tvCategorySubtitle);
                ImageButton btnEdit = card.findViewById(R.id.btnCategoryEdit);
                ImageButton btnDelete = card.findViewById(R.id.btnCategoryDelete);

                tvCode.setText(codes.get(i));
                tvTitle.setText(titles.get(i));
                String sub = subtitles.get(i);
                if (sub != null && !sub.isEmpty()) {
                    tvSub.setText(sub);
                    tvSub.setVisibility(View.VISIBLE);
                }

                card.setOnClickListener(v -> {
                    dialog.dismiss();
                    onEdit.onClick(index);
                });
                btnEdit.setOnClickListener(v -> {
                    dialog.dismiss();
                    onEdit.onClick(index);
                });
                btnDelete.setOnClickListener(v -> {
                    dialog.dismiss();
                    onDelete.onClick(index);
                });

                container.addView(card);
            }
        }

        Button btnAdd = dialog.findViewById(R.id.btnDialogPositive);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> {
                dialog.dismiss();
                onAdd.run();
            });
        }
        return dialog;
    }

    public static AlertDialog showDeleteDialog(
            Context context,
            String title,
            String message,
            Runnable onConfirm,
            Runnable onBack
    ) {
        TextView tvMessage = new TextView(context);
        tvMessage.setText(message);
        tvMessage.setTextColor(ContextCompat.getColor(context, R.color.text_dark));
        tvMessage.setTextSize(15f);
        tvMessage.setPadding(42, 42, 42, 42);

        AlertDialog dialog = createAndShow(context, title, tvMessage, "Xóa", true, onBack);
        Button btnConfirm = dialog.findViewById(R.id.btnDialogPositive);
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                dialog.dismiss();
                onConfirm.run();
            });
        }
        return dialog;
    }

    private static AlertDialog createAndShow(
            Context context,
            String title,
            View bodyView,
            String positiveText,
            boolean isDanger,
            Runnable onBack
    ) {
        View shell = LayoutInflater.from(context).inflate(R.layout.dialog_base_shell, null);
        LinearLayout header = shell.findViewById(R.id.dialogHeader);
        ImageButton btnBack = shell.findViewById(R.id.btnDialogBack);
        TextView tvTitle = shell.findViewById(R.id.tvDialogTitle);
        FrameLayout body = shell.findViewById(R.id.dialogBody);
        Button btnNegative = shell.findViewById(R.id.btnDialogNegative);
        Button btnPositive = shell.findViewById(R.id.btnDialogPositive);

        tvTitle.setText(title);
        btnPositive.setText(positiveText);
        body.addView(bodyView);

        if (isDanger) {
            header.setBackgroundResource(R.drawable.bg_dialog_header_danger);
            btnPositive.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.red))
            );
        }

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(shell)
                .create();

        View.OnClickListener backListener = v -> {
            dialog.dismiss();
            if (onBack != null) {
                onBack.run();
            }
        };
        btnBack.setOnClickListener(backListener);
        btnNegative.setOnClickListener(backListener);

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }
}
