package dev.eposs.pcf.api.registry;

import dev.eposs.pcf.api.handler.EntitySelectInteractionHandler;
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

class EntitySelectInteractionHandlerRegistryTest {

    private EntitySelectInteractionHandlerRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new EntitySelectInteractionHandlerRegistry();
    }

    private EntitySelectInteractionHandler createMockEntitySelectHandler(String idPrefix) {
        EntitySelectInteractionHandler mock = mock(EntitySelectInteractionHandler.class);
        when(mock.getIdPrefix()).thenReturn(idPrefix);
        return mock;
    }

    @Test
    void givenEntitySelectHandler_whenRegisterSingleHandler_thenHandlerIsRetrievableByPrefix() {
        // Arrange
        EntitySelectInteractionHandler mockHandler = createMockEntitySelectHandler(PREFIX);

        // Act
        registry.register(mockHandler);

        // Assert
        assertTrue(registry.getByID(ID).isPresent());
        assertEquals(mockHandler, registry.getByID(ID).orElseThrow());
    }

    @Test
    void givenMultipleEntitySelectHandlers_whenRegisterMultipleHandlers_thenAllHandlersAreRetrievable() {
        // Arrange
        EntitySelectInteractionHandler mockHandler1 = createMockEntitySelectHandler("entity1:");
        EntitySelectInteractionHandler mockHandler2 = createMockEntitySelectHandler("entity2:");

        // Act
        registry.registerAll(List.of(mockHandler1, mockHandler2));

        // Assert
        assertTrue(registry.getByID("entity1:action").isPresent());
        assertTrue(registry.getByID("entity2:action").isPresent());
        assertEquals(mockHandler1, registry.getByID("entity1:action").orElseThrow());
        assertEquals(mockHandler2, registry.getByID("entity2:action").orElseThrow());
    }

    @Test
    void givenEntitySelectHandlerWithPrefix_whenRegistered_thenExactPrefixMatchWorks() {
        // Arrange
        EntitySelectInteractionHandler mockHandler = createMockEntitySelectHandler(PREFIX);

        // Act
        registry.register(mockHandler);

        // Assert
        assertTrue(registry.getByID(PREFIX).isPresent());
        assertEquals(mockHandler, registry.getByID(PREFIX).orElseThrow());
    }

    @Test
    void givenNonExistentEntitySelectPrefix_whenGetByID_thenReturnsEmptyOptional() {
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
        EntitySelectInteractionHandler mockHandler = createMockEntitySelectHandler("test:");

        // Act
        registry.register(mockHandler);

        // Assert
        assertFalse(registry.getByID("other:test:action").isPresent());
        assertFalse(registry.getByID("testaction").isPresent());
        assertFalse(registry.getByID("tes:action").isPresent());
    }
}
