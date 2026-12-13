package org.btik.espidf.project.generator.toolchain;

import org.btik.espidf.project.generator.toolchain.IdfToolchainCombBox.FailedScript;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FailedScriptTest {
    @Rule
    public final TemporaryFolder temp = new TemporaryFolder();

    @Test
    public void retriesAfterScriptAppearsOrPathChanges() throws Exception {
        Path script = temp.getRoot().toPath().resolve("export.sh");
        FailedScript missing = FailedScript.capture(script.toString());
        assertTrue(missing.unchanged(script.toString()));
        assertFalse(missing.unchanged(script.resolveSibling("other.sh").toString()));
        Files.createFile(script);
        assertFalse(missing.unchanged(script.toString()));
    }

    @Test
    public void retriesAfterTimestampOrSizeChanges() throws Exception {
        Path script = temp.newFile("export.sh").toPath();
        FailedScript failed = FailedScript.capture(script.toString());
        assertTrue(failed.unchanged(script.toString()));
        FileTime original = Files.getLastModifiedTime(script);
        Files.setLastModifiedTime(script, FileTime.fromMillis(original.toMillis() + 5000));
        assertFalse(failed.unchanged(script.toString()));
        Files.writeString(script, "fixed");
        Files.setLastModifiedTime(script, original);
        assertFalse(failed.unchanged(script.toString()));
    }
}
