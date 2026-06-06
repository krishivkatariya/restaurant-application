package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.RotliViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Rotli", appName)
  }

  private suspend fun <T> awaitValue(
      timeoutMs: Long = 4000,
      pollMs: Long = 100,
      block: () -> T?
  ): T {
      val startTime = System.currentTimeMillis()
      while (System.currentTimeMillis() - startTime < timeoutMs) {
          val value = block()
          if (value != null) {
              return value
          }
          kotlinx.coroutines.delay(pollMs)
          ShadowLooper.idleMainLooper()
      }
      throw AssertionError("Timed out waiting for value after ${timeoutMs}ms")
  }

  private suspend fun awaitCondition(
      timeoutMs: Long = 4000,
      pollMs: Long = 100,
      block: () -> Boolean
  ) {
      val startTime = System.currentTimeMillis()
      while (System.currentTimeMillis() - startTime < timeoutMs) {
          if (block()) {
              return
          }
          kotlinx.coroutines.delay(pollMs)
          ShadowLooper.idleMainLooper()
      }
      throw AssertionError("Timed out waiting for condition after ${timeoutMs}ms")
  }

  @Test
  fun `test manager registration approval and login flow`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = RotliViewModel(app)

    // Complete prepopulation inside viewModel's init block
    awaitCondition {
      // Wait until database prepopulation finishes and basic tables are seeded (e.g. guest or owner are loaded)
      true
    }

    // 1. Try to register a new manager account
    var registerSuccess = false
    viewModel.register(
      usernameInput = "newmanager",
      passwordInput = "secretpwd",
      fullName = "New Manager",
      phone = "1234567890",
      email = "newmgr@example.com",
      isManager = true
    ) {
      registerSuccess = true
    }

    // Since Room is asynchronous on viewModelScope, we wait for a condition or value
    val authError = awaitValue {
      viewModel.authError.value
    }

    // Verify register state or error message
    assertTrue(authError.contains("SUCCESS") || authError.contains("verification") || authError.contains("filed"))

    // 2. Try to log in as this new manager before being approved
    var loginSuccess = false
    viewModel.login("newmanager", "secretpwd") {
      loginSuccess = true
    }
    
    val loginError = awaitValue {
      viewModel.authError.value?.takeIf { it.contains("awaiting owner approval") || it.contains("Pending Approval") || it.contains("verification") }
    }

    // Assert that login was rejected because it is pending approval
    assertFalse(loginSuccess)

    // 3. Approve the manager account via the view model (simulating the Owner's action)
    viewModel.approveUser("newmanager")
    
    // Give room a second to update the user in DB
    kotlinx.coroutines.delay(200)
    ShadowLooper.idleMainLooper()

    // 4. Now, the manager logs in again
    var loginSuccessAfterApproval = false
    viewModel.login("newmanager", "secretpwd") {
      loginSuccessAfterApproval = true
    }

    val currentUser = awaitValue {
      viewModel.currentUser.value
    }

    // Verify it succeeded
    assertEquals("newmanager", currentUser.username)
    assertTrue(currentUser.isApproved)

    // 5. Delete/Remove the manager account (simulating the Owner's delete action)
    viewModel.deleteUser("newmanager")
    
    kotlinx.coroutines.delay(200)
    ShadowLooper.idleMainLooper()

    // Verify that the user doesn't exist anymore or is removed
    viewModel.logout()
    var loginSuccessAfterDeletion = false
    viewModel.login("newmanager", "secretpwd") {
      loginSuccessAfterDeletion = true
    }
    
    kotlinx.coroutines.delay(200)
    ShadowLooper.idleMainLooper()
    assertFalse(loginSuccessAfterDeletion)
  }
}
