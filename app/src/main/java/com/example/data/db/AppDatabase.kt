package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.Exam
import com.example.data.model.ExamSubject
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.data.model.StudentExamMark
import com.example.data.model.StudentExamSummary
import com.example.data.model.StudentSubjectMark
import com.example.data.model.Subject
import com.example.data.model.TeacherSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SchoolClass::class,
        Student::class,
        Subject::class,
        Exam::class,
        ExamSubject::class,
        StudentSubjectMark::class,
        StudentExamSummary::class,
        StudentExamMark::class,
        TeacherSettings::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ghss_ugali_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.schoolDao()?.insertSubjects(Subject.DEFAULT_SUBJECTS)
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
