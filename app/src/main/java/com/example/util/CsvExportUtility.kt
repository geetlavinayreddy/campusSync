package com.example.util

import com.example.data.model.DeadlineEntity
import com.example.data.model.JobShiftEntity
import java.lang.StringBuilder

object CsvExportUtility {
    fun generateDeadlinesCsv(deadlines: List<DeadlineEntity>): String {
        val sb = StringBuilder()
        sb.append("Title,Course,Notes,Due Date (Epoch),Status,Type\n")
        deadlines.forEach {
            sb.append("${it.title.replace(",", " ")},${it.courseCode.replace(",", " ")},${it.notes.replace(",", " ")},${it.dueDateEpochMs},${it.status},${it.type}\n")
        }
        return sb.toString()
    }

    fun generateShiftsCsv(shifts: List<JobShiftEntity>): String {
        val sb = StringBuilder()
        sb.append("Workplace,Shift Date (Epoch),Start Time,End Time,Hourly Wage,Status\n")
        shifts.forEach {
            sb.append("${it.workplaceName.replace(",", " ")},${it.shiftDateEpochMs},${it.startTime},${it.endTime},${it.hourlyWage},${it.status}\n")
        }
        return sb.toString()
    }
}
