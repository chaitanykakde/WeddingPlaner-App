package com.chaitany.wedplanworld.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.chaitany.wedplanworld.data.entities.ChecklistEntity
import com.chaitany.wedplanworld.data.entities.GuestEntity
import com.chaitany.wedplanworld.data.entities.VenueEntity
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object DataExportHelper {
    
    data class WeddingPlanData(
        val exportDate: String,
        val weddingDate: Long,
        val checklistItems: List<ChecklistEntity>,
        val guests: List<GuestEntity>,
        val venues: List<VenueEntity>,
        val totalBudget: Double,
        val appVersion: String = "1.0"
    )
    
    fun exportToJson(
        context: Context,
        checklistItems: List<ChecklistEntity>,
        guests: List<GuestEntity>,
        venues: List<VenueEntity>,
        weddingDate: Long = 0L,
        totalBudget: Double = 0.0
    ): Intent? {
        return try {
            val exportData = WeddingPlanData(
                exportDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                weddingDate = weddingDate,
                checklistItems = checklistItems,
                guests = guests,
                venues = venues,
                totalBudget = totalBudget
            )
            
            val gson = GsonBuilder().setPrettyPrinting().create()
            val jsonString = gson.toJson(exportData)
            
            val fileName = "WedPlan_Export_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
            val file = File(context.getExternalFilesDir(null), fileName)
            
            FileWriter(file).use { writer ->
                writer.write(jsonString)
            }
            
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            
            Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Wedding Plan Export")
                putExtra(Intent.EXTRA_TEXT, "Your complete wedding plan data exported from WedPlan app.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun exportToCsv(
        context: Context,
        checklistItems: List<ChecklistEntity>,
        guests: List<GuestEntity>
    ): Intent? {
        return try {
            val fileName = "WedPlan_CSV_Export_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.csv"
            val file = File(context.getExternalFilesDir(null), fileName)
            
            FileWriter(file).use { writer ->
                // Export checklist
                writer.append("CHECKLIST ITEMS\n")
                writer.append("Title,Category,Priority,Completed,Created Date\n")
                checklistItems.forEach { item ->
                    writer.append("\"${item.title}\",\"${item.category}\",\"${item.priority}\",${item.isCompleted},\"${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(item.createdAt))}\"\n")
                }
                
                writer.append("\n\nGUEST LIST\n")
                writer.append("Name,Email,Phone,RSVP Status,Category,Plus One\n")
                guests.forEach { guest ->
                    writer.append("\"${guest.name}\",\"${guest.email}\",\"${guest.phone}\",\"${guest.rsvpStatus}\",\"${guest.category}\",${guest.plusOne}\n")
                }
            }
            
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            
            Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Wedding Plan CSV Export")
                putExtra(Intent.EXTRA_TEXT, "Your wedding checklist and guest list exported as CSV.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun importFromJson(jsonString: String): WeddingPlanData? {
        return try {
            val gson = Gson()
            gson.fromJson(jsonString, WeddingPlanData::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun generateWeddingReport(
        checklistItems: List<ChecklistEntity>,
        guests: List<GuestEntity>,
        venues: List<VenueEntity>,
        weddingDate: Long,
        totalBudget: Double
    ): String {
        val completedTasks = checklistItems.count { it.isCompleted }
        val totalTasks = checklistItems.size
        val progressPercentage = if (totalTasks > 0) (completedTasks * 100) / totalTasks else 0
        
        val acceptedGuests = guests.count { it.rsvpStatus == "Accepted" }
        val pendingGuests = guests.count { it.rsvpStatus == "Pending" }
        val declinedGuests = guests.count { it.rsvpStatus == "Declined" }
        
        val countdown = if (weddingDate > 0) {
            WeddingCountdownHelper.calculateCountdown(weddingDate)
        } else null
        
        return buildString {
            appendLine("📋 WEDDING PLANNING REPORT")
            appendLine("==========================================")
            appendLine()
            
            if (weddingDate > 0) {
                appendLine("💒 Wedding Date: ${WeddingCountdownHelper.formatWeddingDate(weddingDate)}")
                countdown?.let {
                    if (!it.isWeddingPassed) {
                        appendLine("⏰ Days Remaining: ${it.days}")
                        appendLine("📅 Planning Phase: ${WeddingCountdownHelper.getWeddingPhase(it.days)}")
                    }
                }
                appendLine()
            }
            
            appendLine("✅ CHECKLIST PROGRESS")
            appendLine("Completed Tasks: $completedTasks / $totalTasks ($progressPercentage%)")
            appendLine("Remaining Tasks: ${totalTasks - completedTasks}")
            appendLine()
            
            appendLine("👥 GUEST SUMMARY")
            appendLine("Total Invited: ${guests.size}")
            appendLine("Accepted: $acceptedGuests")
            appendLine("Pending: $pendingGuests")
            appendLine("Declined: $declinedGuests")
            appendLine()
            
            appendLine("🏛️ VENUES")
            appendLine("Total Venues: ${venues.size}")
            appendLine()
            
            if (totalBudget > 0) {
                appendLine("💰 BUDGET")
                appendLine("Total Budget: $${String.format("%.2f", totalBudget)}")
                appendLine()
            }
            
            appendLine("Generated on: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}")
        }
    }
}
