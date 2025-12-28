package com.echoesbetween.game.ads

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for AdState sealed class.
 */
class AdStateTest {
    
    @Test
    fun `NotLoaded state exists`() {
        val state = AdState.NotLoaded
        assertNotNull(state)
    }
    
    @Test
    fun `Loading state exists`() {
        val state = AdState.Loading
        assertNotNull(state)
    }
    
    @Test
    fun `Loaded state exists`() {
        val state = AdState.Loaded
        assertNotNull(state)
    }
    
    @Test
    fun `Showing state exists`() {
        val state = AdState.Showing
        assertNotNull(state)
    }
    
    @Test
    fun `Failed state contains message`() {
        val state = AdState.Failed("Network error")
        assertEquals("Network error", state.message)
    }
    
    @Test
    fun `All states are distinct`() {
        val states = listOf(
            AdState.NotLoaded,
            AdState.Loading,
            AdState.Loaded,
            AdState.Showing,
            AdState.Failed("error")
        )
        assertEquals(5, states.distinct().size)
    }
    
    @Test
    fun `NotLoaded is singleton`() {
        assertSame(AdState.NotLoaded, AdState.NotLoaded)
    }
    
    @Test
    fun `Loading is singleton`() {
        assertSame(AdState.Loading, AdState.Loading)
    }
    
    @Test
    fun `Loaded is singleton`() {
        assertSame(AdState.Loaded, AdState.Loaded)
    }
    
    @Test
    fun `Showing is singleton`() {
        assertSame(AdState.Showing, AdState.Showing)
    }
    
    @Test
    fun `Failed with same message are equal`() {
        val state1 = AdState.Failed("error")
        val state2 = AdState.Failed("error")
        assertEquals(state1, state2)
    }
    
    @Test
    fun `Failed with different messages are not equal`() {
        val state1 = AdState.Failed("error1")
        val state2 = AdState.Failed("error2")
        assertNotEquals(state1, state2)
    }
}
