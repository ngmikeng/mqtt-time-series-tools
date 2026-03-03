package com.mntools.mqttsuite.broker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.mntools.mqttsuite.shared.model.SimulatorProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Persist/load SimulatorProfile as JSON to ~/.mqttsuite/profiles/
 */
public class ProfileService {

    private static final Logger LOG = LoggerFactory.getLogger(ProfileService.class);
    private static final Path PROFILES_DIR = Path.of(System.getProperty("user.home"), ".mqttsuite", "profiles");

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public ProfileService() {
        try {
            Files.createDirectories(PROFILES_DIR);
        } catch (IOException e) {
            LOG.error("Failed to create profiles directory", e);
        }
    }

    public void save(SimulatorProfile profile) throws IOException {
        File file = PROFILES_DIR.resolve(profile.getProfileName() + ".json").toFile();
        mapper.writeValue(file, profile);
        LOG.info("Saved profile: {}", profile.getProfileName());
    }

    public SimulatorProfile load(String profileName) throws IOException {
        File file = PROFILES_DIR.resolve(profileName + ".json").toFile();
        return mapper.readValue(file, SimulatorProfile.class);
    }

    public List<String> listProfiles() {
        File dir = PROFILES_DIR.toFile();
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null) return new ArrayList<>();

        List<String> names = new ArrayList<>();
        for (File f : files) {
            String name = f.getName();
            names.add(name.substring(0, name.length() - 5)); // strip .json
        }
        return names;
    }

    public void delete(String profileName) throws IOException {
        Path file = PROFILES_DIR.resolve(profileName + ".json");
        Files.deleteIfExists(file);
        LOG.info("Deleted profile: {}", profileName);
    }
}
