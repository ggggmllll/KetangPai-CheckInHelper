package com.ketangpai.checkin.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ketangpai.checkin.CourseSemester
import com.ketangpai.checkin.isSameTerm
import com.ketangpai.checkin.iosColors

/**
 * 课程学期选择。学期列表由调用方按需从课堂派读取，这里只负责展示与挑选。
 * 「自动」= 按当前日期挑学期（8 月至次年 1 月为第一学期，2 至 7 月为第二学期）。
 */
@Composable
internal fun SemesterSheet(
    current: CourseSemester?,
    options: List<CourseSemester>,
    loading: Boolean,
    error: String,
    onSelect: (CourseSemester?) -> Unit,
    onDismiss: () -> Unit,
) {
    IosSheet(title = "课程学期", onDismiss = onDismiss, confirmText = "完成", onConfirm = onDismiss) {
        if (loading) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = iosColors.secondaryLabel)
                Spacer(Modifier.width(10.dp))
                Text("正在读取课堂派学期…", fontSize = 15.sp, color = iosColors.secondaryLabel)
            }
        }
        if (error.isNotBlank()) {
            Text(
                error,
                Modifier.padding(vertical = 8.dp),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = iosColors.red,
            )
        }
        SemesterChoice("自动（按当前日期）", current == null) { onSelect(null) }
        options.forEach { option ->
            SemesterChoice(option.label, current?.isSameTerm(option) == true) { onSelect(option) }
        }
        if (!loading && options.isEmpty() && error.isBlank()) {
            Text(
                "还没读到学期列表，稍后再试或先刷新一次。",
                Modifier.padding(vertical = 8.dp),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = iosColors.secondaryLabel,
            )
        }
        Text(
            "切换后会按所选学期重新同步各账号的课程，每门课的启用状态保留；所选学期只保存在本机。",
            Modifier.padding(top = 14.dp, bottom = 6.dp),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = iosColors.tertiaryLabel,
        )
    }
}

@Composable
private fun SemesterChoice(text: String, selected: Boolean, onClick: () -> Unit) {
    IosRow(
        title = text,
        titleColor = if (selected) iosColors.blue else iosColors.label,
        trailing = { if (selected) Icon(Icons.Default.Check, null, tint = iosColors.blue, modifier = Modifier.size(18.dp)) },
        onClick = onClick,
    )
}
