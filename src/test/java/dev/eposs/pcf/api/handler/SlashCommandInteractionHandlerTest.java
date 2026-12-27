package dev.eposs.pcf.api.handler;

import dev.eposs.pcf.api.PCF;
import dev.eposs.pcf.api.exception.HandlerException;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandGroupData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SlashCommandInteractionHandlerTest {

    private PCF pcf;
    private TestSlashCommandHandler handler;

    @BeforeEach
    void setUp() {
        pcf = new PCF("123456789", Set.of());
        handler = new TestSlashCommandHandler();
    }

    private SubCommandHandler createMockSubCommand(String name) {
        SubCommandHandler mock = mock(SubCommandHandler.class);
        when(mock.getSubcommandData()).thenReturn(new SubcommandData(name, "Test subcommand"));
        return mock;
    }

    private SubCommandGroupHandler createMockSubCommandGroup(String name) {
        SubCommandGroupHandler mock = mock(SubCommandGroupHandler.class);
        when(mock.getSubcommandGroupData()).thenReturn(new SubcommandGroupData(name, "Test group"));
        when(mock.getSubCommands()).thenReturn(List.of());
        return mock;
    }

    private SlashCommandInteractionEvent createEvent(String subCommandName, String subCommandGroupName) {
        SlashCommandInteractionEvent event = mock(SlashCommandInteractionEvent.class);
        when(event.getSubcommandName()).thenReturn(subCommandName);
        when(event.getSubcommandGroup()).thenReturn(subCommandGroupName);
        return event;
    }

    @Test
    void givenSubCommand_whenExecute_thenSubCommandIsRetrievable() throws Exception {
        // Arrange
        SubCommandHandler subCommand = createMockSubCommand("test-subcommand");
        handler.getSubCommands().add(subCommand);
        SlashCommandInteractionEvent event = createEvent("test-subcommand", null);

        // Act
        handler.execute(pcf, event);

        // Assert
        verify(subCommand).execute(pcf, event);
    }

    @Test
    void givenMultipleSubCommands_whenExecute_thenAllSubCommandsAreRetrievable() throws Exception {
        // Arrange
        List<SubCommandHandler> subCommands = List.of(
                createMockSubCommand("subcommand1"),
                createMockSubCommand("subcommand2"),
                createMockSubCommand("subcommand3")
        );
        handler.getSubCommands().addAll(subCommands);
        List<SlashCommandInteractionEvent> events = subCommands.stream()
                .map(subCommand -> createEvent(subCommand.getSubcommandData().getName(), null))
                .toList();

        // Act
        for (SlashCommandInteractionEvent event : events) {
            handler.execute(pcf, event);
        }

        // Assert
        for (int i = 0; i < subCommands.size(); i++) {
            verify(subCommands.get(i)).execute(pcf, events.get(i));
        }
    }

    @Test
    void givenSubCommandGroup_whenExecute_thenGroupIsRetrievable() throws Exception {
        // Arrange
        SubCommandGroupHandler group = createMockSubCommandGroup("test-group");
        handler.getSubCommandGroups().add(group);
        SlashCommandInteractionEvent event = createEvent("test-subcommand", "test-group");

        // Act
        handler.execute(pcf, event);

        // Assert
        verify(group).execute(pcf, event);
    }

    @Test
    void givenMultipleSubCommandGroups_whenExecute_thenAllGroupsAreRetrievable() throws Exception {
        // Arrange
        List<SubCommandGroupHandler> groups = List.of(
                createMockSubCommandGroup("group1"),
                createMockSubCommandGroup("group2")
        );
        handler.getSubCommandGroups().addAll(groups);
        List<SlashCommandInteractionEvent> events = groups.stream()
                .map(group -> createEvent("test-subcommand", group.getSubcommandGroupData().getName()))
                .toList();

        // Act
        for (SlashCommandInteractionEvent event : events) {
            handler.execute(pcf, event);
        }

        // Assert
        for (int i = 0; i < groups.size(); i++) {
            verify(groups.get(i)).execute(pcf, events.get(i));
        }
    }

    @Test
    void givenRegisteredSubCommands_whenGetSubCommandData_thenReturnsCorrectDataList() {
        // Arrange
        handler.getSubCommands().addAll(List.of(
                createMockSubCommand("subcommand1"),
                createMockSubCommand("subcommand2")
        ));

        // Act
        List<SubcommandData> dataList = handler.getSubCommandData();

        // Assert
        assertEquals(2, dataList.size());
        assertEquals(
                Set.of("subcommand1", "subcommand2"),
                dataList.stream().map(SubcommandData::getName).collect(Collectors.toSet())
        );
    }

    @Test
    void givenRegisteredSubCommandGroups_whenGetSubCommandGroupData_thenReturnsCorrectDataList() {
        // Arrange
        handler.getSubCommandGroups().addAll(List.of(
                createMockSubCommandGroup("group1"),
                createMockSubCommandGroup("group2")
        ));

        // Act
        List<SubcommandGroupData> dataList = handler.getSubCommandGroupData();

        // Assert
        assertEquals(2, dataList.size());
        assertEquals(
                Set.of("group1", "group2"),
                dataList.stream().map(SubcommandGroupData::getName).collect(Collectors.toSet())
        );
    }

    @Test
    void givenEventWithEphemeralOptionFalse_whenIsEphemeral_thenReturnsFalse() {
        // Arrange
        SlashCommandInteractionEvent event = mock(SlashCommandInteractionEvent.class);
        OptionMapping ephemeralOption = mock(OptionMapping.class);
        when(event.getOption("ephemeral")).thenReturn(ephemeralOption);
        when(ephemeralOption.getAsBoolean()).thenReturn(false);

        // Act
        boolean isEphemeral = handler.isEphemeral(event);

        // Assert
        assertFalse(isEphemeral);
    }

    @Test
    void givenEventWithoutEphemeralOption_whenIsEphemeral_thenReturnsTrue() {
        // Arrange
        SlashCommandInteractionEvent event = mock(SlashCommandInteractionEvent.class);
        when(event.getOption("ephemeral")).thenReturn(null);

        // Act
        boolean isEphemeral = handler.isEphemeral(event);

        // Assert
        assertTrue(isEphemeral);
    }

    @Test
    void givenEventWithEphemeralOptionTrue_whenIsEphemeral_thenReturnsTrue() {
        // Arrange
        SlashCommandInteractionEvent event = mock(SlashCommandInteractionEvent.class);
        OptionMapping ephemeralOption = mock(OptionMapping.class);
        when(event.getOption("ephemeral")).thenReturn(ephemeralOption);
        when(ephemeralOption.getAsBoolean()).thenReturn(true);

        // Act
        boolean isEphemeral = handler.isEphemeral(event);

        // Assert
        assertTrue(isEphemeral);
    }

    @Test
    void givenSubCommandInGroup_whenExecute_thenSubCommandIsExecuted() throws Exception {
        // Arrange
        SubCommandHandler subCommand = createMockSubCommand("test-subcommand");
        SubCommandGroupHandler group = new TestSubCommandGroupHandler("test-group", List.of(subCommand));
        handler.getSubCommandGroups().add(group);
        SlashCommandInteractionEvent event = createEvent("test-subcommand", "test-group");

        // Act
        assertDoesNotThrow(() -> handler.execute(pcf, event));

        // Assert
        verify(subCommand).execute(pcf, event);
    }

    @Test
    void givenDirectSubCommand_whenExecute_thenSubCommandIsExecuted() throws Exception {
        // Arrange
        SubCommandHandler subCommand = createMockSubCommand("test-subcommand");
        handler.getSubCommands().add(subCommand);
        SlashCommandInteractionEvent event = createEvent("test-subcommand", null);

        // Act
        assertDoesNotThrow(() -> handler.execute(pcf, event));

        // Assert
        verify(subCommand).execute(pcf, event);
    }

    @Test
    void givenNullSubcommandName_whenExecute_thenThrowsHandlerException() {
        // Arrange
        SlashCommandInteractionEvent event = createEvent(null, null);

        // Act // Assert
        assertThrows(HandlerException.class, () -> handler.execute(pcf, event));
    }

    private static class TestSlashCommandHandler extends SlashCommandInteractionHandler {
        private final List<SubCommandGroupHandler> subCommandGroups = new ArrayList<>();
        private final List<SubCommandHandler> subCommands = new ArrayList<>();

        @Override
        public List<SubCommandGroupHandler> getSubCommandGroups() {
            return subCommandGroups;
        }

        @Override
        public List<SubCommandHandler> getSubCommands() {
            return subCommands;
        }

        @Override
        public CommandData getCommandData() {
            return Commands.slash("test-command", "Test command");
        }

        @Override
        public Set<String> getTargetGuildIDs() {
            return Set.of();
        }
    }

    private static class TestSubCommandGroupHandler extends SubCommandGroupHandler {
        private final SubcommandGroupData data;
        private final List<SubCommandHandler> subCommands;

        private TestSubCommandGroupHandler(String name, List<SubCommandHandler> subCommands) {
            this.data = new SubcommandGroupData(name, "Test group");
            this.subCommands = subCommands;
        }

        @Override
        public SubcommandGroupData getSubcommandGroupData() {
            return data;
        }

        @Override
        public List<SubCommandHandler> getSubCommands() {
            return subCommands;
        }
    }
}
