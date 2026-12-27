package dev.eposs.pcf.api.handler;

import dev.eposs.pcf.api.PCF;
import dev.eposs.pcf.api.exception.HandlerException;
import dev.eposs.pcf.api.registry.SubCommandHandlerRegistry;
import dev.eposs.pcf.internal.InteractionHandler;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandGroupData;

import java.util.List;
import java.util.Optional;

public abstract class SubCommandGroupHandler implements InteractionHandler<SlashCommandInteractionEvent> {

    private SubCommandHandlerRegistry subCommandHandlerRegistry;

    public abstract SubcommandGroupData getSubcommandGroupData();

    public abstract List<SubCommandHandler> getSubCommands();

    /// Initializes the sub-command registry on first use.
    /// Lazy initialization avoids calling abstract methods from the constructor,
    /// when subclass fields are not yet initialized.
    private synchronized void initialize() {
        if (subCommandHandlerRegistry != null) return;
        subCommandHandlerRegistry = new SubCommandHandlerRegistry();
        subCommandHandlerRegistry.registerAll(getSubCommands());
    }

    public List<SubcommandData> getSubCommandData() {
        initialize();
        return subCommandHandlerRegistry.getSubCommandData();
    }

    /// Resolves the requested sub-command from the event and executes it if present.
    ///
    /// @param pcf   the [PCF] instance
    /// @param event the slash command interaction
    /// @throws HandlerException if there is an exception in the default handler
    /// @throws Exception        if the sub-command execution throws
    @Override
    public void execute(PCF pcf, SlashCommandInteractionEvent event) throws Exception {
        initialize();
        String name = event.getSubcommandName();
        if (name == null) return;

        Optional<SubCommandHandler> subCommand = subCommandHandlerRegistry.getByID(name);
        if (subCommand.isPresent()) subCommand.get().execute(pcf, event);
        else throw new HandlerException("Sub-command not found: " + name);
    }
}
