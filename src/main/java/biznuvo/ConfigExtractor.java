package biznuvo;

import org.yaml.snakeyaml.Yaml;
import picocli.CommandLine;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Callable;

@CommandLine.Command(name = "config-extractor", mixinStandardHelpOptions = true, description = "Extracts configuration from a yaml and property files")
public class ConfigExtractor implements Callable<Integer> {

    @CommandLine.Option(names = "--prop", description = "Specify prop name and yaml path")
    Map<String, String> props;

    @CommandLine.Parameters(description = "List of yaml and property files")
    List<File> files;

    @Override
    public Integer call() throws Exception {
        final var properties = new Properties();

        for (final var file : files) {
            if (!file.exists() || !file.isFile() || !file.canRead()) {
                throw new IllegalArgumentException("File does not exist, is not a file or cannot be read: " + file.getAbsolutePath());
            }

            if (file.getName().endsWith(".properties")) {
                addProperties(properties, file);
            } else if (file.getName().endsWith(".yml") || file.getName().endsWith(".yaml")) {
                addYaml(properties, file, props);
            }
        }

        properties.store(System.out, null);

        return 0;
    }

    private void addProperties(Properties properties, File file) throws IOException {
        properties.load(file.toURI().toURL().openStream());
    }

    private void addYaml(Properties properties, File file, Map<String, String> props) throws IOException {
        final Map<String, Object> yamlMap = new Yaml().load(file.toURI().toURL().openStream());

        for (final var entry : props.entrySet()) {
            final var propName = entry.getKey();
            final var yamlPath = entry.getValue();

            final var valueAtPath = getValueAtPath(yamlMap, yamlPath);

            if (valueAtPath != null) {
                properties.put(propName, valueAtPath.toString());
            }
        }
    }

    private Object getValueAtPath(final Object mapOrObject, final String path) {
        if (mapOrObject == null || path == null || path.isEmpty()) {
            return null;
        }

        // Split the path by dots
        final var keys = path.split("\\.");
        final var pathKeys = new ArrayDeque<>(List.of(keys));

        var current = mapOrObject;

        while (!pathKeys.isEmpty()) {
            final var key = pathKeys.removeFirst();

            if (current instanceof Map<?, ?> map) {
                current = getValueFromMap(map, key);
            } else {
                return null;
            }
        }

        return current;
    }

    private Object getValueFromMap(Map<?,?> map, Object key) {
        final var flatKey = createFlatKey(key);

        for (final var entry : map.entrySet()) {
            if (flatKey.equals(createFlatKey(entry.getKey()))) {
                return entry.getValue();
            }
        }

        return null;
    }

    private Object createFlatKey(final Object key) {
        var result = key.toString().toLowerCase();
        result = result.replaceAll("[-_]", "");
        return result;
    }

    public static void main(String[] args) {
        System.exit(new CommandLine(new ConfigExtractor()).execute(args));
    }

}
