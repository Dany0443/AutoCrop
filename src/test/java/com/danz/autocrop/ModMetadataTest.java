package com.danz.autocrop;

import com.google.gson.JsonObject;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class ModMetadataTest {
    private JsonObject ownMetadata() throws Exception {
        try (var reader = new InputStreamReader(getClass().getResourceAsStream("/fabric.mod.json"))) {
            return new Gson().fromJson(reader, JsonObject.class);
        }
    }

    @Test
    void declaredDependencyIdsMatchTheActualInstalledLibraries() throws Exception {
        Set<String> libraryIds = new HashSet<>();
        var resources = getClass().getClassLoader().getResources("fabric.mod.json");
        while (resources.hasMoreElements()) {
            try (var reader = new InputStreamReader(resources.nextElement().openStream())) {
                String id = new Gson().fromJson(reader, JsonObject.class).get("id").getAsString();
                if (Set.of("fabric", "fabric-api", "cloth-config", "cloth-config2", "modmenu").contains(id)) {
                    libraryIds.add(id);
                }
            }
        }
        assertEquals(3, libraryIds.size(), "Fabric API, Cloth Config and ModMenu must be on the test classpath");
        var dependencies = ownMetadata().getAsJsonObject("depends");
        for (String id : libraryIds) assertTrue(dependencies.has(id), "Missing actual dependency id: " + id);
    }

    @Test
    void packagedClassesAndTestsUseTheDeclaredRuntimeJavaVersion() throws Exception {
        int runtime = Integer.parseInt(ownMetadata().getAsJsonObject("depends").get("java").getAsString().substring(2));
        assertEquals(runtime, Runtime.version().feature(), "Tests must execute on the player's Java version");
        try (var input = new java.io.DataInputStream(AutoCropConfig.class.getResourceAsStream("AutoCropConfig.class"))) {
            assertEquals(0xCAFEBABE, input.readInt());
            input.readUnsignedShort();
            assertEquals(44 + runtime, input.readUnsignedShort(), "Mod bytecode must match the declared Java requirement");
        }
    }
}
