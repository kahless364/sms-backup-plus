package com.zegoggles.smssync.service

import android.net.Uri
import com.google.common.truth.Truth.assertThat
import com.zegoggles.smssync.contacts.ContactGroupIds
import com.zegoggles.smssync.mail.DataType
import com.zegoggles.smssync.preferences.DataTypePreferences
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** U-070: the window and seed queries (the forward queries are pinned, unedited, by BackupQueryBuilderTest). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class BackupQueryBuilderWindowTest {

    private val wm = 1_700_000_000_000L
    private val builder = BackupQueryBuilder(Mockito.mock(DataTypePreferences::class.java))

    /** The window: W below the watermark (exclusive) up to it (inclusive), drafts excluded, sorted by date, no LIMIT. */
    @Test
    fun windowQuery_selectsWBelowTheWatermark_draftsExcluded_sortedByDate_noLimit() {
        val q = builder.buildSmsWindowQuery(null, wm)
        assertThat(q.uri).isEqualTo(Uri.parse("content://sms"))
        assertThat(q.projection).isNull()
        assertThat(q.selection).isEqualTo("date > ? AND date <= ? AND type <> ?")
        assertThat(q.selectionArgs.toList()).containsExactly((wm - 21_600_000L).toString(), wm.toString(), "3").inOrder()
        assertThat(q.sortOrder).isEqualTo("date")
    }

    /** The window carries exactly the forward query's contact-group clause. */
    @Test
    fun windowQuery_carriesTheForwardQuerysContactGroupClause() {
        val ids = ContactGroupIds().apply { add(1L, 20L) }
        assertThat(builder.buildSmsWindowQuery(ids, wm).selection)
            .isEqualTo("date > ? AND date <= ? AND type <> ?  AND (type = 2 OR person IN (20))")
        assertThat(builder.buildQueryForDataType(DataType.SMS, ids, 5)!!.selection)
            .isEqualTo("date > ? AND type <> ?  AND (type = 2 OR person IN (20))")
    }

    /** The seed query (Skip, upgrade): same bounds, no group clause, the key columns only. */
    @Test
    fun seedQuery_sameBounds_noGroupClause_keyColumnsOnly() {
        val q = builder.buildSmsSeedQuery(wm)
        assertThat(q.projection!!.toList()).containsExactly("date", "address", "body").inOrder()
        assertThat(q.selection).isEqualTo("date > ? AND date <= ? AND type <> ?")
        assertThat(q.selectionArgs.toList()).containsExactly((wm - 21_600_000L).toString(), wm.toString(), "3").inOrder()
        assertThat(q.sortOrder).isEqualTo("date")
    }
}
