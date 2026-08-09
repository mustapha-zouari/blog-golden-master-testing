package com.example.facadeinterceptor;

import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Path("/facade-traces")
@Produces(MediaType.APPLICATION_JSON)
public class FacadeTraceResource {

    private final java.nio.file.Path traceDirectory = java.nio.file.Path.of(System.getProperty("java.io.tmpdir"), "facade-call-traces").normalize();

    @GET
    @Produces("application/zip")
    public Response download() throws IOException {
        final var archive = createZip(listTraceFiles());

        return Response.ok(archive, "application/zip")
                .header("Content-Disposition", "attachment; filename=facade-call-traces.zip")
                .build();
    }

    @GET
    @Path("/{fileName}")
    public String get(@PathParam("fileName") final String fileName) throws IOException {
        final var traceFile = traceDirectory.resolve(fileName).normalize();
        if (!traceFile.startsWith(traceDirectory) || !Files.isRegularFile(traceFile)) {
            throw new NotFoundException();
        }

        return Files.readString(traceFile);
    }

    @DELETE
    public DeleteTracesResponse deleteAll() throws IOException {
        final var deletedFiles = listTraceFiles().stream()
                .map(this::toTraceFileInfo)
                .toList();

        for (final var deletedFile : deletedFiles) {
            Files.deleteIfExists(traceDirectory.resolve(deletedFile.name()).normalize());
        }

        return new DeleteTracesResponse(traceDirectory.toString(), deletedFiles.size(), deletedFiles);
    }

    private List<java.nio.file.Path> listTraceFiles() throws IOException {
        if (!Files.exists(traceDirectory)) {
            return List.of();
        }

        try (var traceFiles = Files.list(traceDirectory)) {
            return traceFiles
                    .filter(Files::isRegularFile)
                    .filter(traceFile -> traceFile.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(traceFile -> traceFile.getFileName().toString()))
                    .toList();
        }
    }

    private byte[] createZip(final List<java.nio.file.Path> traceFiles) throws IOException {
        final var buffer = new ByteArrayOutputStream();

        try (var zip = new ZipOutputStream(buffer)) {
            for (final var traceFile : traceFiles) {
                final var entry = new ZipEntry(traceFile.getFileName().toString());
                zip.putNextEntry(entry);
                Files.copy(traceFile, zip);
                zip.closeEntry();
            }
        }

        return buffer.toByteArray();
    }

    private TraceFileInfo toTraceFileInfo(final java.nio.file.Path path) {
        try {
            return new TraceFileInfo(path.getFileName().toString(), Files.size(path));
        } catch (final IOException exception) {
            throw new IllegalStateException("Cannot inspect trace file " + path.getFileName(), exception);
        }
    }

    public record DeleteTracesResponse(String directory, int numberOfFiles, List<TraceFileInfo> files) {
    }

    public record TraceFileInfo(String name, long size) {
    }
}
