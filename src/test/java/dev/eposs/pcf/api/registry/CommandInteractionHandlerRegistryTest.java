package dev.eposs.pcf.api.registry;

import dev.eposs.pcf.internal.CommandInteractionHandler;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommandInteractionHandlerRegistryTest {

    private CommandInteractionHandlerRegistry registry;
    private CommandInteractionHandler<?> mockGlobalCommand;
    private CommandInteractionHandler<?> mockGuildCommand;

    @BeforeEach
    void setUp() {
        registry = new CommandInteractionHandlerRegistry();
        mockGlobalCommand = createMockCommand("global-command");
        mockGuildCommand = createMockCommand("guild-command");
    }

    private CommandInteractionHandler<?> createMockCommand(String name) {
        CommandInteractionHandler<?> mock = mock(CommandInteractionHandler.class);
        CommandData commandData = mock(CommandData.class);
        when(commandData.getName()).thenReturn(name);
        when(mock.getCommandData()).thenReturn(commandData);
        when(mock.getTargetGuildIDs()).thenReturn(Set.of());
        return mock;
    }

    @Test
    void givenGlobalCommandHandler_whenRegisterSingleGlobalCommand_thenCommandIsRetrievable() {
        // Arrange // Act
        registry.register(CommandInteractionHandlerRegistry.Type.GLOBAL, mockGlobalCommand);

        // Assert
        assertTrue(registry.get("global-command").isPresent());
        assertEquals(mockGlobalCommand, registry.get("global-command").orElseThrow());
    }

    @Test
    void givenGuildCommandHandler_whenRegisterSingleGuildCommand_thenCommandIsRetrievable() {
        // Arrange // Act
        registry.register(CommandInteractionHandlerRegistry.Type.GUILD, mockGuildCommand);

        // Assert
        assertTrue(registry.get("guild-command").isPresent());
        assertEquals(mockGuildCommand, registry.get("guild-command").orElseThrow());
    }

    @Test
    void givenMultipleCommandHandlers_whenRegisterMultipleCommands_thenAllCommandsAreRetrievable() {
        // Arrange
        CommandInteractionHandler<?> mockCommand1 = createMockCommand("command1");
        CommandInteractionHandler<?> mockCommand2 = createMockCommand("command2");

        // Act
        registry.registerAll(CommandInteractionHandlerRegistry.Type.GLOBAL, List.of(mockCommand1, mockCommand2));

        // Assert
        assertTrue(registry.get("command1").isPresent());
        assertTrue(registry.get("command2").isPresent());
        assertEquals(mockCommand1, registry.get("command1").orElseThrow());
        assertEquals(mockCommand2, registry.get("command2").orElseThrow());
    }

    @Test
    void givenNonExistentCommandName_whenGet_thenReturnsEmptyOptional() {
        // Arrange // Act
        var result = registry.get("non-existent");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void givenNullCommandName_whenGet_thenReturnsEmptyOptional() {
        // Arrange // Act
        var result = registry.get(null);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    void givenMultipleCommandHandlersOfSameType_whenRegisterMultipleCommands_thenAllCommandsAreRetrievable() {
        // Arrange
        CommandInteractionHandler<?> mockCommand1 = createMockCommand("cmd1");
        CommandInteractionHandler<?> mockCommand2 = createMockCommand("cmd2");
        CommandInteractionHandler<?> mockCommand3 = createMockCommand("cmd3");

        // Act
        registry.registerAll(CommandInteractionHandlerRegistry.Type.GLOBAL, List.of(mockCommand1, mockCommand2, mockCommand3));

        // Assert
        assertEquals(mockCommand1, registry.get("cmd1").orElseThrow());
        assertEquals(mockCommand2, registry.get("cmd2").orElseThrow());
        assertEquals(mockCommand3, registry.get("cmd3").orElseThrow());
    }
}
