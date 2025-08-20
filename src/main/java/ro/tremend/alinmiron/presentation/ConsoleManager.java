package ro.***REMOVED***.alinmiron.presentation;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.terminal.Size;

import org.jline.utils.WCWidth;

/**
 * Core console management with ANSI styling and terminal control.
 * Powered by JLine 3 for enhanced CLI capabilities.
 * Provides comprehensive terminal management and visual formatting.
 */
public class ConsoleManager {

    // ===== JLINE TERMINAL MANAGEMENT =====

    private static Terminal terminal;
    private static boolean terminalInitialized = false;
    private static ScheduledExecutorService resizeDetector;
    private static Runnable onResizeCallback;
    private static Size lastKnownSize;

    // ANSI Color Codes - Professional Palette
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";
    public static final String ITALIC = "\u001B[3m";
    public static final String UNDERLINE = "\u001B[4m";

    // Enhanced Color Palette

    // Brand Colors (Professional Blue/Green Scheme)
    public static final String PRIMARY = "\u001B[38;2;0;123;255m"; // Bright Blue
    public static final String SECONDARY = "\u001B[38;2;40;167;69m"; // Success Green
    public static final String ACCENT = "\u001B[38;2;255;193;7m"; // Warning Yellow
    public static final String DANGER = "\u001B[38;2;220;53;69m"; // Error Red
    public static final String MUTED = "\u001B[38;2;108;117;125m"; // Muted Gray
    public static final String BACKGROUND = "\u001B[48;2;33;37;41m"; // Dark Background

    // Enhanced Styling
    public static final String GRADIENT_START = "\u001B[38;2;59;130;246m"; // Blue gradient start
    public static final String GRADIENT_END = "\u001B[38;2;147;51;234m"; // Purple gradient end
    public static final String HIGHLIGHT = "\u001B[48;2;37;99;235;38;2;255;255;255m"; // Blue bg + white text
    public static final String SUBTLE = "\u001B[38;2;156;163;175m"; // Subtle gray
    public static final String VIBRANT = "\u001B[1;38;2;236;72;153m"; // Vibrant pink

    // Text Colors
    public static final String WHITE = "\u001B[97m";
    public static final String BLACK = "\u001B[30m";
    public static final String GRAY = "\u001B[90m";
    public static final String LIGHT_GRAY = "\u001B[37m";

    // Background Colors
    public static final String BG_PRIMARY = "\u001B[48;2;0;123;255m";
    public static final String BG_SUCCESS = "\u001B[48;2;40;167;69m";
    public static final String BG_WARNING = "\u001B[48;2;255;193;7m";
    public static final String BG_DANGER = "\u001B[48;2;220;53;69m";

    // Terminal Control Sequences
    public static final String CLEAR_SCREEN = "\u001B[2J";
    public static final String CLEAR_LINE = "\u001B[2K";
    public static final String CURSOR_HOME = "\u001B[H";
    public static final String CURSOR_HIDE = "\u001B[?25l";
    public static final String CURSOR_SHOW = "\u001B[?25h";
    public static final String SAVE_CURSOR = "\u001B[s";
    public static final String RESTORE_CURSOR = "\u001B[u";

    // ===== STANDARDIZED ICON SYSTEM =====

    // Status Icons
    public static final String SUCCESS_ICON = "✅";
    public static final String ERROR_ICON = "❌";
    public static final String WARNING_ICON = "⚠️";
    public static final String INFO_ICON = "ℹ️";
    public static final String LOADING_ICON = "⏳";

    // Navigation Icons
    public static final String ARROW_RIGHT = "→";
    public static final String ARROW_LEFT = "←";
    public static final String ARROW_UP = "↑";
    public static final String ARROW_DOWN = "↓";
    public static final String BULLET = "•";
    public static final String CHECKMARK = "✓";

    // Action Icons (User Operations)
    public static final String ADD_ICON = "➕";
    public static final String EDIT_ICON = "✏️";
    public static final String DELETE_ICON = "🗑️";
    public static final String SEARCH_ICON = "🔍";
    public static final String LIST_ICON = "📋";
    public static final String SETTINGS_ICON = "⚙️";

    // Data Management Icons
    public static final String EXPORT_ICON = "📤";
    public static final String IMPORT_ICON = "📥";
    public static final String FILE_ICON = "📄";
    public static final String FILTER_ICON = "🔽";
    public static final String PREVIEW_ICON = "👁️";

    // Statistics & Analytics Icons
    public static final String STATS_ICON = "📊";
    public static final String CHART_ICON = "📈";
    public static final String TARGET_ICON = "🎯";
    public static final String TROPHY_ICON = "🏆";
    public static final String STAR_ICON = "⭐";

    // Category & Domain Icons
    public static final String STUDENTS_ICON = "👥";
    public static final String EDUCATION_ICON = "🎓";
    public static final String AGE_ICON = "🎂";
    public static final String HELP_ICON = "❓";
    public static final String QUIT_ICON = "←";

    // Performance Level Icons
    public static final String EXCELLENT_ICON = "⭐";
    public static final String GOOD_ICON = "✅";
    public static final String SATISFACTORY_ICON = "✔️";
    public static final String NEEDS_WORK_ICON = "⚠️";
    public static final String FAILING_ICON = "❌";

    // Age Group Icons
    public static final String TEEN_ICON = "👶";
    public static final String YOUNG_ADULT_ICON = "👤";
    public static final String ADULT_ICON = "👨";
    public static final String SENIOR_ICON = "👴";

    // System Icons
    public static final String TOTAL_ICON = "📊";
    public static final String AVERAGE_ICON = "📊";
    public static final String RANGE_ICON = "📉";
    public static final String LOCATION_ICON = "📍";
    public static final String DATABASE_ICON = "💾";

    // UI Enhancement Icons
    public static final String KEYBOARD_ICON = "⌨️";
    public static final String MOUSE_ICON = "🖱️";
    public static final String LIGHTNING_ICON = "⚡";
    public static final String DOOR_ICON = "🚪";
    public static final String COMPASS_ICON = "🧭";
    public static final String CROSS = "✗";
    public static final String STAR = "★";
    public static final String LOADING = "⟳";

    private static int terminalWidth = 120;
    private static int terminalHeight = 30;

    static {
        initializeTerminal();
    }

    /**
     * Clear the entire screen and position cursor at home
     */
    public static void clearScreen() {
        System.out.print(CLEAR_SCREEN + CURSOR_HOME);
        System.out.flush();
    }

    /**
     * Clear the current line
     */
    public static void clearLine() {
        System.out.print("\r" + CLEAR_LINE);
        System.out.flush();
    }

    /**
     * Move cursor to specific position (1-indexed)
     */
    public static void moveCursor(int row, int col) {
        System.out.printf("\u001B[%d;%dH", row, col);
        System.out.flush();
    }

    /**
     * Hide cursor for smooth animations
     */
    public static void hideCursor() {
        System.out.print(CURSOR_HIDE);
        System.out.flush();
    }

    /**
     * Show cursor for user input
     */
    public static void showCursor() {
        System.out.print(CURSOR_SHOW);
        System.out.flush();
    }

    /**
     * Print with professional styling
     */
    public static void print(String text, String style) {
        System.out.print(style + text + RESET);
    }

    /**
     * Print line with professional styling
     */
    public static void println(String text, String style) {
        System.out.println(style + text + RESET);
    }

    /**
     * Print centered text with styling
     */
    public static void printCentered(String text, String style) {
        int padding = Math.max(0, (terminalWidth - getDisplayWidth(text)) / 2);
        System.out.print(" ".repeat(padding));
        println(text, style);
    }

    /**
     * Create a horizontal line separator
     */
    public static void printSeparator(String character, String style) {
        println(character.repeat(terminalWidth), style);
    }

    /**
     * Print a box around text with professional styling
     */
    public static void printBox(String[] lines, String borderStyle, String textStyle) {
        int maxWidth = 0;
        for (String line : lines) {
            maxWidth = Math.max(maxWidth, getDisplayWidth(line));
        }

        int boxWidth = maxWidth + 4; // 2 spaces padding on each side
        String topBorder = "┌" + "─".repeat(boxWidth - 2) + "┐";
        String bottomBorder = "└" + "─".repeat(boxWidth - 2) + "┘";

        println(topBorder, borderStyle);

        for (String line : lines) {
            String padding = " ".repeat(maxWidth - getDisplayWidth(line));
            print("│ ", borderStyle);
            print(line + padding, textStyle);
            println(" │", borderStyle);
        }

        println(bottomBorder, borderStyle);
    }

    /**
     * Initialize JLine terminal for enhanced CLI capabilities
     */
    public static void initializeTerminal() {
        if (!terminalInitialized) {
            try {
                terminal = TerminalBuilder.builder()
                        .system(true)
                        .build();

                // Update cached dimensions
                terminalWidth = terminal.getWidth();
                terminalHeight = terminal.getHeight();
                lastKnownSize = new Size(terminalWidth, terminalHeight);

                // Start resize detection
                startResizeDetection();

                // Add shutdown hook to cleanup terminal
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    cleanup();
                }));

                terminalInitialized = true;

            } catch (IOException e) {
                System.err.println("Failed to initialize JLine terminal: " + e.getMessage());
                // Fallback to defaults
                terminalWidth = 120;
                terminalHeight = 30;
            }
        }
    }

    /**
     * Get the JLine terminal instance
     */
    public static Terminal getTerminal() {
        if (!terminalInitialized) {
            initializeTerminal();
        }
        return terminal;
    }

    /**
     * Update terminal size (JLine handles this automatically)
     */
    public static void updateTerminalSize() {
        if (terminal != null) {
            terminalWidth = terminal.getWidth();
            terminalHeight = terminal.getHeight();
        }
    }

    /**
     * Strip ANSI codes from text for length calculation
     */
    private static String stripAnsiCodes(String text) {
        return text.replaceAll("\u001B\\[[;\\d]*m", "");
    }

    /**
     * Calculate actual display width accounting for ANSI codes and emojis
     */
    public static int getDisplayWidth(String text) {
        String stripped = stripAnsiCodes(text);
        return calculateVisualWidth(stripped);
    }

    /**
     * Debug method to show character counts and visual representation
     */
    public static void debugDisplayWidth(String text) {
        String stripped = stripAnsiCodes(text);
        int stringLength = stripped.length();
        int calculatedWidth = calculateVisualWidth(stripped);

        System.out.println("DEBUG: '" + stripped + "'");
        System.out.println("String length: " + stringLength);
        System.out.println("Calculated width: " + calculatedWidth);
        System.out.println("Terminal width: " + terminalWidth);
        System.out.println("---");
    }

    /**
     * Get terminal dimensions (dynamic with JLine)
     */
    public static int getTerminalWidth() {
        if (terminal != null) {
            return terminal.getWidth();
        }
        return terminalWidth; // Fallback to cached value
    }

    public static int getTerminalHeight() {
        if (terminal != null) {
            return terminal.getHeight();
        }
        return terminalHeight; // Fallback to cached value
    }

    // ===== PERSISTENT HEADER SYSTEM =====

    private static String currentLocation = "Main Menu";
    private static String databaseStatus = "Connected";

    /**
     * Update current location (no immediate display)
     */
    public static void setCurrentLocation(String location) {
        currentLocation = location;
    }

    /**
     * Update database status (no immediate display)
     */
    public static void setDatabaseStatus(String status) {
        databaseStatus = status;
    }

    /**
     * Display persistent header for all menus
     */
    public static void showPersistentHeader() {
        // Clear screen first
        clearScreen();

        // Create header content
        String locationText = "📍 " + currentLocation;
        String statusText = "💾 " + databaseStatus;
        String separator = " | ";

        // Top border
        printSeparator("═", PRIMARY);

        // Header content line with proper emoji padding
        String rawContent = locationText + separator + statusText;
        int actualContentWidth = getDisplayWidth(rawContent);
        int availableSpace = terminalWidth - 4; // 4 for the borders ║ on each side
        int totalSpacePadding = Math.max(0, availableSpace - actualContentWidth);
        int leftSpacePadding = totalSpacePadding / 2;
        int rightSpacePadding = totalSpacePadding - leftSpacePadding;

        String paddedContent = " ".repeat(leftSpacePadding) + rawContent + " ".repeat(rightSpacePadding);
        println("║" + paddedContent + "║", PRIMARY + BOLD);

        // Bottom border
        printSeparator("═", PRIMARY);

        System.out.println(); // Space after header
    }

    /**
     * Show simple header without full decoration (for sub-menus)
     */
    public static void showSimpleHeader() {
        clearScreen();

        String headerLine = "📍 " + currentLocation + " | 💾 " + databaseStatus;
        printCentered(headerLine, PRIMARY + BOLD);
        printSeparator("─", MUTED);
        System.out.println();
    }

    /**
     * Legacy method for compatibility - now uses persistent header
     */
    public static void showStatusBar() {
        showPersistentHeader();
    }

    /**
     * Legacy method for compatibility
     */
    public static void clearStatusBar() {
        // Nothing to clear - persistent header handles this
    }

    // ===== TOAST NOTIFICATION SYSTEM =====

    private static boolean toastActive = false;

    /**
     * Show success toast notification
     */
    public static void showSuccessToast(String message) {
        showToast("✅ " + message, SECONDARY + BOLD, 2000);
    }

    /**
     * Show error toast notification
     */
    public static void showErrorToast(String message) {
        showToast("❌ " + message, DANGER + BOLD, 3000);
    }

    /**
     * Show info toast notification
     */
    public static void showInfoToast(String message) {
        showToast("ℹ️ " + message, PRIMARY + BOLD, 2000);
    }

    /**
     * Show warning toast notification
     */
    public static void showWarningToast(String message) {
        showToast("⚠️ " + message, ACCENT + BOLD, 2500);
    }

    /**
     * Internal toast display method - immediate and visible
     */
    private static void showToast(String message, String style, int duration) {
        if (toastActive)
            return; // Skip if toast already showing

        toastActive = true;

        try {
            // Simple, immediate toast display
            System.out.println();

            // Create toast box with padding
            String content = " " + message + " ";

            // Calculate visual width (accounting for emojis taking 2 spaces)
            int visualWidth = calculateVisualWidth(content);
            String border = "═".repeat(visualWidth);

            // Display toast immediately
            println("╔" + border + "╗", style);
            println("║" + content + "║", style);
            println("╚" + border + "╝", style);

            System.out.println();

            // Brief pause to let user see it
            try {
                Thread.sleep(200); // Much faster feedback
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        } finally {
            toastActive = false;
        }
    }

    /**
     * Calculate visual width of string using JLine's proper Unicode width
     * calculation
     */
    private static int calculateVisualWidth(String text) {
        int width = 0;
        int length = text.length();

        for (int i = 0; i < length;) {
            int codePoint = text.codePointAt(i);
            int charWidth = WCWidth.wcwidth(codePoint);

            // WCWidth returns -1 for control chars, 0 for combining chars,
            // 1 for normal chars, 2 for wide chars (like emojis)
            if (charWidth >= 0) {
                width += charWidth;
            }

            // Move to next character (handling surrogate pairs)
            i += Character.charCount(codePoint);
        }

        return width;
    }

    // ===== RESPONSIVE LAYOUT UTILITIES =====

    /**
     * Start background resize detection
     */
    private static void startResizeDetection() {
        if (resizeDetector != null) {
            resizeDetector.shutdown();
        }

        resizeDetector = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ConsoleManager-ResizeDetector");
            t.setDaemon(true);
            return t;
        });

        resizeDetector.scheduleAtFixedRate(() -> {
            if (terminal != null) {
                Size currentSize = terminal.getSize();
                if (lastKnownSize == null ||
                        currentSize.getColumns() != lastKnownSize.getColumns() ||
                        currentSize.getRows() != lastKnownSize.getRows()) {

                    lastKnownSize = currentSize;
                    terminalWidth = currentSize.getColumns();
                    terminalHeight = currentSize.getRows();

                    // Trigger resize callback if set
                    if (onResizeCallback != null) {
                        try {
                            onResizeCallback.run();
                        } catch (Exception e) {
                            // Ignore callback errors
                        }
                    }
                }
            }
        }, 100, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * Set a callback to run when terminal is resized
     */
    public static void setOnResizeCallback(Runnable callback) {
        onResizeCallback = callback;
    }

    /**
     * Get responsive layout breakpoints
     */
    public static LayoutSize getLayoutSize() {
        int width = getTerminalWidth();

        if (width >= 120) {
            return LayoutSize.EXTRA_LARGE;
        } else if (width >= 100) {
            return LayoutSize.LARGE;
        } else if (width >= 80) {
            return LayoutSize.MEDIUM;
        } else if (width >= 60) {
            return LayoutSize.SMALL;
        } else {
            return LayoutSize.EXTRA_SMALL;
        }
    }

    /**
     * Get adaptive column count based on terminal width
     */
    public static int getAdaptiveColumns() {
        LayoutSize size = getLayoutSize();
        switch (size) {
            case EXTRA_LARGE:
                return 6;
            case LARGE:
                return 5;
            case MEDIUM:
                return 4;
            case SMALL:
                return 3;
            case EXTRA_SMALL:
                return 2;
            default:
                return 3;
        }
    }

    /**
     * Get adaptive padding based on terminal width
     */
    public static int getAdaptivePadding() {
        LayoutSize size = getLayoutSize();
        switch (size) {
            case EXTRA_LARGE:
                return 8;
            case LARGE:
                return 6;
            case MEDIUM:
                return 4;
            case SMALL:
                return 2;
            case EXTRA_SMALL:
                return 1;
            default:
                return 2;
        }
    }

    /**
     * Print text with responsive padding
     */
    public static void printResponsive(String text, String style) {
        int padding = getAdaptivePadding();
        String paddedText = " ".repeat(padding) + text;
        println(paddedText, style);
    }

    /**
     * Print centered text with responsive width consideration
     */
    public static void printCenteredResponsive(String text, String style) {
        int maxWidth = getTerminalWidth();
        LayoutSize size = getLayoutSize();

        // Use smaller content width on very wide screens
        int contentWidth = size == LayoutSize.EXTRA_LARGE ? Math.min(maxWidth - 20, 100) : maxWidth - 4;

        if (contentWidth <= 0) {
            println(text, style);
            return;
        }

        int padding = Math.max(0, (maxWidth - contentWidth) / 2);
        String centeredText = " ".repeat(padding) + text;
        println(centeredText, style);
    }

    /**
     * Check if terminal is wide enough for feature
     */
    public static boolean isWideEnoughFor(LayoutFeature feature) {
        LayoutSize size = getLayoutSize();
        switch (feature) {
            case SIDE_BY_SIDE_PANELS:
                return size.ordinal() >= LayoutSize.LARGE.ordinal();
            case EXTENDED_TABLES:
                return size.ordinal() >= LayoutSize.MEDIUM.ordinal();
            case FULL_HELP_TEXT:
                return size.ordinal() >= LayoutSize.MEDIUM.ordinal();
            case DETAILED_BORDERS:
                return size.ordinal() >= LayoutSize.SMALL.ordinal();
            default:
                return true;
        }
    }

    /**
     * Clean up responsive layout resources
     */
    public static void cleanup() {
        if (resizeDetector != null) {
            resizeDetector.shutdown();
            try {
                resizeDetector.awaitTermination(1, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        if (terminal != null) {
            try {
                showCursor();
                terminal.close();
            } catch (Exception e) {
                // Ignore cleanup errors
            } finally {
                terminalInitialized = false;
            }
        }
    }

    /**
     * Layout size enumeration for responsive design
     */
    public enum LayoutSize {
        EXTRA_SMALL, // < 60 cols
        SMALL, // 60-79 cols
        MEDIUM, // 80-99 cols
        LARGE, // 100-119 cols
        EXTRA_LARGE // 120+ cols
    }

    /**
     * Layout features that require minimum terminal widths
     */
    public enum LayoutFeature {
        SIDE_BY_SIDE_PANELS,
        EXTENDED_TABLES,
        FULL_HELP_TEXT,
        DETAILED_BORDERS
    }

    /**
     * Create bordered text with enhanced styling
     */
    public static void printBorderedText(String text, String borderStyle, String textStyle) {
        int width = Math.min(getTerminalWidth() - 4, text.length() + 4);
        String border = "─".repeat(width);

        println("┌" + border + "┐", borderStyle);
        println("│ " + text + " ".repeat(width - text.length() - 1) + "│",
                borderStyle + textStyle);
        println("└" + border + "┘", borderStyle);
    }

    /**
     * Wait for user to press Enter before continuing
     */
    public static void waitForEnter() {
        System.out.println();
        print("Press Enter to continue...", MUTED);
        try {
            if (terminal != null) {
                terminal.reader().read();
            } else {
                // Fallback for when terminal is not available
                System.in.read();
            }
        } catch (Exception e) {
            // Ignore errors, just continue
        }
        System.out.println();
    }

    /**
     * Wait for user input with custom message
     */
    public static void waitForEnter(String message) {
        System.out.println();
        print(message, MUTED);
        try {
            if (terminal != null) {
                terminal.reader().read();
            } else {
                System.in.read();
            }
        } catch (Exception e) {
            // Ignore errors, just continue
        }
        System.out.println();
    }

    // ===== STANDARDIZED SPACING UTILITIES =====

    /**
     * Add small vertical spacing (1 line)
     */
    public static void addSmallSpacing() {
        System.out.println();
    }

    /**
     * Add medium vertical spacing (2 lines) - for section breaks
     */
    public static void addMediumSpacing() {
        System.out.println();
        System.out.println();
    }

    /**
     * Add large vertical spacing (3 lines) - for major section breaks
     */
    public static void addLargeSpacing() {
        System.out.println();
        System.out.println();
        System.out.println();
    }

    /**
     * Print section header with consistent spacing
     */
    public static void printSectionHeader(String title, String style) {
        addMediumSpacing();
        printCentered(title, style);
        addSmallSpacing();
    }

    /**
     * Print subsection header with consistent spacing
     */
    public static void printSubsectionHeader(String title, String style) {
        addSmallSpacing();
        printCentered(title, style);
        addSmallSpacing();
    }

    /**
     * Print summary line with consistent spacing
     */
    public static void printSummary(String label, String value, String labelStyle, String valueStyle) {
        addSmallSpacing();
        print(label, labelStyle);
        println(value, valueStyle);
    }

    /**
     * Print operation result with consistent spacing and formatting
     */
    public static void printOperationResult(boolean success, String message) {
        addSmallSpacing();
        if (success) {
            print("✅ ", SECONDARY);
            println(message, WHITE);
        } else {
            print("❌ ", DANGER);
            println(message, DANGER);
        }
    }

}
