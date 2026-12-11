package com.ketangpai.checkin

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseSemesterTest {
    private val autumn = CourseSemester("2026-2027", "1", "第一学期")
    private val spring = CourseSemester("2025-2026", "2", "第二学期")
    private val previousAutumn = CourseSemester("2025-2026", "1")

    @Test fun currentTermWinsEvenWhenNewerOrOlderCoursesExist() {
        assertEquals(autumn, selectCourseSemester(listOf(CourseSemester("2027-2028", "1"), spring, autumn), LocalDate.of(2026, 10, 15)))
    }

    @Test fun januaryStillBelongsToPreviousYearsFirstTerm() {
        assertEquals(previousAutumn, selectCourseSemester(listOf(autumn, spring, previousAutumn), LocalDate.of(2026, 1, 31)))
    }

    @Test fun februaryStartsSecondTermAndAugustStartsNewAcademicYear() {
        val semesters = listOf(autumn, spring, previousAutumn)
        assertEquals(spring, selectCourseSemester(semesters, LocalDate.of(2026, 2, 1)))
        assertEquals(spring, selectCourseSemester(semesters, LocalDate.of(2026, 7, 31)))
        assertEquals(autumn, selectCourseSemester(semesters, LocalDate.of(2026, 8, 1)))
    }

    @Test fun unavailableCurrentTermUsesServersLatestSemester() {
        assertEquals(spring, selectCourseSemester(listOf(spring, previousAutumn), LocalDate.of(2026, 10, 15)))
        assertNull(selectCourseSemester(emptyList(), LocalDate.of(2026, 10, 15)))
    }

    @Test fun labelsUseServersTermTextOrReadableFallback() {
        assertEquals("2026-2027 · 第一学期", autumn.label)
        assertEquals("2025-2026 · 第一学期", previousAutumn.label)
        assertEquals("2025-2026 · 暑期学期", CourseSemester("2025-2026", "3", "暑期学期").label)
    }

    @Test fun manualChoiceOverridesTheDateBasedTerm() {
        val semesters = listOf(autumn, previousAutumn)
        // 12 月自动会选 2026-2027 第一学期，但课程还挂在 2025-2026，用户可以手动切过去。
        assertEquals(previousAutumn, resolveCourseSemester(semesters, previousAutumn, LocalDate.of(2026, 12, 11)))
        assertEquals(autumn, resolveCourseSemester(semesters, null, LocalDate.of(2026, 12, 11)))
    }

    @Test fun manualChoiceFallsBackWhenTheAccountLacksThatTerm() {
        // 该账号没有所选学期时退回按日期选择，而不是给一个空课程列表。
        assertEquals(autumn, resolveCourseSemester(listOf(autumn), CourseSemester("2024-2025", "1"), LocalDate.of(2026, 12, 11)))
        assertNull(resolveCourseSemester(emptyList(), previousAutumn, LocalDate.of(2026, 12, 11)))
    }

    @Test fun storedPreferenceMatchesOnTermNotOnServerLabel() {
        // 存本机时不依赖 termTxt，重启后服务端换了文案也照样能对上。
        assertEquals("2025-2026|1", previousAutumn.key)
        assertTrue(CourseSemester("2025-2026", "1", "第一学期").isSameTerm(previousAutumn))
        assertFalse(CourseSemester("2025-2026", "2").isSameTerm(previousAutumn))
        assertFalse(CourseSemester("2026-2027", "1").isSameTerm(previousAutumn))
    }
}
