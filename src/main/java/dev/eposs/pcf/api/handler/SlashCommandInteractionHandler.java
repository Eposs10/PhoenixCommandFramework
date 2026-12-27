package dev.eposs.pcf.api.handler;

import dev.eposs.pcf.api.PCF;
import dev.eposs.pcf.api.exception.HandlerException;
import dev.eposs.pcf.api.registry.SubCommandGroupHandlerRegistry;
import dev.eposs.pcf.api.registry.SubCommandHandlerRegistry;
import dev.eposs.pcf.internal.CommandInteractionHandler;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandGroupData;

import java.util.List;
import java.util.Optional;

public abstract class SlashCommandInteractionHandler implements CommandInteractionHandler<SlashCommandInteractionEvent> {

    private SubCommandGroupHandlerRegistry subCommandGroupHandlerRegistry;
    private SubCommandHandlerRegistry subCommandHandlerRegistry;

    public abstract List<SubCommandGroupHandler> getSubCommandGroups();

    public abstract List<SubCommandHandler> getSubCommands();

    /// Initializes the sub-command registries on first use.
    /// Lazy initialization avoids calling abstract methods from the constructor,
    /// when subclass fields are not yet initialized.
    private synchronized void initialize() {
        if (subCommandGroupHandlerRegistry != null) return;
        subCommandGroupHandlerRegistry = new SubCommandGroupHandlerRegistry();
        subCommandGroupHandlerRegistry.registerAll(getSubCommandGroups());
        subCommandHandlerRegistry = new SubCommandHandlerRegistry();
        subCommandHandlerRegistry.registerAll(getSubCommands());
    }

    public List<SubcommandGroupData> getSubCommandGroupData() {
        initialize();
        return subCommandGroupHandlerRegistry.getSubCommandGroupData();
    }

    public List<SubcommandData> getSubCommandData() {
        initialize();
        return subCommandHandlerRegistry.getSubCommandData();
    }

    /// Resolves the requested sub-command from the event and executes it if present.
    /// This handles both direct sub-commands and sub-commands within groups.
    ///
    /// @param pcf   the [PCF] instance
    /// @param event the slash command interaction
    /// @throws HandlerException if there is an exception in the default handler
    /// @throws Exception        if the sub-command execution throws
    @Override
    public void execute(PCF pcf, SlashCommandInteractionEvent event) throws Exception {
        initialize();
        String subCommandName = event.getSubcommandName();
        if (subCommandName == null) throw new HandlerException("This command does not have sub-commands, please implement SlashCommandInteractionHandler#execute");

        String subCommandGroupName = event.getSubcommandGroup();
        if (subCommandGroupName != null) {
            Optional<SubCommandGroupHandler> group = subCommandGroupHandlerRegistry.getByID(subCommandGroupName);
            if (group.isPresent()) group.get().execute(pcf, event);
            else throw new HandlerException("Sub-command group not found: " + subCommandGroupName);
        } else {
            Optional<SubCommandHandler> subCommand = subCommandHandlerRegistry.getByID(subCommandName);
            if (subCommand.isPresent()) subCommand.get().execute(pcf, event);
            else throw new HandlerException("Sub-command not found: " + subCommandName);
        }
    }
}
