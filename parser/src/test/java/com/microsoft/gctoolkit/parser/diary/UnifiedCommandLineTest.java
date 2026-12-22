// Copyright (c) Microsoft Corporation.
// Licensed under the MIT License.
package com.microsoft.gctoolkit.parser.diary;

import com.microsoft.gctoolkit.io.SingleGCLogFile;
import com.microsoft.gctoolkit.jvm.UnifiedJavaVirtualMachine;
import com.microsoft.gctoolkit.parser.jvm.UnifiedDiarizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnifiedCommandLineTest {

    @Test
    void exposesOnlyJvmArgumentsThroughTheJvm(@TempDir Path directory) throws IOException {
        String arguments = "-Xms24m -Xmx96m -XX:+UseG1GC -Dtest=hello  world -Xlog:gc*,arguments";
        Path log = directory.resolve("gc.log");
        Files.write(log, List.of(
                "[0.006s][info][arguments] VM Arguments:",
                "[0.006s][info][arguments] jvm_args: " + arguments + " ",
                "[0.006s][info][arguments] java_command: Main --verbose",
                "[0.011s][info][gc       ] Using G1"));

        UnifiedJavaVirtualMachine jvm = new UnifiedJavaVirtualMachine();
        assertEquals("", jvm.getCommandLine());
        assertTrue(jvm.accepts(new SingleGCLogFile(log)));
        assertEquals(arguments, jvm.getCommandLine());
        assertTrue(jvm.isG1GC());
    }

    @Test
    void preservesArgumentOrderAndBracketsWithPaddedDecorators() {
        UnifiedDiarizer diarizer = new UnifiedDiarizer();
        String arguments = "-Ditems=[one,two] -Xmx64m -Xmx128m";
        diarizer.diarize("[0.012s][info ][arguments  ] jvm_args: " + arguments);
        assertEquals(arguments, diarizer.getCommandLine());
    }

    @Test
    void ignoresOtherMessagesAndMissingArguments() {
        UnifiedDiarizer diarizer = new UnifiedDiarizer();
        diarizer.diarize("[0.001s][info][arguments] java_command: Main jvm_args: -Xmx32m");
        diarizer.diarize("[0.002s][info][arguments] jvm_args:");
        diarizer.diarize("[0.003s][info][gc] jvm_args: -Xmx64m");
        diarizer.diarize("[0.004s][info][gc] Using G1");
        assertEquals("", diarizer.getCommandLine());
    }
}
