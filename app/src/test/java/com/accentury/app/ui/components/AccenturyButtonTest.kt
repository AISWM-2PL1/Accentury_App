package com.accentury.app.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccenturyButtonTest {

    @Test
    fun `주·보조·위험 버튼은 누르면 내려간다 - KAN-369`() {
        listOf(ButtonVariant.Primary, ButtonVariant.Secondary, ButtonVariant.Destructive).forEach {
            assertTrue(it.name, sinksOnPress(it, pressed = true, enabled = true, reducedMotion = false))
        }
    }

    @Test
    fun `글자 버튼은 내려가지 않는다 - 밑줄만`() {
        assertFalse(sinksOnPress(ButtonVariant.Text, pressed = true, enabled = true, reducedMotion = false))
    }

    @Test
    fun `비활성·움직임 줄이기·안 누름이면 어느 변형도 내려가지 않는다`() {
        ButtonVariant.entries.forEach {
            assertFalse(it.name, sinksOnPress(it, pressed = true, enabled = false, reducedMotion = false))
            assertFalse(it.name, sinksOnPress(it, pressed = true, enabled = true, reducedMotion = true))
            assertFalse(it.name, sinksOnPress(it, pressed = false, enabled = true, reducedMotion = false))
        }
    }
}
