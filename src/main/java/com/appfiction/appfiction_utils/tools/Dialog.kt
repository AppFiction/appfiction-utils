package com.appfiction.appfiction_utils.tools

import android.content.Context
import android.content.DialogInterface
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object Dialog {

    fun show(
        context: Context?,
        title: String?,
        message: String?,
        positiveText: String? = null,
        negativeText: String? = null,
        onPositive: DialogInterface.OnClickListener? = null,
        onNegative: DialogInterface.OnClickListener? = null,
        cancelable: Boolean = true,
        onDismissListener: DialogInterface.OnDismissListener? = null
    ): AlertDialog {
        val dialogBuilder = MaterialAlertDialogBuilder(context!!)
            .setMessage(message)
        dialogBuilder.setCancelable(cancelable)
        if (positiveText != null) {
            dialogBuilder.setPositiveButton(positiveText, onPositive)
        }
        if (negativeText != null) {
            dialogBuilder.setNegativeButton(negativeText, onNegative)
        }
        if (title != null) {
            dialogBuilder.setTitle(title)
        }
        if (onDismissListener != null) {
            dialogBuilder.setOnDismissListener(onDismissListener)
        }
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
        return alertDialog
    }
}