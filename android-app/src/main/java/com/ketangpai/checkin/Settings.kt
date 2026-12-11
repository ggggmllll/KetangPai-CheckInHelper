package com.ketangpai.checkin

import android.content.Context

/**
 * 应用级行为开关。和主题偏好分开存，
 * 这样切换外观或清空账号都不会把这些设置一并重置。
 */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("checkin_settings", Context.MODE_PRIVATE)

    /**
     * 扫到二维码后是否立刻用已启用账号提交签到。
     * 默认打开：扫码本来就是为了签到，少一次点击。
     */
    var autoSignOnScan: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SIGN_ON_SCAN, true)
        set(value) {
            prefs.edit().putBoolean(KEY_AUTO_SIGN_ON_SCAN, value).apply()
        }

    /**
     * 用户手选的课程学期。为空表示「自动」：按当前日期挑学期。
     * 有些课程挂在旧学年（例如 12 月了还留在 2025-2026 第一学期），
     * 自动选择会漏掉它们，所以要允许手动指定。
     */
    var semester: CourseSemester?
        get() {
            val year = prefs.getString(KEY_SEMESTER_YEAR, null) ?: return null
            val term = prefs.getString(KEY_SEMESTER_TERM, null) ?: return null
            return CourseSemester(year, term, prefs.getString(KEY_SEMESTER_TERM_LABEL, "").orEmpty())
        }
        set(value) {
            prefs.edit().apply {
                if (value == null) {
                    remove(KEY_SEMESTER_YEAR)
                    remove(KEY_SEMESTER_TERM)
                    remove(KEY_SEMESTER_TERM_LABEL)
                } else {
                    putString(KEY_SEMESTER_YEAR, value.year)
                    putString(KEY_SEMESTER_TERM, value.term)
                    putString(KEY_SEMESTER_TERM_LABEL, value.termLabel)
                }
            }.apply()
        }

    private companion object {
        const val KEY_AUTO_SIGN_ON_SCAN = "auto_sign_on_scan"
        const val KEY_SEMESTER_YEAR = "semester_year"
        const val KEY_SEMESTER_TERM = "semester_term"
        const val KEY_SEMESTER_TERM_LABEL = "semester_term_label"
    }
}
