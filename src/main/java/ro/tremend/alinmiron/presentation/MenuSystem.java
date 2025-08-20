package ro.***REMOVED***.alinmiron.presentation;

import java.util.List;
import java.util.ArrayList;
import java.io.IOException;
import org.jline.terminal.Terminal;
import org.jline.terminal.Attributes;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.reader.EndOfFileException;

/**
 * Professional menu system with keyboard navigation and visual feedback.
 * Provides intuitive interface for non-CLI users.
 */
public class MenuSystem {

    private final Terminal terminal;
    private final LineReader reader;
    private String currentTitle;
    private List<MenuItem> menuItems;
    private int selectedIndex;
    private boolean showHelp;
    private boolean useArrowNavigation;

    public MenuSystem() {
        this.terminal = ConsoleManager.getTerminal();
        this.reader = LineReaderBuilder.builder()
                .terminal(terminal)
                .build();
        this.menuItems = new ArrayList<>();
        this.selectedIndex = 0;
        this.showHelp = true;
        this.useArrowNavigation = true;
    }

    /**
     * Menu item with action and metadata
     */
    public static class MenuItem {
        private final String key;
        private final String label;
        private final String description;
        private final Runnable action;
        private final boolean isExit;
        private final String icon;

        public MenuItem(String key, String label, String description, Runnable action) {
            this(key, label, description, action, false, "▶");
        }

        public MenuItem(String key, String label, String description, Runnable action, boolean isExit, String icon) {
            this.key = key;
            this.label = label;
            this.description = description;
            this.action = action;
            this.isExit = isExit;
            this.icon = icon;
        }

        // Getters
        public String getKey() {
            return key;
        }

        public String getLabel() {
            return label;
        }

        public String getDescription() {
            return description;
        }

        public Runnable getAction() {
            return action;
        }

        public boolean isExit() {
            return isExit;
        }

        public String getIcon() {
            return icon;
        }
    }

    /**
     * Set menu title
     */
    public MenuSystem setTitle(String title) {
        this.currentTitle = title;
        return this;
    }

    /**
     * Add menu item
     */
    public MenuSystem addItem(String key, String label, String description, Runnable action) {
        return addItem(key, label, description, action, "▶");
    }

    /**
     * Add menu item with custom icon
     */
    public MenuSystem addItem(String key, String label, String description, Runnable action, String icon) {
        menuItems.add(new MenuItem(key, label, description, action, false, icon));
        return this;
    }

    /**
     * Add exit menu item
     */
    public MenuSystem addExitItem(String key, String label) {
        menuItems.add(new MenuItem(key, label, "Return to previous menu or exit", null, true, "←"));
        return this;
    }

    /**
     * Add separator for visual grouping
     */
    public MenuSystem addSeparator() {
        menuItems.add(new MenuItem("", "───────────────────────────────", "", null, false, ""));
        return this;
    }

    /**
     * Display menu with professional styling and persistent header
     */
    public void displayMenu() {
        // Show persistent header (includes screen clear)
        ConsoleManager.showPersistentHeader();

        // Menu title (if different from location)
        if (currentTitle != null && !currentTitle.isEmpty()) {
            ConsoleManager.printCentered(currentTitle, ConsoleManager.BOLD + ConsoleManager.PRIMARY);
            ConsoleManager.printSeparator("─", ConsoleManager.MUTED);
            System.out.println();
        }

        // Menu items
        displayMenuItems();

        // Footer with help
        displayFooter();
    }

    /**
     * Display menu items with selection highlighting
     */
    private void displayMenuItems() {
        List<MenuItem> selectableItems = getSelectableItems();

        for (int i = 0; i < menuItems.size(); i++) {
            MenuItem item = menuItems.get(i);

            // Skip separators
            if (item.getKey().isEmpty() && !item.getLabel().startsWith("─")) {
                continue;
            }

            // Separator styling
            if (item.getLabel().startsWith("─")) {
                ConsoleManager.println("    " + item.getLabel(), ConsoleManager.MUTED);
                continue;
            }

            // Check if this item is selected (based on selectable items index)
            int selectableIndex = selectableItems.indexOf(item);
            boolean isSelected = selectableIndex == selectedIndex && selectableIndex >= 0;

            // Selection indicator
            String selector = isSelected ? "  ▶ " : "    ";

            // Regular menu item
            String prefix = String.format("[%s]", item.getKey());
            String icon = item.getIcon().isEmpty() ? "" : " " + item.getIcon();
            String label = " " + item.getLabel();

            // Selection highlighting with background color for entire line
            String lineStyle = isSelected ? ConsoleManager.BG_PRIMARY + ConsoleManager.WHITE : ConsoleManager.WHITE;
            String keyStyle = isSelected ? ConsoleManager.BG_PRIMARY + ConsoleManager.ACCENT + ConsoleManager.BOLD
                    : ConsoleManager.PRIMARY;
            String iconStyle = isSelected ? ConsoleManager.BG_PRIMARY + ConsoleManager.WHITE : ConsoleManager.SECONDARY;
            String descStyle = isSelected ? ConsoleManager.BG_PRIMARY + ConsoleManager.MUTED : ConsoleManager.MUTED;

            // Print line with selection highlighting
            ConsoleManager.print(selector, lineStyle);
            ConsoleManager.print(prefix, keyStyle);
            ConsoleManager.print(icon, iconStyle);
            ConsoleManager.print(label, lineStyle);

            // Description on same line if not too long
            if (item.getDescription() != null && !item.getDescription().isEmpty() &&
                    item.getDescription().length() < 50) {
                ConsoleManager.print(" - " + item.getDescription(), descStyle);
            }

            // Clear any remaining background color
            System.out.print(ConsoleManager.RESET);
            System.out.println();

            // Description on next line if long
            if (item.getDescription() != null && !item.getDescription().isEmpty() &&
                    item.getDescription().length() >= 50) {
                String longDescStyle = isSelected ? ConsoleManager.BG_PRIMARY + ConsoleManager.MUTED
                        : ConsoleManager.MUTED;
                ConsoleManager.print("        ", isSelected ? ConsoleManager.BG_PRIMARY : "");
                ConsoleManager.print(item.getDescription(), longDescStyle);
                System.out.print(ConsoleManager.RESET);
                System.out.println();
            }
        }

        System.out.println();
    }

    /**
     * Get list of selectable menu items (excludes separators)
     */
    private List<MenuItem> getSelectableItems() {
        List<MenuItem> selectableItems = new ArrayList<>();
        for (MenuItem item : menuItems) {
            if (!item.getKey().isEmpty() && !item.getLabel().startsWith("─")) {
                selectableItems.add(item);
            }
        }
        return selectableItems;
    }

    /**
     * Display footer with help and navigation tips
     */
    private void displayFooter() {
        if (showHelp) {
            ConsoleManager.printSeparator("─", ConsoleManager.MUTED);
            if (useArrowNavigation) {
                ConsoleManager.println("  🎯 Navigation: ↑/↓ arrows to select, Enter to choose",
                        ConsoleManager.MUTED);
                ConsoleManager.println("  ⚡ Quick keys: Type [letter] + Enter for instant access",
                        ConsoleManager.MUTED);
                ConsoleManager.println("  🚪 Exit: Ctrl+C to quit, Esc to cancel",
                        ConsoleManager.MUTED);
            } else {
                ConsoleManager.println("  💡 Navigation: Type the letter in [brackets] and press Enter",
                        ConsoleManager.MUTED);
            }
            ConsoleManager.printSeparator("─", ConsoleManager.MUTED);
        }

        if (useArrowNavigation) {
            System.out.print(
                    ConsoleManager.PRIMARY + "\n▶ Use ↑/↓ arrows and Enter, or type a letter: " + ConsoleManager.RESET);
        } else {
            System.out.print(ConsoleManager.PRIMARY + "\n▶ Choose an option: " + ConsoleManager.RESET);
        }
    }

    /**
     * Handle user input with arrow key navigation and keyboard shortcuts
     */
    public boolean handleInput() {
        try {
            List<MenuItem> selectableItems = getSelectableItems();

            // Ensure selectedIndex is valid
            if (selectedIndex >= selectableItems.size()) {
                selectedIndex = 0;
            }

            if (useArrowNavigation) {
                return handleInteractiveInput(selectableItems);
            } else {
                return handleTraditionalInput(selectableItems);
            }

        } catch (UserInterruptException e) {
            // Ctrl+C pressed - perform clean shutdown
            System.out.println("\n" + ConsoleManager.INFO_ICON + " Interrupted - shutting down...");
            performCleanShutdown();
            return false;
        } catch (EndOfFileException e) {
            // EOF (Ctrl+D) - perform clean shutdown
            performCleanShutdown();
            return false;
        } catch (Exception e) {
            displayError("Input error: " + e.getMessage());
            ConsoleManager.waitForEnter();
            return true;
        }
    }

    /**
     * Store for action execution result
     */
    private static class ActionResult {
        boolean shouldContinue;
        MenuItem executedItem;

        ActionResult(boolean shouldContinue, MenuItem executedItem) {
            this.shouldContinue = shouldContinue;
            this.executedItem = executedItem;
        }
    }

    /**
     * Handle interactive arrow key navigation with raw terminal input
     */
    private boolean handleInteractiveInput(List<MenuItem> selectableItems) {
        try {
            // Save current terminal attributes
            Attributes originalAttributes = terminal.getAttributes();
            ActionResult actionResult = null;

            try {
                // Enable raw mode for arrow key detection
                Attributes rawAttributes = new Attributes(originalAttributes);
                rawAttributes.setLocalFlag(Attributes.LocalFlag.ECHO, false);
                rawAttributes.setLocalFlag(Attributes.LocalFlag.ICANON, false);
                rawAttributes.setInputFlag(Attributes.InputFlag.BRKINT, false);
                rawAttributes.setInputFlag(Attributes.InputFlag.INPCK, false);
                rawAttributes.setInputFlag(Attributes.InputFlag.ISTRIP, false);
                rawAttributes.setInputFlag(Attributes.InputFlag.IXON, false);
                rawAttributes.setControlChar(Attributes.ControlChar.VMIN, 1);
                rawAttributes.setControlChar(Attributes.ControlChar.VTIME, 0);
                terminal.setAttributes(rawAttributes);

                actionResult = readKeyInputForAction(selectableItems);

            } finally {
                // Always restore original terminal attributes BEFORE executing any action
                terminal.setAttributes(originalAttributes);
            }

            // Execute action in normal terminal mode
            if (actionResult != null && actionResult.executedItem != null) {
                return executeMenuItem(actionResult.executedItem);
            }

            return actionResult != null ? actionResult.shouldContinue : true;

        } catch (UserInterruptException e) {
            // Re-throw to be handled by caller (will trigger clean shutdown)
            throw e;
        } catch (Exception e) {
            displayError("Navigation error: " + e.getMessage());
            ConsoleManager.waitForEnter();
            return true;
        }
    }

    /**
     * Read and process key input in raw mode, returning action to execute
     */
    private ActionResult readKeyInputForAction(List<MenuItem> selectableItems) throws IOException {
        while (true) {
            int ch = terminal.reader().read();

            if (ch == -1) { // EOF
                return new ActionResult(false, null);
            }

            // Handle Ctrl+C (interrupt)
            if (ch == 3) {
                throw new UserInterruptException("Application interrupted by user");
            }

            // Handle Enter key
            if (ch == 13 || ch == 10) { // CR or LF
                if (selectedIndex >= 0 && selectedIndex < selectableItems.size()) {
                    MenuItem selectedItem = selectableItems.get(selectedIndex);
                    return new ActionResult(true, selectedItem);
                }
                continue;
            }

            // Handle Escape sequences (arrow keys)
            if (ch == 27) { // ESC
                ActionResult arrowResult = handleEscapeSequenceForNavigation(selectableItems);
                if (arrowResult != null) {
                    return arrowResult;
                }
                continue;
            }

            // Handle regular characters (letter shortcuts)
            if (ch >= 32 && ch <= 126) { // Printable ASCII
                char inputChar = (char) ch;
                String input = String.valueOf(inputChar).toLowerCase();

                // Find matching menu item by key
                for (MenuItem item : selectableItems) {
                    if (item.getKey().toLowerCase().equals(input)) {
                        selectedIndex = selectableItems.indexOf(item);
                        return new ActionResult(true, item);
                    }
                }

                // Invalid input - show error briefly (fast feedback)
                System.out.print("\r" + ConsoleManager.DANGER + "Invalid key: " + inputChar + ConsoleManager.RESET);
                try {
                    Thread.sleep(150); // Much faster feedback
                } catch (InterruptedException ignored) {
                }
                System.out.print("\r" + ConsoleManager.CLEAR_LINE);
                displayFooter();
                continue;
            }
        }
    }

    /**
     * Handle escape sequences for arrow keys, returning null for navigation-only
     * actions
     */
    private ActionResult handleEscapeSequenceForNavigation(List<MenuItem> selectableItems) throws IOException {
        int ch1 = terminal.reader().read();
        if (ch1 != '[') {
            return null; // Not an arrow key sequence
        }

        int ch2 = terminal.reader().read();

        switch (ch2) {
            case 'A': // Up arrow
                selectedIndex = selectedIndex > 0 ? selectedIndex - 1 : selectableItems.size() - 1;
                displayMenu();
                return null; // Continue navigation, don't execute action

            case 'B': // Down arrow
                selectedIndex = selectedIndex < selectableItems.size() - 1 ? selectedIndex + 1 : 0;
                displayMenu();
                return null; // Continue navigation, don't execute action

            case 'C': // Right arrow - could be used for submenu navigation
            case 'D': // Left arrow - could be used for going back
                // For now, ignore these
                return null;

            default:
                return null; // Unknown escape sequence
        }
    }

    /**
     * Handle traditional letter-based input
     */
    private boolean handleLetterInput(String input, List<MenuItem> selectableItems) {
        // Find matching menu item by key
        for (MenuItem item : selectableItems) {
            if (item.getKey().toLowerCase().equals(input)) {
                // Update selectedIndex to match this item
                selectedIndex = selectableItems.indexOf(item);
                return executeMenuItem(item);
            }
        }

        // Invalid input
        displayError("Invalid option '" + input + "'. Use arrow keys or type a letter from [brackets].");
        ConsoleManager.waitForEnter();
        return true;
    }

    /**
     * Handle traditional input mode (fallback)
     */
    private boolean handleTraditionalInput(List<MenuItem> selectableItems) {
        try {
            String input = reader.readLine().trim().toLowerCase();
            return handleLetterInput(input, selectableItems);
        } catch (Exception e) {
            displayError("Input error: " + e.getMessage());
            ConsoleManager.waitForEnter();
            return true;
        }
    }

    /**
     * Execute a specific menu item
     */
    private boolean executeMenuItem(MenuItem item) {
        if (item.isExit()) {
            return false; // Signal to exit
        }

        if (item.getAction() != null) {
            // Clear screen and execute action instantly
            ConsoleManager.clearScreen();

            try {
                item.getAction().run();
            } catch (Exception e) {
                displayError("Error executing action: " + e.getMessage());
                ConsoleManager.waitForEnter();
            }

            return true; // Continue menu loop
        }

        return true;
    }

    /**
     * Run the menu loop
     */
    public void run() {
        boolean running = true;
        while (running) {
            displayMenu();
            running = handleInput();
        }
    }

    /**
     * Perform clean shutdown when interrupted or forced to exit
     */
    private static void performCleanShutdown() {
        try {
            ConsoleManager.clearScreen();
            ConsoleManager.printCentered("🎓 Student Management System", ConsoleManager.PRIMARY + ConsoleManager.BOLD);
            ConsoleManager.addSmallSpacing();
            ConsoleManager.printCentered("Application interrupted - cleaning up...", ConsoleManager.MUTED);
            ConsoleManager.addSmallSpacing();

            // Clean up resources
            ConsoleManager.cleanup();

        } catch (Exception e) {
            // Ignore cleanup errors during shutdown
        } finally {
            // Force application termination
            System.exit(0);
        }
    }

    // ===== ENHANCED USER FEEDBACK SYSTEM =====

    /**
     * Display error message with professional styling and context
     */
    public static void displayError(String message) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.ERROR_ICON + " Error: ", ConsoleManager.DANGER);
        ConsoleManager.println(message, ConsoleManager.DANGER);
    }

    /**
     * Display error with suggestion for resolution
     */
    public static void displayError(String message, String suggestion) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.ERROR_ICON + " Error: ", ConsoleManager.DANGER);
        ConsoleManager.println(message, ConsoleManager.DANGER);
        ConsoleManager.print("💡 Suggestion: ", ConsoleManager.MUTED);
        ConsoleManager.println(suggestion, ConsoleManager.WHITE);
    }

    /**
     * Display success message with professional styling
     */
    public static void displaySuccess(String message) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.SUCCESS_ICON + " Success: ", ConsoleManager.SECONDARY);
        ConsoleManager.println(message, ConsoleManager.SECONDARY);
    }

    /**
     * Display success with additional details
     */
    public static void displaySuccess(String message, String details) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.SUCCESS_ICON + " Success: ", ConsoleManager.SECONDARY);
        ConsoleManager.println(message, ConsoleManager.SECONDARY);
        if (details != null && !details.isEmpty()) {
            ConsoleManager.print("📝 Details: ", ConsoleManager.MUTED);
            ConsoleManager.println(details, ConsoleManager.WHITE);
        }
    }

    /**
     * Display warning message with professional styling
     */
    public static void displayWarning(String message) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.WARNING_ICON + " Warning: ", ConsoleManager.ACCENT);
        ConsoleManager.println(message, ConsoleManager.ACCENT);
    }

    /**
     * Display warning with recommended action
     */
    public static void displayWarning(String message, String action) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.WARNING_ICON + " Warning: ", ConsoleManager.ACCENT);
        ConsoleManager.println(message, ConsoleManager.ACCENT);
        ConsoleManager.print("🔧 Recommended: ", ConsoleManager.MUTED);
        ConsoleManager.println(action, ConsoleManager.WHITE);
    }

    /**
     * Display info message with professional styling
     */
    public static void displayInfo(String message) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.INFO_ICON + " Info: ", ConsoleManager.PRIMARY);
        ConsoleManager.println(message, ConsoleManager.PRIMARY);
    }

    /**
     * Display operation progress with context
     */
    public static void displayProgress(String operation, String status) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.LOADING_ICON + " " + operation + ": ", ConsoleManager.PRIMARY);
        ConsoleManager.println(status, ConsoleManager.WHITE);
    }

    /**
     * Display validation error with specific field context
     */
    public static void displayValidationError(String field, String issue, String expected) {
        ConsoleManager.addSmallSpacing();
        ConsoleManager.print(ConsoleManager.ERROR_ICON + " Validation Error: ", ConsoleManager.DANGER);
        ConsoleManager.println(field + " - " + issue, ConsoleManager.DANGER);
        ConsoleManager.print("✓ Expected: ", ConsoleManager.MUTED);
        ConsoleManager.println(expected, ConsoleManager.WHITE);
    }

    /**
     * Display operation result with detailed feedback
     */
    public static void displayOperationResult(boolean success, String operation, String details, String nextStep) {
        if (success) {
            displaySuccess(operation + " completed successfully", details);
            if (nextStep != null && !nextStep.isEmpty()) {
                ConsoleManager.print("➡️ Next: ", ConsoleManager.MUTED);
                ConsoleManager.println(nextStep, ConsoleManager.WHITE);
            }
        } else {
            displayError(operation + " failed", details);
        }
    }

    /**
     * Clear menu items
     */
    public MenuSystem clearItems() {
        menuItems.clear();
        selectedIndex = 0;
        return this;
    }

    /**
     * Enable/disable help display
     */
    public MenuSystem setShowHelp(boolean showHelp) {
        this.showHelp = showHelp;
        return this;
    }

    /**
     * Get LineReader for input operations
     */
    public LineReader getReader() {
        return reader;
    }

    /**
     * Enable or disable arrow key navigation
     */
    public MenuSystem setArrowNavigation(boolean enabled) {
        this.useArrowNavigation = enabled;
        return this;
    }

    /**
     * Reset selection to first item
     */
    public MenuSystem resetSelection() {
        this.selectedIndex = 0;
        return this;
    }

    /**
     * Set the selected index
     */
    public MenuSystem setSelectedIndex(int index) {
        List<MenuItem> selectableItems = getSelectableItems();
        if (index >= 0 && index < selectableItems.size()) {
            this.selectedIndex = index;
        }
        return this;
    }
}
