package ro.***REMOVED***.alinmiron.presentation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.apache.commons.validator.routines.EmailValidator;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.reader.EndOfFileException;
import org.jline.builtins.Completers.FileNameCompleter;
import org.jline.reader.Completer;
import org.jline.reader.History;
import org.jline.reader.impl.history.DefaultHistory;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.Map;
import java.util.HashMap;

/**
 * Input handler with validation and user-friendly prompts.
 * Powered by JLine for advanced input capabilities with line editing and
 * history.
 * Provides graceful error handling and helpful guidance.
 */
public class InputHandler {

    private final LineReader defaultReader;
    private final Map<String, LineReader> contextReaders;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final EmailValidator emailValidator = EmailValidator.getInstance();

    // History contexts for different types of input
    public static final String CONTEXT_SEARCH = "search";
    public static final String CONTEXT_FILES = "files";
    public static final String CONTEXT_GENERAL = "general";
    public static final String CONTEXT_NAVIGATION = "navigation";

    public InputHandler() {
        this.contextReaders = new HashMap<>();

        // Initialize default reader with general history
        this.defaultReader = createReaderWithHistory(CONTEXT_GENERAL);

        // Pre-create specialized readers for different contexts
        contextReaders.put(CONTEXT_SEARCH, createReaderWithHistory(CONTEXT_SEARCH));
        contextReaders.put(CONTEXT_FILES, createReaderWithHistory(CONTEXT_FILES));
        contextReaders.put(CONTEXT_NAVIGATION, createReaderWithHistory(CONTEXT_NAVIGATION));
    }

    /**
     * Create a LineReader with persistent history for a specific context
     */
    private LineReader createReaderWithHistory(String context) {
        try {
            // Create history file path in user home directory
            Path historyPath = Paths.get(System.getProperty("user.home"),
                    ".student_management_" + context + "_history");

            return LineReaderBuilder.builder()
                    .terminal(ConsoleManager.getTerminal())
                    .history(new DefaultHistory())
                    .variable(LineReader.HISTORY_FILE, historyPath)
                    .variable(LineReader.HISTORY_SIZE, 200) // Keep 200 commands per context
                    .variable(LineReader.HISTORY_FILE_SIZE, 1000) // Max file entries
                    .build();

        } catch (Exception e) {
            // Fallback to basic reader if history setup fails
            return LineReaderBuilder.builder()
                    .terminal(ConsoleManager.getTerminal())
                    .build();
        }
    }

    /**
     * Get string input with tab completion support
     */
    public String getStringWithCompletion(String prompt, boolean required, Completer completer) {
        return getStringWithCompletionAndHistory(prompt, required, completer, CONTEXT_SEARCH);
    }

    /**
     * Get string input with tab completion and context-specific history
     */
    public String getStringWithCompletionAndHistory(String prompt, boolean required, Completer completer,
            String historyContext) {
        // Create temporary reader with completion and history
        LineReader completionReader = createReaderWithCompletionAndHistory(completer, historyContext);

        while (true) {
            try {
                String input = completionReader.readLine(formatPrompt(prompt + " (Tab for completion)", required))
                        .trim();

                if (input.isEmpty() && !required) {
                    return input;
                } else if (input.isEmpty() && required) {
                    MenuSystem.displayError("Input is required. Please enter a value.");
                    continue;
                }

                return input;

            } catch (UserInterruptException e) {
                System.out.println("\nOperation cancelled.");
                return "";
            } catch (EndOfFileException e) {
                return "";
            }
        }
    }

    /**
     * Create a LineReader with both completion and history
     */
    private LineReader createReaderWithCompletionAndHistory(Completer completer, String historyContext) {
        try {
            Path historyPath = Paths.get(System.getProperty("user.home"),
                    ".student_management_" + historyContext + "_history");

            return LineReaderBuilder.builder()
                    .terminal(ConsoleManager.getTerminal())
                    .completer(completer)
                    .history(new DefaultHistory())
                    .variable(LineReader.HISTORY_FILE, historyPath)
                    .variable(LineReader.HISTORY_SIZE, 200)
                    .variable(LineReader.HISTORY_FILE_SIZE, 1000)
                    .build();

        } catch (Exception e) {
            // Fallback to basic reader with completion only
            return LineReaderBuilder.builder()
                    .terminal(ConsoleManager.getTerminal())
                    .completer(completer)
                    .build();
        }
    }

    /**
     * Format prompt with consistent styling
     */
    private String formatPrompt(String prompt, boolean required) {
        String marker = required ? " *" : "";
        return ConsoleManager.PRIMARY + "▶ " + prompt + marker + ": " + ConsoleManager.RESET;
    }

    /**
     * Get string input with validation
     */
    public String getString(String prompt, boolean required) {
        return getString(prompt, required, null, null);
    }

    /**
     * Get string input with validation and constraints
     */
    public String getString(String prompt, boolean required, Integer minLength, Integer maxLength) {
        return getStringWithHistory(prompt, required, minLength, maxLength, CONTEXT_GENERAL);
    }

    /**
     * Get string input with validation, constraints, and context-specific history
     */
    public String getStringWithHistory(String prompt, boolean required, Integer minLength, Integer maxLength,
            String historyContext) {
        LineReader contextReader = contextReaders.getOrDefault(historyContext, defaultReader);

        while (true) {
            try {
                String input = contextReader.readLine(formatPrompt(prompt + " (↑/↓ for history)", required)).trim();

                // Handle empty input
                if (input.isEmpty()) {
                    if (!required) {
                        return input;
                    }
                    MenuSystem.displayError("This field is required. Please enter a value.");
                    continue;
                }

                // Length validation
                if (minLength != null && input.length() < minLength) {
                    MenuSystem.displayError(String.format("Input must be at least %d characters long.", minLength));
                    continue;
                }

                if (maxLength != null && input.length() > maxLength) {
                    MenuSystem.displayError(String.format("Input must be no more than %d characters long.", maxLength));
                    continue;
                }

                return input;

            } catch (UserInterruptException e) {
                // User pressed Ctrl+C
                System.out.println("\nOperation cancelled.");
                return "";
            } catch (EndOfFileException e) {
                // EOF reached
                return "";
            }
        }
    }

    /**
     * Get email input with validation
     */
    public String getEmail(String prompt, boolean required) {
        while (true) {
            String email = getString(prompt + " (format: user@domain.com)", required);

            if (email.isEmpty() && !required) {
                return email;
            }

            if (emailValidator.isValid(email)) {
                return email;
            }

            MenuSystem.displayError("Invalid email format. Please use format: user@domain.com");
        }
    }

    /**
     * Get integer input with validation
     */
    public int getInteger(String prompt, Integer min, Integer max) {
        while (true) {
            String rangeInfo = "";
            if (min != null && max != null) {
                rangeInfo = String.format(" (%d-%d)", min, max);
            } else if (min != null) {
                rangeInfo = String.format(" (min: %d)", min);
            } else if (max != null) {
                rangeInfo = String.format(" (max: %d)", max);
            }

            try {
                String input = defaultReader.readLine(formatPrompt(prompt + rangeInfo, true)).trim();
                int value = Integer.parseInt(input);

                if (min != null && value < min) {
                    MenuSystem.displayError(String.format("Value must be at least %d.", min));
                    continue;
                }

                if (max != null && value > max) {
                    MenuSystem.displayError(String.format("Value must be no more than %d.", max));
                    continue;
                }

                return value;
            } catch (NumberFormatException e) {
                MenuSystem.displayError("Invalid number format. Please enter a valid integer.");
            } catch (UserInterruptException e) {
                System.out.println("\nOperation cancelled.");
                return min != null ? min : 0;
            } catch (EndOfFileException e) {
                return min != null ? min : 0;
            }
        }
    }

    /**
     * Get double input with validation
     */
    public double getDouble(String prompt, Double min, Double max) {
        while (true) {
            String rangeInfo = "";
            if (min != null && max != null) {
                rangeInfo = String.format(" (%.1f-%.1f)", min, max);
            } else if (min != null) {
                rangeInfo = String.format(" (min: %.1f)", min);
            } else if (max != null) {
                rangeInfo = String.format(" (max: %.1f)", max);
            }

            try {
                String input = defaultReader.readLine(formatPrompt(prompt + rangeInfo, true)).trim();
                double value = Double.parseDouble(input);

                if (min != null && value < min) {
                    MenuSystem.displayError(String.format("Value must be at least %.1f.", min));
                    continue;
                }

                if (max != null && value > max) {
                    MenuSystem.displayError(String.format("Value must be no more than %.1f.", max));
                    continue;
                }

                return value;
            } catch (NumberFormatException e) {
                MenuSystem.displayError("Invalid number format. Please enter a valid decimal number.");
            } catch (UserInterruptException e) {
                System.out.println("\nOperation cancelled.");
                return min != null ? min : 0.0;
            } catch (EndOfFileException e) {
                return min != null ? min : 0.0;
            }
        }
    }

    /**
     * Get date input with validation
     */
    public LocalDate getDate(String prompt, boolean allowFuture) {
        while (true) {
            try {
                String input = defaultReader.readLine(formatPrompt(prompt + " (format: dd/MM/yyyy)", true)).trim();
                LocalDate date = LocalDate.parse(input, DATE_FORMATTER);

                if (!allowFuture && date.isAfter(LocalDate.now())) {
                    MenuSystem.displayError("Date cannot be in the future.");
                    continue;
                }

                return date;
            } catch (DateTimeParseException e) {
                MenuSystem.displayError("Invalid date format. Please use dd/MM/yyyy (e.g., 15/03/2000).");
            } catch (UserInterruptException e) {
                System.out.println("\nOperation cancelled.");
                return LocalDate.now();
            } catch (EndOfFileException e) {
                return LocalDate.now();
            }
        }
    }

    /**
     * Get yes/no confirmation
     */
    public boolean getConfirmation(String prompt) {
        while (true) {
            try {
                String input = defaultReader.readLine(formatPrompt(prompt + " (y/n)", true)).trim().toLowerCase();

                if (input.equals("y") || input.equals("yes")) {
                    return true;
                } else if (input.equals("n") || input.equals("no")) {
                    return false;
                }

                MenuSystem.displayError("Please enter 'y' for yes or 'n' for no.");
            } catch (UserInterruptException e) {
                System.out.println("\nOperation cancelled.");
                return false;
            } catch (EndOfFileException e) {
                return false;
            }
        }
    }

    /**
     * Get choice from options
     */
    public String getChoice(String prompt, String[] options) {
        while (true) {
            System.out.println();
            ConsoleManager.println(prompt, ConsoleManager.WHITE + ConsoleManager.BOLD);

            // Display options
            for (int i = 0; i < options.length; i++) {
                ConsoleManager.println(String.format("  [%d] %s", i + 1, options[i]), ConsoleManager.LIGHT_GRAY);
            }

            try {
                String input = defaultReader.readLine(
                        ConsoleManager.PRIMARY + "\n▶ Enter choice (1-" + options.length + "): " + ConsoleManager.RESET)
                        .trim();
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= options.length) {
                    return options[choice - 1];
                }
                MenuSystem.displayError("Please enter a number between 1 and " + options.length + ".");
            } catch (NumberFormatException e) {
                MenuSystem.displayError("Invalid input. Please enter a number.");
            } catch (UserInterruptException e) {
                System.out.println("\nOperation cancelled.");
                return options[0]; // Return first option as default
            } catch (EndOfFileException e) {
                return options[0]; // Return first option as default
            }
        }
    }

    /**
     * Get file path input with tab completion, validation, and file history
     */
    public String getFilePath(String prompt, boolean mustExist) {
        return getFilePathWithCompletion(prompt, mustExist, true);
    }

    /**
     * Get file path input with optional tab completion
     */
    public String getFilePathWithCompletion(String prompt, boolean mustExist, boolean enableCompletion) {
        while (true) {
            String path;

            if (enableCompletion) {
                // Use file path completion + history
                FileNameCompleter fileCompleter = new FileNameCompleter();
                path = getStringWithCompletionAndHistory(
                        prompt + " (Tab for files/directories, ↑/↓ for history)",
                        true,
                        fileCompleter,
                        CONTEXT_FILES);
            } else {
                // Use file history only
                path = getStringWithHistory(prompt + " (↑/↓ for file history)", true, null, null, CONTEXT_FILES);
            }

            if (!mustExist) {
                return path;
            }

            // Basic path validation (can be enhanced)
            if (path.contains("..") || path.contains("//")) {
                MenuSystem.displayError("Invalid file path. Please enter a valid path.");
                continue;
            }

            return path;
        }
    }

    /**
     * Display professional input prompt
     */
    private void displayPrompt(String prompt, boolean required) {
        System.out.println();
        String requiredMarker = required ? " *" : "";
        ConsoleManager.print("▶ " + prompt + requiredMarker + ": ", ConsoleManager.PRIMARY);
    }

    /**
     * Display input field with current value (for updates)
     */
    public String getStringWithDefault(String prompt, String currentValue) {
        System.out.println();
        ConsoleManager.print("▶ " + prompt, ConsoleManager.PRIMARY);
        if (currentValue != null && !currentValue.isEmpty()) {
            ConsoleManager.print(" [current: " + currentValue + "]", ConsoleManager.MUTED);
        }
        try {
            String input = defaultReader.readLine(": ").trim();
            return input.isEmpty() ? currentValue : input;
        } catch (UserInterruptException | EndOfFileException e) {
            return currentValue;
        }
    }

    /**
     * Display help text for complex inputs
     */
    public void displayHelp(String helpText) {
        System.out.println();
        ConsoleManager.print(ConsoleManager.INFO_ICON + " Help: ", ConsoleManager.PRIMARY);
        ConsoleManager.println(helpText, ConsoleManager.MUTED);
    }

    /**
     * Pause for user to read information
     */
    public void pauseForReading() {
        System.out.println();
        try {
            defaultReader.readLine(ConsoleManager.MUTED + "Press Enter to continue..." + ConsoleManager.RESET);
        } catch (UserInterruptException | EndOfFileException e) {
            // Ignore - user wants to exit
        }
    }

    // === CONVENIENCE METHODS WITH HISTORY CONTEXTS ===

    /**
     * Get search input with search history and completion
     */
    public String getSearchInput(String prompt, boolean required, Completer completer) {
        return getStringWithCompletionAndHistory(prompt, required, completer, CONTEXT_SEARCH);
    }

    /**
     * Get search input with search history only
     */
    public String getSearchInput(String prompt, boolean required) {
        return getStringWithHistory(prompt, required, null, null, CONTEXT_SEARCH);
    }

    /**
     * Get navigation input with navigation history
     */
    public String getNavigationInput(String prompt, boolean required) {
        return getStringWithHistory(prompt, required, null, null, CONTEXT_NAVIGATION);
    }

    /**
     * Get Excel file path for import with file completion and validation
     */
    public String getExcelImportPath(String prompt) {
        while (true) {
            FileNameCompleter fileCompleter = new FileNameCompleter();
            String path = getStringWithCompletionAndHistory(
                    prompt + " (Tab for .xlsx files, ↑/↓ for history)",
                    true,
                    fileCompleter,
                    CONTEXT_FILES);

            // Validate that it's an Excel file
            if (!path.toLowerCase().endsWith(".xlsx") && !path.toLowerCase().endsWith(".xls")) {
                MenuSystem.displayWarning("Please select an Excel file (.xlsx or .xls)");
                continue;
            }

            // Check if file exists
            java.io.File file = new java.io.File(path);
            if (!file.exists()) {
                MenuSystem.displayError("File not found: " + path);
                continue;
            }

            return path;
        }
    }

    /**
     * Get Excel file path for export with file completion
     */
    public String getExcelExportPath(String prompt) {
        FileNameCompleter fileCompleter = new FileNameCompleter();
        String path = getStringWithCompletionAndHistory(
                prompt + " (Tab for directories, ↑/↓ for history)",
                true,
                fileCompleter,
                CONTEXT_FILES);

        // Ensure .xlsx extension
        if (!path.toLowerCase().endsWith(".xlsx")) {
            path += ".xlsx";
        }

        return path;
    }

    /**
     * Display history statistics
     */
    public void displayHistoryStats() {
        System.out.println();
        ConsoleManager.print("📚 Command History:", ConsoleManager.PRIMARY);
        System.out.println();

        for (Map.Entry<String, LineReader> entry : contextReaders.entrySet()) {
            String context = entry.getKey();
            LineReader reader = entry.getValue();
            History history = reader.getHistory();

            String emoji = getContextEmoji(context);
            ConsoleManager.print(String.format("  %s %s: %d commands",
                    emoji, context.toUpperCase(), history.size()), ConsoleManager.MUTED);
            System.out.println();
        }

        System.out.println();
        ConsoleManager.print("💡 Use ↑/↓ arrows in any input field to browse history", ConsoleManager.MUTED);
        System.out.println();
    }

    /**
     * Get emoji for history context
     */
    private String getContextEmoji(String context) {
        switch (context) {
            case CONTEXT_SEARCH:
                return "🔍";
            case CONTEXT_FILES:
                return "📁";
            case CONTEXT_NAVIGATION:
                return "🧭";
            case CONTEXT_GENERAL:
                return "💬";
            default:
                return "📝";
        }
    }

    /**
     * Clear input buffer (useful after menu selections)
     * Note: JLine handles buffering automatically, so this is mainly for
     * compatibility
     */
    public void clearBuffer() {
        // This method is kept for compatibility but does nothing
    }
}
