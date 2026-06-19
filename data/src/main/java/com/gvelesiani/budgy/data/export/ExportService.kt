package com.gvelesiani.budgy.data.export

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.gvelesiani.budgy.data.db.dao.BudgetDao
import com.gvelesiani.budgy.data.db.dao.CategoryDao
import com.gvelesiani.budgy.data.db.dao.SalaryDao
import com.gvelesiani.budgy.data.db.dao.TransactionDao
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val budgetDao: BudgetDao,
    private val salaryDao: SalaryDao
) {
    suspend fun export(): Uri {
        val transactions = transactionDao.getAll().first()
        val categories   = categoryDao.getAll().first()
        val budgets      = budgetDao.getAll().first()
        val salaries     = salaryDao.getAll().first()

        val root = JSONObject().apply {
            put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()))
            put("version", 1)
            put("transactions", JSONArray().also { arr ->
                transactions.forEach { t ->
                    arr.put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("amount", t.amount)
                        put("type", t.type)
                        put("categoryId", t.categoryId)
                        put("date", t.date)
                        put("note", t.note)
                        put("emoji", t.emoji)
                    })
                }
            })
            put("categories", JSONArray().also { arr ->
                categories.forEach { c ->
                    arr.put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("iconName", c.iconName)
                        put("color", c.color)
                    })
                }
            })
            put("budgets", JSONArray().also { arr ->
                budgets.forEach { b ->
                    arr.put(JSONObject().apply {
                        put("id", b.id)
                        put("categoryId", b.categoryId)
                        put("limitAmount", b.limitAmount)
                        put("month", b.month)
                        put("year", b.year)
                    })
                }
            })
            put("salaries", JSONArray().also { arr ->
                salaries.forEach { s ->
                    arr.put(JSONObject().apply {
                        put("id", s.id)
                        put("source", s.source)
                        put("amount", s.amount)
                        put("date", s.date)
                        put("isRecurring", s.isRecurring)
                        s.payDay?.let { put("payDay", it) }
                        put("note", s.note)
                    })
                }
            })
        }

        val exportDir = File(context.cacheDir, "exports").also { it.mkdirs() }
        val fileName = "budgy_backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.json"
        val file = File(exportDir, fileName)
        file.writeText(root.toString(2))

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
