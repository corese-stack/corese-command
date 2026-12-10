package fr.inria.corese.command.utils.wrapper;

import picocli.CommandLine;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Version provider for dynamic version information */
public class CoreseVersionProvider implements CommandLine.IVersionProvider {

    // Fallback version of Corese-Command
    private static final String FALLBACK_VERSION = "4.6.2";
    public static final String COMMAND_VERSION = loadCommandVersion();

    private static String loadCommandVersion() {
        try (InputStream in =
                CoreseVersionProvider.class.getResourceAsStream("/corese-command.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String version = props.getProperty("version");
                if (version != null && !version.isBlank()) {
                    return version.trim();
                }
            }
        } catch (IOException ignored) {
            // Fallback to hardcoded version
        }
        String implVersion = CoreseVersionProvider.class.getPackage().getImplementationVersion();
        return (implVersion != null && !implVersion.isBlank()) ? implVersion : FALLBACK_VERSION;
    }

    @Override
    public String[] getVersion() {
        return new String[] {
            COMMAND_VERSION, "Based on: " + getCoreVersion()
        };
    }

    /**
     * Get the version of the core library.
     * 
     * Format example: "Corese-Core 4.6.2"
     *
     * @return the version string of the core library
     */
    protected String getCoreVersion() {
        return "Corese-Core " + fr.inria.corese.core.util.CoreseInfo.getVersion();
    }

    /**
     * Get the version of Corese-Command
     *
     * @return the version of Corese-Command
     */
    public static String getCommandVersion() {
        return COMMAND_VERSION;
    }
}
