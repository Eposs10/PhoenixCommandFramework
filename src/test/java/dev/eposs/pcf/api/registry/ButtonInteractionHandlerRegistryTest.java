package dev.eposs.pcf.api.registry;

import dev.eposs.pcf.api.handler.ButtonInteractionHandler;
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

class ButtonInteractionHandlerRegistryTest {

    private ButtonInteractionHandlerRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ButtonInteractionHandlerRegistry();
    }

    private ButtonInteractionHandler createMockButtonHandler(String idPrefix) {
        ButtonInteractionHandler mock = mock(ButtonInteractionHandler.class);
        when(mock.getIdPrefix()).thenReturn(idPrefix);
        return mock;
    }

    @Test
    void givenButtonHandler_whenRegisterSingleButton_thenButtonIsRetrievableByPrefix() {
        // Arrange
        ButtonInteractionHandler mockButton = createMockButtonHandler(PREFIX);

        // Act
        registry.register(mockButton);

        // Assert
        assertTrue(registry.getByID(ID).isPresent());
        assertEquals(mockButton, registry.getByID(ID).orElseThrow());
    }

    @Test
    void givenMultipleButtonHandlers_whenRegisterMultipleButtons_thenAllButtonsAreRetrievable() {
        // Arrange
        ButtonInteractionHandler mockButton1 = createMockButtonHandler("button1:");
        ButtonInteractionHandler mockButton2 = createMockButtonHandler("button2:");

        // Act
        registry.registerAll(List.of(mockButton1, mockButton2));

        // Assert
        assertTrue(registry.getByID("button1:action").isPresent());
        assertTrue(registry.getByID("button2:action").isPresent());
        assertEquals(mockButton1, registry.getByID("button1:action").orElseThrow());
        assertEquals(mockButton2, registry.getByID("button2:action").orElseThrow());
    }

    @Test
    void givenButtonHandlerWithPrefix_whenRegistered_thenExactPrefixMatchWorks() {
        // Arrange
        ButtonInteractionHandler mockButton = createMockButtonHandler(PREFIX);

        // Act
        registry.register(mockButton);

        // Assert
        assertTrue(registry.getByID(PREFIX).isPresent());
        assertEquals(mockButton, registry.getByID(PREFIX).orElseThrow());
    }

    @Test
    void givenNonExistentButtonPrefix_whenGetByID_thenReturnsEmptyOptional() {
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
    void givenMultipleButtonsWithDifferentPrefixes_whenRegistered_thenEachPrefixMatchesCorrectly() {
        // Arrange
        ButtonInteractionHandler mockButton1 = createMockButtonHandler("prefix1:");
        ButtonInteractionHandler mockButton2 = createMockButtonHandler("prefix2:");

        // Act
        registry.registerAll(List.of(mockButton1, mockButton2));

        // Assert
        assertEquals(mockButton1, registry.getByID("prefix1:action").orElseThrow());
        assertEquals(mockButton2, registry.getByID("prefix2:action").orElseThrow());
    }

    @Test
    void givenNonMatchingPrefixes_whenGetByID_thenReturnsEmptyOptional() {
        // Arrange
        ButtonInteractionHandler mockButton = createMockButtonHandler("test:");

        // Act
        registry.register(mockButton);

        // Assert
        assertFalse(registry.getByID("other:test:action").isPresent());
        assertFalse(registry.getByID("testaction").isPresent());
        assertFalse(registry.getByID("tes:").isPresent());
    }
}
