package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AssignmentType
import com.example.data.model.DeadlineEntity
import com.example.data.model.DeadlinePriority
import com.example.data.model.DeadlineStatus
import com.example.data.model.ExamEntity
import com.example.data.model.ExamType
import com.example.data.model.JobShiftEntity
import com.example.data.model.ShiftStatus
import com.example.data.model.StudyStatus
import com.example.data.model.TaskEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.IdeaEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

@Database(
    entities = [
        DeadlineEntity::class,
        TaskEntity::class,
        ExamEntity::class,
        JobShiftEntity::class,
        UserProfileEntity::class,
        IdeaEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deadlineDao(): DeadlineDao
    abstract fun taskDao(): TaskDao
    abstract fun examDao(): ExamDao
    abstract fun jobShiftDao(): JobShiftDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun ideaDao(): IdeaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_sync.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).seedSampleData()
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun seedSampleData() {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()

        // Today at 23:59
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 0)
        val todayNight = cal.timeInMillis

        // 2 days from now
        cal.add(Calendar.DAY_OF_YEAR, 2)
        val in2Days = cal.timeInMillis

        // 4 days from now
        cal.add(Calendar.DAY_OF_YEAR, 2)
        val in4Days = cal.timeInMillis

        // 7 days from now
        cal.add(Calendar.DAY_OF_YEAR, 3)
        val in7Days = cal.timeInMillis

        // Sample Profile
        userProfileDao().saveUserProfile(
            UserProfileEntity(
                studentName = "Alex Rivera",
                university = "State Tech University",
                major = "Computer Science & Data",
                termOrSemester = "Fall 2026",
                syncKey = "CAMPUS-7824",
                defaultHourlyRate = 17.50,
                autoSyncEnabled = true,
                lastSyncEpochMs = now
            )
        )

        // Sample Deadlines
        val deadlines = listOf(
            DeadlineEntity(
                id = UUID.randomUUID().toString(),
                title = "Algorithm Dynamic Programming Set 3",
                courseCode = "CS 301",
                courseName = "Design & Analysis of Algorithms",
                dueDateEpochMs = todayNight,
                priority = DeadlinePriority.URGENT.name,
                status = DeadlineStatus.IN_PROGRESS.name,
                type = AssignmentType.PROBLEM_SET.name,
                estimatedHours = 3.5,
                notes = "Questions 4 & 5 on Bellman-Ford and Knapsack memoization. Submit via Gradescope PDF.",
                checklistItems = "Read problem statements\nDraft pseudo-code\nWrite complexity proofs\nCompile LaTeX & submit",
                submissionPlatform = "Gradescope"
            ),
            DeadlineEntity(
                id = UUID.randomUUID().toString(),
                title = "Macroeconomics Policy Term Essay",
                courseCode = "ECON 202",
                courseName = "Intermediate Macroeconomics",
                dueDateEpochMs = in2Days,
                priority = DeadlinePriority.HIGH.name,
                status = DeadlineStatus.PENDING.name,
                type = AssignmentType.ESSAY.name,
                estimatedHours = 5.0,
                notes = "1,500 words on post-2020 interest rate hikes and inflation targeting.",
                checklistItems = "Find 4 academic citations\nDraft outline\nWrite rough draft\nGrammar & bibliography check",
                submissionPlatform = "Canvas"
            ),
            DeadlineEntity(
                id = UUID.randomUUID().toString(),
                title = "Organic Chem Lab Report #4",
                courseCode = "CHEM 210",
                courseName = "Organic Chemistry I",
                dueDateEpochMs = in4Days,
                priority = DeadlinePriority.MEDIUM.name,
                status = DeadlineStatus.PENDING.name,
                type = AssignmentType.LAB_REPORT.name,
                estimatedHours = 2.5,
                notes = "Distillation yield calculations and NMR spectroscopy analysis.",
                checklistItems = "Calculate % yield\nDraw structural diagrams\nAnswer post-lab discussion questions",
                submissionPlatform = "Canvas"
            ),
            DeadlineEntity(
                id = UUID.randomUUID().toString(),
                title = "Distributed Systems Group Project Milestone 1",
                courseCode = "CS 450",
                courseName = "Distributed Systems",
                dueDateEpochMs = in7Days,
                priority = DeadlinePriority.MEDIUM.name,
                status = DeadlineStatus.PENDING.name,
                type = AssignmentType.PROJECT.name,
                estimatedHours = 6.0,
                notes = "Raft Consensus leader election state machine in Go with unit tests.",
                checklistItems = "Leader election RPCs\nHeartbeat ticker loop\nPass 2A test suite",
                submissionPlatform = "GitHub Classroom"
            )
        )
        deadlineDao().insertDeadlines(deadlines)
        val initialTasks = deadlines.map { TaskEntity.fromDeadline(it) }
        taskDao().insertTasks(initialTasks)

        // Sample Exams
        val calExam = Calendar.getInstance()
        calExam.add(Calendar.DAY_OF_YEAR, 3)
        calExam.set(Calendar.HOUR_OF_DAY, 10)
        calExam.set(Calendar.MINUTE, 0)
        val examDate1 = calExam.timeInMillis

        calExam.add(Calendar.DAY_OF_YEAR, 6)
        calExam.set(Calendar.HOUR_OF_DAY, 14)
        calExam.set(Calendar.MINUTE, 30)
        val examDate2 = calExam.timeInMillis

        val exams = listOf(
            ExamEntity(
                id = UUID.randomUUID().toString(),
                courseCode = "CS 301",
                courseName = "Algorithms",
                title = "Midterm Examination #1",
                examType = ExamType.MIDTERM.name,
                examDateEpochMs = examDate1,
                startTimeString = "10:00 AM",
                endTimeString = "12:00 PM",
                durationMinutes = 120,
                location = "Engineering Hall 204",
                seatNumber = "Desk 18B",
                weightagePercent = 30,
                syllabusTopics = "Asymptotic Notation, Divide & Conquer, Master Theorem, Greedy Algorithms, Dynamic Programming",
                studyStatus = StudyStatus.PRACTICE_PROBLEMS.name,
                targetScore = "A",
                notes = "One double-sided handwritten cheat sheet allowed. Bring scientific calculator and student ID."
            ),
            ExamEntity(
                id = UUID.randomUUID().toString(),
                courseCode = "CHEM 210",
                courseName = "Organic Chemistry I",
                title = "Midterm Exam - Reaction Mechanisms",
                examType = ExamType.MIDTERM.name,
                examDateEpochMs = examDate2,
                startTimeString = "02:30 PM",
                endTimeString = "04:30 PM",
                durationMinutes = 120,
                location = "Science Auditorium B",
                seatNumber = "Row F - Seat 14",
                weightagePercent = 25,
                syllabusTopics = "SN1/SN2 mechanisms, E1/E2 eliminations, stereochemistry, chirality & R/S configuration",
                studyStatus = StudyStatus.REVIEWING_NOTES.name,
                targetScore = "A-",
                notes = "Molecular model kit permitted. Scratch paper provided."
            )
        )
        examDao().insertExams(exams)

        // Sample Job Shifts
        val calShift = Calendar.getInstance()
        calShift.set(Calendar.HOUR_OF_DAY, 14)
        calShift.set(Calendar.MINUTE, 0)
        val shiftToday = calShift.timeInMillis

        calShift.add(Calendar.DAY_OF_YEAR, 2)
        calShift.set(Calendar.HOUR_OF_DAY, 9)
        calShift.set(Calendar.MINUTE, 0)
        val shiftIn2Days = calShift.timeInMillis

        calShift.add(Calendar.DAY_OF_YEAR, 3) // day 5
        calShift.set(Calendar.HOUR_OF_DAY, 13)
        calShift.set(Calendar.MINUTE, 30)
        val shiftIn5Days = calShift.timeInMillis

        val shifts = listOf(
            JobShiftEntity(
                id = UUID.randomUUID().toString(),
                workplaceName = "University Science Library",
                roleTitle = "Student Circulation Assistant",
                shiftDateEpochMs = shiftToday,
                startTime = "02:00 PM",
                endTime = "06:00 PM",
                durationHours = 4.0,
                hourlyWage = 17.50,
                unpaidBreakMinutes = 15,
                status = ShiftStatus.SCHEDULED.name,
                location = "Main Library 1st Floor Desk",
                supervisorOrContact = "Mrs. Sarah Jenkins (Ext 4920)",
                notes = "Covering front desk checkouts, reserve books collection, and inventory scanning."
            ),
            JobShiftEntity(
                id = UUID.randomUUID().toString(),
                workplaceName = "Campus STEM Tutoring Center",
                roleTitle = "Peer CS & Math Tutor",
                shiftDateEpochMs = shiftIn2Days,
                startTime = "09:00 AM",
                endTime = "01:00 PM",
                durationHours = 4.0,
                hourlyWage = 19.00,
                unpaidBreakMinutes = 0,
                status = ShiftStatus.SCHEDULED.name,
                location = "Tutoring Suite 110",
                supervisorOrContact = "Dr. Miller",
                notes = "Drop-in tutoring for CS101 and Intro Calculus students."
            ),
            JobShiftEntity(
                id = UUID.randomUUID().toString(),
                workplaceName = "University Science Library",
                roleTitle = "Student Circulation Assistant",
                shiftDateEpochMs = shiftIn5Days,
                startTime = "01:30 PM",
                endTime = "05:30 PM",
                durationHours = 4.0,
                hourlyWage = 17.50,
                unpaidBreakMinutes = 15,
                status = ShiftStatus.SCHEDULED.name,
                location = "Main Library 1st Floor Desk",
                supervisorOrContact = "Mrs. Sarah Jenkins",
                notes = "Weekend opening shift."
            )
        )
        jobShiftDao().insertShifts(shifts)
    }
}
