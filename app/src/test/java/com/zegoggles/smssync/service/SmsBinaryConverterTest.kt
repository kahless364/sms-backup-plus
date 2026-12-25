package com.zegoggles.smssync.service

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.zegoggles.smssync.contacts.ContactAccessor
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.AuthPreferences
import com.zegoggles.smssync.preferences.Preferences
import com.zegoggles.smssync.preferences.SmsBackupWindow
import com.zegoggles.smssync.service.SmsFixture.D
import com.zegoggles.smssync.service.SmsFixture.INBOX
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * U-085 (rulings 103 and 124): the app's converter on a real binary cell, read through the platform's own
 * SQLiteCursor. The entry stored after an upload is made from the converted row and must be the one the
 * look-back makes from the phone's row, or the SMS is uploaded again by every backup. The database is
 * Robolectric's; no phone and no vendor's SMS provider is involved.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SmsBinaryConverterTest {

    private fun assertBinaryConverted(column: String) {
        @Suppress("DEPRECATION")
        val context: Context = RuntimeEnvironment.application
        AuthPreferences(context).setImapUser(SmsFixture.OWNER)
        val engine = WorkerEngineFactory(context, Preferences(context), AuthPreferences(context))
        val converter = engine.createMessageConverter(engine.createPersonLookup(), ContactAccessor())
        SQLiteDatabase.create(null).use { db ->
            db.execSQL("CREATE TABLE sms (_id INTEGER, thread_id INTEGER, address TEXT, date INTEGER, read INTEGER, status INTEGER, type INTEGER, body TEXT)")
            db.insertOrThrow("sms", null, ContentValues().apply {
                put("_id", 1); put("thread_id", 1); put("address", "+15550100001"); put("date", D)
                put("read", 1); put("status", -1); put("type", INBOX); put("body", "hello")
                put(column, byteArrayOf(1, 2, 3))
            })
            db.query("sms", null, null, null, null, null, null).use { row ->
                assertThat(row.moveToFirst()).isTrue()
                assertThat(row.getType(row.getColumnIndexOrThrow(column))).isEqualTo(Cursor.FIELD_TYPE_BLOB)
                val converted = converter.convertMessages(row, DataType.SMS).mapList
                assertWithMessage("converted rows").that(converted).hasSize(1)
                assertWithMessage("the converted $column").that(converted.single()[column]).isEqualTo("[BLOB]")
                assertWithMessage("entry of the converted row").that(SmsBackupWindow.entryOf(converted.single()))
                    .isEqualTo(SmsBackupWindow.entryOf(row))
            }
        }
    }

    @Test
    fun converter_realBinaryBody() = assertBinaryConverted("body")

    @Test
    fun converter_realBinaryAddress() = assertBinaryConverted("address")
}
