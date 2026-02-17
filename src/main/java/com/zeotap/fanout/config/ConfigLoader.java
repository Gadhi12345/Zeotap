package com.zeotap.fanout.config;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConfigLoader {
    public static AppConfig load(String configPath) {
        try {
            Yaml yaml = new Yaml(new Constructor(AppConfig.class, new LoaderOptions()));
            try (InputStream in = Files.newInputStream(Paths.get(configPath))) {
                return yaml.load(in);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
}
