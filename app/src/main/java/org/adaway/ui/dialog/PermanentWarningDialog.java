package org.adaway.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import org.adaway.R;
import org.adaway.helper.FirstRunHelper;

/**
 * Dialog to show permanent app warning on first run.
 *
 * @author Bruce BUJON (bruce.bujon(at)gmail(dot)com)
 */
public class PermanentWarningDialog extends DialogFragment {
    private OnWarningAcceptedListener listener;

    /**
     * Interface for warning acceptance callback.
     */
    public interface OnWarningAcceptedListener {
        /**
         * Called when user accepts the permanent warning.
         */
        void onWarningAccepted();
    }

    /**
     * Create a new instance of the dialog.
     *
     * @param listener The listener for warning acceptance.
     * @return The dialog instance.
     */
    public static PermanentWarningDialog newInstance(OnWarningAcceptedListener listener) {
        PermanentWarningDialog dialog = new PermanentWarningDialog();
        dialog.listener = listener;
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(R.string.permanent_app_warning_title)
                .setMessage(R.string.permanent_app_warning_message)
                .setCancelable(false) // Make dialog non-cancelable
                .setPositiveButton(R.string.permanent_app_warning_accept, (dialog, which) -> {
                    // Mark warning as shown
                    FirstRunHelper.markPermanentWarningShown(requireContext());
                    // Notify listener
                    if (listener != null) {
                        listener.onWarningAccepted();
                    }
                });

        return builder.create();
    }
}
