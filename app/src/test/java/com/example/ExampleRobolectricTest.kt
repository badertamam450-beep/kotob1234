package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BookRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("نفحات من سورة الإخلاص وآية الكرسي", appName)
  }

  @Test
  fun `verify both books exist with full pages`() {
    val books = BookRepository.getAllBooks()
    assertEquals(2, books.size)

    val ikhlas = BookRepository.getBookById("ikhlas")
    assertNotNull(ikhlas)
    assertEquals(5, ikhlas?.pages?.size)

    val kursi = BookRepository.getBookById("kursi")
    assertNotNull(kursi)
    assertEquals(9, kursi?.pages?.size)
  }
}
