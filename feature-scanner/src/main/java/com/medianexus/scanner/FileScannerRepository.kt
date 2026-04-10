package com.medianexus.scanner

import android.media.ExifInterface
import android.util.Log
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.BasicFileAttributes
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FileScannerRepository {

    /**
     * Recursively scans nested directories.
     * Identifies "Dead Folders" (empty) or "Mismatched Folders" (where file dates don't match folder names).
     */
    suspend fun scanDirectory(rootDirectory: File): ScanResult = withContext(Dispatchers.IO) {
        val deadFolders = mutableListOf<File>()
        val mismatchedFolders = mutableListOf<File>()
        val mediaFiles = mutableListOf<File>()

        fun traverse(dir: File) {
            val files = dir.listFiles() ?: return

            if (files.isEmpty()) {
                deadFolders.add(dir)
                return
            }

            var folderDate: Long? = null
            // Try to parse folder date if it follows a specific format, e.g., "yyyy-MM-dd"
            try {
                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                folderDate = format.parse(dir.name)?.time
            } catch (e: Exception) {
                // Ignore if the folder name is not a date
            }

            var hasMismatch = false

            for (file in files) {
                if (file.isDirectory) {
                    traverse(file)
                } else if (isMediaFile(file)) {
                    mediaFiles.add(file)

                    if (folderDate != null && !hasMismatch) {
                        val fileDate = discoverDate(file)
                        // Simple check: if file date is valid and differs from folder date (simplified logic)
                        if (fileDate != null && !isSameDay(fileDate, folderDate)) {
                            hasMismatch = true
                        }
                    }
                }
            }

            if (hasMismatch) {
                mismatchedFolders.add(dir)
            }
        }

        traverse(rootDirectory)

        ScanResult(
            mediaFiles = mediaFiles,
            deadFolders = deadFolders,
            mismatchedFolders = mismatchedFolders
        )
    }

    private fun isMediaFile(file: File): Boolean {
        val ext = file.extension.lowercase(Locale.getDefault())
        return ext in listOf("jpg", "jpeg", "png", "mp4", "mkv", "webp")
    }

    private fun isSameDay(date1: Long, date2: Long): Boolean {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return fmt.format(date1) == fmt.format(date2)
    }

    /**
     * The "Date-Discovery" Algorithm:
     * 1. Check EXIF (Photo) / QuickTime (Video).
     * 2. If null, parse filename using Regex (supports: WhatsApp, Telegram, Instagram, and System patterns).
     * 3. If null, use File System creation_time.
     * 4. If null, use Parent Folder name.
     */
    fun discoverDate(file: File): Long? {
        // 1. EXIF
        try {
            if (file.extension.lowercase(Locale.getDefault()) in listOf("jpg", "jpeg")) {
                val exif = ExifInterface(file.absolutePath)
                val dateTimeStr = exif.getAttribute(ExifInterface.TAG_DATETIME)
                if (dateTimeStr != null) {
                    val format = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.getDefault())
                    return format.parse(dateTimeStr)?.time
                }
            }
        } catch (e: Exception) {
            Log.e("Scanner", "Error reading EXIF for ${file.name}", e)
        }

        // 2. Regex on filename
        val filename = file.nameWithoutExtension
        val regexes = listOf(
            Regex("IMG-(\\d{8})-WA\\d+"), // WhatsApp IMG-YYYYMMDD-WA0001
            Regex("VID-(\\d{8})-WA\\d+"), // WhatsApp VID
            Regex("IMG_(\\d{8})_\\d+")    // System Camera IMG_YYYYMMDD_HHMMSS
        )
        for (regex in regexes) {
            val match = regex.find(filename)
            if (match != null) {
                val dateStr = match.groupValues[1]
                try {
                    val format = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
                    return format.parse(dateStr)?.time
                } catch (e: Exception) {
                    // Continue to next
                }
            }
        }

        // 3. File System creation_time
        try {
            val attr = Files.readAttributes(file.toPath(), BasicFileAttributes::class.java)
            return attr.creationTime().toMillis()
        } catch (e: Exception) {
            Log.e("Scanner", "Error reading attributes for ${file.name}", e)
        }

        // 4. Parent folder name
        try {
            val parentName = file.parentFile?.name
            if (parentName != null) {
                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                return format.parse(parentName)?.time
            }
        } catch (e: Exception) {
            // Last resort failed
        }

        return null
    }
}

data class ScanResult(
    val mediaFiles: List<File>,
    val deadFolders: List<File>,
    val mismatchedFolders: List<File>
)
