package dev.eposs.pcf.api;

import dev.eposs.pcf.internal.DefaultExceptionHandler;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.MessageContextInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.UserContextInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.EntitySelectInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.StringSelectInteractionEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PCFEventListener extends ListenerAdapter {
    private final ExecutorService executor = Executors.newFixedThreadPool(
            Math.max(2, Runtime.getRuntime().availableProcessors()),
            runnable -> {
                Thread thread = new Thread(runnable, "PCF-Event-Thread");
                thread.setDaemon(true);
                thread.setUncaughtExceptionHandler((t, e) -> PCF.LOGGER.error("Uncaught exception in {}", t.getName(), e));
                return thread;
            });

    private final PCF pcf;
    private final ExceptionHandler exceptionHandler;

    /// Constructs a new instance of `PCFEventListener` with the specified `PCF` instance
    /// and exception handler.
    ///
    /// @param pcf              the [PCF] instance
    /// @param exceptionHandler the [ExceptionHandler], must not be null
    public PCFEventListener(PCF pcf, ExceptionHandler exceptionHandler) {
        this.pcf = pcf;
        this.exceptionHandler = exceptionHandler;
    }

    /// Constructs a new `PCFEventListener` with the specified `PCF` instance.
    /// The [DefaultExceptionHandler] is used as the default exception handler.
    ///
    /// @param pcf the [PCF] instance
    public PCFEventListener(PCF pcf) {
        this.pcf = pcf;
        this.exceptionHandler = new DefaultExceptionHandler();
    }

    @Override
    public void onReady(@NotNull ReadyEvent event) {
        pcf.COMMANDS.setupGlobalCommands(event);
    }

    @Override
    public void onGuildReady(@NotNull GuildReadyEvent event) {
        pcf.COMMANDS.setupGuildCommands(event.getGuild());
    }

    @Override
    public void onGuildJoin(@NotNull GuildJoinEvent event) {
        pcf.COMMANDS.setupGuildCommands(event.getGuild());
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        executor.execute(() -> {
            PCF.LOGGER.info("{} ({}) used /{}", event.getUser().getName(), event.getUser().getId(), event.getFullCommandName());
            pcf.COMMANDS.get(event.getName()).ifPresent(handler -> {
                try {
                    handler.executeRaw(pcf, event);
                } catch (Exception e) {
                    exceptionHandler.handleException(e, event);
                }
            });
        });
    }

    @Override
    public void onButtonInteraction(@NotNull ButtonInteractionEvent event) {
        executor.execute(() -> {
            String customId = event.getButton().getCustomId();
            if (customId == null) return;

            PCF.LOGGER.info("{} ({}) used button \"{}\"", event.getUser().getName(), event.getUser().getId(), customId);

            pcf.BUTTONS.getByID(customId).ifPresent(handler -> {
                try {
                    handler.executeRaw(pcf, event);
                } catch (Exception e) {
                    exceptionHandler.handleException(e, event);
                }
            });
        });
    }

    @Override
    public void onMessageContextInteraction(@NotNull MessageContextInteractionEvent event) {
        executor.execute(() -> {
            PCF.LOGGER.info("{} ({}) used message context command \"{}\"", event.getUser().getName(), event.getUser().getId(), event.getName());
            pcf.COMMANDS.get(event.getName()).ifPresent(handler -> {
                try {
                    handler.executeRaw(pcf, event);
                } catch (Exception e) {
                    exceptionHandler.handleException(e, event);
                }
            });
        });
    }

    @Override
    public void onUserContextInteraction(@NotNull UserContextInteractionEvent event) {
        executor.execute(() -> {
            PCF.LOGGER.info("{} ({}) used user context command \"{}\"", event.getUser().getName(), event.getUser().getId(), event.getName());
            pcf.COMMANDS.get(event.getName()).ifPresent(handler -> {
                try {
                    handler.executeRaw(pcf, event);
                } catch (Exception e) {
                    exceptionHandler.handleException(e, event);
                }
            });
        });
    }

    @Override
    public void onModalInteraction(@NotNull ModalInteractionEvent event) {
        executor.execute(() -> {
            PCF.LOGGER.info("{} ({}) used modal \"{}\"", event.getUser().getName(), event.getUser().getId(), event.getModalId());
            pcf.MODALS.getByID(event.getModalId()).ifPresent(handler -> {
                try {
                    handler.executeRaw(pcf, event);
                } catch (Exception e) {
                    exceptionHandler.handleException(e, event);
                }
            });
        });
    }

    @Override
    public void onStringSelectInteraction(@NotNull StringSelectInteractionEvent event) {
        executor.execute(() -> {
            PCF.LOGGER.info("{} ({}) used string select \"{}\"", event.getUser().getName(), event.getUser().getId(), event.getSelectMenu().getCustomId());
            pcf.STRING_SELECT_MENUS.getByID(event.getSelectMenu().getCustomId()).ifPresent(handler -> {
                try {
                    handler.executeRaw(pcf, event);
                } catch (Exception e) {
                    exceptionHandler.handleException(e, event);
                }
            });
        });
    }

    @Override
    public void onEntitySelectInteraction(@NotNull EntitySelectInteractionEvent event) {
        executor.execute(() -> {
            PCF.LOGGER.info("{} ({}) used entity select \"{}\"", event.getUser().getName(), event.getUser().getId(), event.getSelectMenu().getCustomId());
            pcf.ENTITY_SELECT_MENUS.getByID(event.getSelectMenu().getCustomId()).ifPresent(handler -> {
                try {
                    handler.executeRaw(pcf, event);
                } catch (Exception e) {
                    exceptionHandler.handleException(e, event);
                }
            });
        });
    }
}
