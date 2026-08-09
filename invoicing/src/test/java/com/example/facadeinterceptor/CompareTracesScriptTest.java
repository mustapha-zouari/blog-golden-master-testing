package com.example.facadeinterceptor;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CompareTracesScriptTest {

    @TempDir
    Path tempDir;

    @Test
    void scriptReportsCompatibleTraces() throws IOException, InterruptedException {
        Path golden = Files.createDirectories(tempDir.resolve("golden"));
        Path candidate = Files.createDirectories(tempDir.resolve("candidate"));
        Path report = tempDir.resolve("report.html");

        String goldenTrace = orderTrace("Ada Lovelace");

        String candidateTrace = goldenTrace.replace("2026-08-04T10:00:00Z", "2026-08-04T11:00:00Z");
        Files.writeString(golden.resolve("a.json"), goldenTrace);
        Files.writeString(candidate.resolve("b.json"), candidateTrace);

        Process process = new ProcessBuilder("python3", "scripts/compare_traces.py", golden.toString(), candidate.toString(), report.toString())
                .directory(Path.of("..").toFile())
                .redirectErrorStream(true)
                .start();

        String output = new String(process.getInputStream().readAllBytes());

        assertThat(process.waitFor()).as(output).isZero();
        assertThat(Files.readString(report))
                .contains("Golden Master Comparison Report")
                .contains("PASSED")
                .contains("No critical differences detected.");
    }

    @Test
    void scriptFailsWhenCandidateTraceRegresses() throws IOException, InterruptedException {
        Path golden = Files.createDirectories(tempDir.resolve("golden-regression"));
        Path candidate = Files.createDirectories(tempDir.resolve("candidate-regression"));
        Path report = tempDir.resolve("regression-report.html");

        Files.writeString(golden.resolve("a.json"), orderTrace("Ada Lovelace"));
        Files.writeString(candidate.resolve("b.json"), orderTrace(""));

        Process process = new ProcessBuilder("python3", "scripts/compare_traces.py", golden.toString(), candidate.toString(), report.toString())
                .directory(Path.of("..").toFile())
                .redirectErrorStream(true)
                .start();

        String output = new String(process.getInputStream().readAllBytes());

        assertThat(process.waitFor()).as(output).isEqualTo(1);
        assertThat(Files.readString(report))
                .contains("FAILED")
                .contains("candidate became empty")
                .contains("customerName");
    }

    @Test
    void scriptReadsTraceZipFiles() throws IOException, InterruptedException {
        Path goldenZip = tempDir.resolve("golden.zip");
        Path candidateZip = tempDir.resolve("candidate.zip");
        Path report = tempDir.resolve("zip-report.html");

        writeZip(goldenZip, "golden.json", orderTrace("Ada Lovelace"));
        writeZip(candidateZip, "candidate.json", orderTrace("Ada Lovelace"));

        Process process = new ProcessBuilder("python3", "scripts/compare_traces.py", goldenZip.toString(), candidateZip.toString(), report.toString())
                .directory(Path.of("..").toFile())
                .redirectErrorStream(true)
                .start();

        String output = new String(process.getInputStream().readAllBytes());

        assertThat(process.waitFor()).as(output).isZero();
        assertThat(Files.readString(report)).contains("PASSED");
    }

    private String orderTrace(String customerName) {
        return """
                {
                  "className": "com.example.invoicing.InvoiceFacade",
                  "methodName": "createInvoice",
                  "parameters": [{"orderId": "O-100", "taxRate": 0.20}],
                  "result": {"id": "O-100", "customerName": "%s", "lines": [{"sku": "BOOK-JAVA"}], "total": 228.80},
                  "exceptionType": null,
                  "capturedAt": "2026-08-04T10:00:00Z"
                }
                """.formatted(customerName);
    }

    private void writeZip(Path zipFile, String entryName, String content) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(zipFile))) {
            zip.putNextEntry(new ZipEntry(entryName));
            zip.write(content.getBytes());
            zip.closeEntry();
        }
    }
}
