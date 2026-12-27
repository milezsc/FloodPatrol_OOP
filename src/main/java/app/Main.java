package app;

import game.GameController;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.InvocationTargetException;
import model.Level;
import ui.ConsoleUI;

/**
 * Starts FloodPatrol. It tries the JavaFX window first and falls back to the console.
 *
 * The JavaFX class is loaded by name, so this class (and the console game) still works
 * when JavaFX is not installed.
 *
 * Options: --console (skip the window), --level=N (start on level N), --all (rescue everyone), --help.
 */
public final class Main {
    private static final String JAVAFX_APP = "ui.FloodPatrolApp";
    private static final String CONSOLE_FLAG = "--console";
    private static final String LEVEL_FLAG = "--level=";
    private static final String FULL_RESCUE_FLAG = "--all";

    private Main() {
    }

    public static void main(String[] args) {
        boolean consoleOnly = false;
        boolean fullRescue = false;
        int level = 1;
        for (String arg : args) {
            if (arg.equals("--help") || arg.equals("-h")) {
                printUsage();
                return;
            } else if (arg.equals(CONSOLE_FLAG)) {
                consoleOnly = true;
            } else if (arg.equals(FULL_RESCUE_FLAG)) {
                fullRescue = true;
            } else if (arg.startsWith(LEVEL_FLAG)) {
                level = parseLevel(arg.substring(LEVEL_FLAG.length()));
            } else {
                System.err.println("Unknown option: " + arg);
                printUsage();
                return;
            }
        }

        if (!consoleOnly && tryJavaFx(args)) {
            return;
        }
        new ConsoleUI(new GameController(level, fullRescue), System.in, System.out).run();
    }

    /** Returns true if the JavaFX window ran. Returns false if it could not start. */
    private static boolean tryJavaFx(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("No screen found. Starting console mode.");
            return false;
        }
        try {
            Class<?> app = Class.forName(JAVAFX_APP);
            app.getMethod("launchApp", String[].class).invoke(null, (Object) args);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            System.out.println("JavaFX was not found. Starting console mode.");
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            System.out.println("The JavaFX window could not start (" + cause + "). Starting console mode.");
        } catch (ReflectiveOperationException | RuntimeException e) {
            System.out.println("The JavaFX window could not start (" + e + "). Starting console mode.");
        }
        return false;
    }

    private static int parseLevel(String text) {
        try {
            int number = Integer.parseInt(text);
            if (number >= 1 && number <= Level.count()) {
                return number;
            }
        } catch (NumberFormatException e) {
            // fall through to the message below
        }
        System.err.println("Level must be a number from 1 to " + Level.count() + ". Using level 1.");
        return 1;
    }

    private static void printUsage() {
        System.out.println("FloodPatrol");
        System.out.println("  --console   play in the console, even if JavaFX is installed");
        System.out.println("  --level=N   start on level N (1 to " + Level.count() + ")");
        System.out.println("  --all       rescue every resident with a longer, slower-flood challenge");
        System.out.println("  --help      show this message");
    }
}
