package dev.eposs.pcf.api.registry;

import dev.eposs.pcf.api.handler.StringSelectInteractionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.eposs.pcf.TestUtil.EMPTY_ID;
import static dev.eposs.pcf.TestUtil.ID;
import static dev.eposs.pcf.TestUtil.PREFIX;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StringSelectInteractionHandlerRegistryTest {

    private StringSelectInteractionHandlerRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new StringSelectInteractionHandlerRegistry();
    }

    private StringSelectInteractionHandler createMockStringSelectHandler(String idPrefix) {
        StringSelectInteractionHandler mock = mock(StringSelectInteractionHandler.class);
        when(mock.getIdPrefix()).thenReturn(idPrefix);
        return mock;
    }

    @Test
    void givenStringSelectHandler_whenRegisterSingleHandler_thenHandlerIsRetrievableByPrefix() {
        // Arrange
        StringSelectInteractionHandler mockHandler = createMockStringSelectHandler(PREFIX);

        // Act
        registry.register(mockHandler);

        // Assert
        assertTrue(registry.getByID(ID).isPresent());
        assertEquals(mockHandler, registry.getByID(ID).orElseThrow());
    }

    @Test
    void givenMultipleStringSelectHandlers_whenRegisterMultipleHandlers_thenAllHandlersAreRetrievable() {
        // Arrange
        StringSelectInteractionHandler mockHandler1 = createMockStringSelectHandler("select1:");
        StringSelectInteractionHandler mockHandler2 = createMockStringSelectHandler("select2:");

        // Act
        registry.registerAll(List.of(mockHandler1, mockHandler2));

        // Assert
        assertTrue(registry.getByID("select1:action").isPresent());
        assertTrue(registry.getByID("select2:action").isPresent());
        assertEquals(mockHandler1, registry.getByID("select1:action").orElseThrow());
        assertEquals(mockHandler2, registry.getByID("select2:action").orElseThrow());
    }

    @Test
    void givenStringSelectHandlerWithPrefix_whenRegistered_thenExactPrefixMatchWorks() {
        // Arrange
        StringSelectInteractionHandler mockHandler = createMockStringSelectHandler(PREFIX);

        // Act
        registry.register(mockHandler);

        // Assert
        assertTrue(registry.getByID(PREFIX).isPresent());
        assertEquals(mockHandler, registry.getByID(PREFIX).orElseThrow());
    }

    @Test
    void givenStringSelectHandlerWithPrefix_whenRegistered_thenLongerCustomIdMatches() {
        // Arrange
        StringSelectInteractionHandler mockHandler = createMockStringSelectHandler(PREFIX);

        // Act
        registry.register(mockHandler);

        // Assert
        assertTrue(registry.getByID("test:complex-action-123").isPresent());
        assertEquals(mockHandler, registry.getByID("test:complex-action-123").orElseThrow());
    }

    @Test
    void givenNonExistentStringSelectPrefix_whenGetByID_thenReturnsEmptyOptional() {
        // Arrange // Act
        var result = registry.getByID("non-existent");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void givenNullCustomId_whenGetByID_thenReturnsEmptyOptional() {
        // Arrange // Act
        var result = registry.getByID(null);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void givenEmptyCustomId_whenGetByID_thenReturnsEmptyOptional() {
        // Arrange // Act
        var result = registry.getByID(EMPTY_ID);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void givenNonMatchingPrefixes_whenGetByID_thenReturnsEmptyOptional() {
        // Arrange
        StringSelectInteractionHandler mockHandler = createMockStringSelectHandler("test:");

        // Act
        registry.register(mockHandler);

        // Assert
        assertFalse(registry.getByID("other:test:action").isPresent());
        assertFalse(registry.getByID("testaction").isPresent());
        assertFalse(registry.getByID("tes:action").isPresent());
    }
}
