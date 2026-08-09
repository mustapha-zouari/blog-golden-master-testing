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
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Path("/facade-traces")
@Produces(MediaType.APPLICATION_JSON)
public class FacadeTraceResource {

    private final java.nio.file.Path traceDirectory = java.nio.file.Path.of(System.getProperty("java.io.tmpdir"), "facade-call-traces").normalize();

    @GET
    @Produces("application/zip")
    public Response download() throws IOException {
        byte[] archive = createZip(listTraceFiles());

        return Response.ok(archive, "application/zip")
                .header("Content-Disposition", "attachment; filename=facade-call-traces.zip")
                .build();
    }

    @GET
    @Path("/{fileName}")
    public String get(@PathParam("fileName") String fileName) throws IOException {
        java.nio.file.Path traceFile = traceDirectory.resolve(fileName).normalize();
        if (!traceFile.startsWith(traceDirectory) || !Files.isRegularFile(traceFile)) {
            throw new NotFoundException();
        }

        return Files.readString(traceFile);
    }

    @DELETE
    public DeleteTracesResponse deleteAll() throws IOException {
        List<TraceFileInfo> deletedFiles = listTraceFiles().stream()
                .map(this::toTraceFileInfo)
                .collect(Collectors.toList());

        for (TraceFileInfo deletedFile : deletedFiles) {
            Files.deleteIfExists(traceDirectory.resolve(deletedFile.name()).normalize());
        }

        return new DeleteTracesResponse(traceDirectory.toString(), deletedFiles.size(), deletedFiles);
    }

    private List<java.nio.file.Path> listTraceFiles() throws IOException {
        if (!Files.exists(traceDirectory)) {
            return List.of();
        }

        try (var stream = Files.list(traceDirectory)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .collect(Collectors.toList());
        }
    }

    private byte[] createZip(List<java.nio.file.Path> traceFiles) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try (ZipOutputStream zip = new ZipOutputStream(buffer)) {
            for (java.nio.file.Path traceFile : traceFiles) {
                ZipEntry entry = new ZipEntry(traceFile.getFileName().toString());
                zip.putNextEntry(entry);
                Files.copy(traceFile, zip);
                zip.closeEntry();
            }
        }

        return buffer.toByteArray();
    }

    private TraceFileInfo toTraceFileInfo(java.nio.file.Path path) {
        try {
            return new TraceFileInfo(path.getFileName().toString(), Files.size(path));
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot inspect trace file " + path.getFileName(), exception);
        }
    }

    public record DeleteTracesResponse(String directory, int numberOfFiles, List<TraceFileInfo> files) {
    }

    public record TraceFileInfo(String name, long size) {
    }
}
