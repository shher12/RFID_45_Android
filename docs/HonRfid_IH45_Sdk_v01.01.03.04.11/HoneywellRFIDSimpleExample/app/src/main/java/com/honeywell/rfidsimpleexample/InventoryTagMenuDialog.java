package com.honeywell.rfidsimpleexample;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;

public class InventoryTagMenuDialog extends Dialog {

    public enum Menu {
        LOCATE,
    }

    public interface OnMenuSelectListener {

        void onMenuSelected(Menu menu, Object value);
    }

    private final Map<Menu, Object> mOldMenus;

    private OnMenuSelectListener mOnMenuSelectListener = new OnMenuSelectListener() {
        @Override
        public void onMenuSelected(Menu menu, Object value) {}
    };

    public InventoryTagMenuDialog(@NonNull Context context, Map<Menu, Object> oldMenus) {
        super(context);
        mOldMenus = oldMenus;
        init();
    }

    public InventoryTagMenuDialog(@NonNull Context context, int themeResId,
                                  Map<Menu, Object> oldMenus) {
        super(context, themeResId);
        mOldMenus = oldMenus;
        init();
    }

    protected InventoryTagMenuDialog(@NonNull Context context, boolean cancelable,
                                     @Nullable OnCancelListener cancelListener,
                                     Map<Menu, Object> oldMenus) {
        super(context, cancelable, cancelListener);
        mOldMenus = oldMenus;
        init();
    }

    private void init() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_inv_tag_menu);

        CheckBox cbLocate = findViewById(R.id.cb_locate);
        cbLocate.setChecked(Boolean.TRUE.equals(
                mOldMenus.getOrDefault(Menu.LOCATE, false)));
        cbLocate.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                mOnMenuSelectListener.onMenuSelected(Menu.LOCATE, isChecked);
                dismiss();
            }
        });
    }

    public void setOnMenuSelectListener(OnMenuSelectListener listener) {
        if (null == listener) {
            listener = new OnMenuSelectListener() {
                @Override
                public void onMenuSelected(Menu menu, Object value) {}
            };
        }
        mOnMenuSelectListener = listener;
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getWindow();
        if (null != window) {
            window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
