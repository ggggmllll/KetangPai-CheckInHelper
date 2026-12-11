package com.ketangpai.checkin

import java.time.LocalDate

data class CourseSemester(val year: String, val term: String, val termLabel: String = "") {
    val label: String get() = listOf(year, termLabel.ifBlank {
        when (term) { "1" -> "第一学期"; "2" -> "第二学期"; else -> "学期 $term" }
    }).filter(String::isNotBlank).joinToString(" · ")

    /** 学年 + 学期的稳定标识，用于把用户手选的学期存到本机并跨重启恢复。 */
    val key: String get() = "$year|$term"
}

/** 只比较学年和学期，忽略服务端返回的展示文案（`termTxt` 可能为空或带后缀）。 */
internal fun CourseSemester.isSameTerm(other: CourseSemester): Boolean = year == other.year && term == other.term

/** Prefer this academic term; otherwise follow the server's newest-first semester order. */
internal fun selectCourseSemester(semesters: List<CourseSemester>, today: LocalDate = LocalDate.now()): CourseSemester? {
    val startYear = if (today.monthValue >= 8) today.year else today.year - 1
    val year = "$startYear-${startYear + 1}"
    val term = if (today.monthValue in 2..7) "2" else "1"
    return semesters.firstOrNull { it.year == year && it.term == term } ?: semesters.firstOrNull()
}

/**
 * 用户手选的学期优先；该账号没有这个学期（或选择为「自动」）时，
 * 回退到按当前日期选择的学期。
 */
internal fun resolveCourseSemester(
    semesters: List<CourseSemester>,
    preferred: CourseSemester?,
    today: LocalDate = LocalDate.now(),
): CourseSemester? = preferred?.let { choice -> semesters.firstOrNull { it.isSameTerm(choice) } }
    ?: selectCourseSemester(semesters, today)

data class CourseSync(val courses: List<LocalCourse>, val semesterLabel: String)
