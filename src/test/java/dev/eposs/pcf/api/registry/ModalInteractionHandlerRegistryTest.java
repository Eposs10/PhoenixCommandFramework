package dev.eposs.pcf.api.registry;

import dev.eposs.pcf.api.handler.ModalInteractionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.eposs.pcf.TestUtil.EMPTY_ID;
import static dev.eposs.pcf.TestUtil.ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ModalInteractionHandlerRegistryTest {

    private ModalInteractionHandlerRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ModalInteractionHandlerRegistry();
    }

    private ModalInteractionHandler createMockModalHandler(String customId) {
        ModalInteractionHandler mock = mock(ModalInteractionHandler.class);
        when(mock.getCustomId()).thenReturn(customId);
        return mock;
    }

    @Test
    void givenModalHandler_whenRegisterSingleModal_thenHandlerIsRetrievable() {
        // Arrange
        ModalInteractionHandler mockModal = createMockModalHandler(ID);

        // Act
        registry.register(mockModal);

        // Assert
        assertTrue(registry.getByID(ID).isPresent());
        assertEquals(mockModal, registry.getByID(ID).orElseThrow());
    }

    @Test
    void givenMultipleModalHandlers_whenRegisterMultipleModals_thenAllHandlersAreRetrievable() {
        // Arrange
        ModalInteractionHandler mockModal1 = createMockModalHandler("modal1");
        ModalInteractionHandler mockModal2 = createMockModalHandler("modal2");

        // Act
        registry.registerAll(List.of(mockModal1, mockModal2));

        // Assert
        assertTrue(registry.getByID("modal1").isPresent());
        assertTrue(registry.getByID("modal2").isPresent());
        assertEquals(mockModal1, registry.getByID("modal1").orElseThrow());
        assertEquals(mockModal2, registry.getByID("modal2").orElseThrow());
    }

    @Test
    void givenNonExistentModalId_whenGetByID_thenReturnsEmptyOptional() {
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
    void givenModalHandler_whenRegistered_thenOnlyExactIdMatches() {
        // Arrange
        ModalInteractionHandler mockModal = createMockModalHandler("exact-id");

        // Act
        registry.register(mockModal);

        // Assert
        assertTrue(registry.getByID("exact-id").isPresent());
        assertFalse(registry.getByID("exact-id-suffix").isPresent());
        assertFalse(registry.getByID("prefix-exact-id").isPresent());
    }
}
